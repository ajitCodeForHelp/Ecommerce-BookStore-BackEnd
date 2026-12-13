package com.bt.ecommerce.security.otp;

import com.bt.ecommerce.exception.OtpGuardException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding window rate limiter that protects the (paid) SMS OTP sending API.
 *
 * Limits (all overridable from application.properties, defaults shown):
 *   otp.ratelimit.ip.max=5                   OTP requests per IP per window
 *   otp.ratelimit.mobile.max=3               OTP requests per mobile number per window
 *   otp.ratelimit.window-seconds=600         window length (10 minutes)
 *   otp.ratelimit.mobile.cooldown-seconds=60 minimum gap between two OTPs to the same number
 *   otp.ratelimit.global.max-per-hour=500    hard cap on total SMS per hour (bots rotating IPs/numbers)
 *   otp.ratelimit.verify.max-failures=5      wrong OTP attempts per mobile per window
 *   otp.ratelimit.captcha.max=20             captcha images per IP per window
 *
 * NOTE: state is kept in memory, so it is per application instance (fine for a single instance).
 */
@Component
public class OtpRateLimiter {

    @Value("${otp.ratelimit.ip.max:5}") private int ipMax;
    @Value("${otp.ratelimit.mobile.max:3}") private int mobileMax;
    @Value("${otp.ratelimit.window-seconds:600}") private long windowSeconds;
    @Value("${otp.ratelimit.mobile.cooldown-seconds:60}") private long cooldownSeconds;
    @Value("${otp.ratelimit.global.max-per-hour:500}") private int globalMaxPerHour;
    @Value("${otp.ratelimit.verify.max-failures:5}") private int verifyMaxFailures;
    @Value("${otp.ratelimit.captcha.max:20}") private int captchaFetchMax;

    private final Map<String, Deque<Long>> ipHits = new ConcurrentHashMap<>();
    private final Map<String, Deque<Long>> mobileHits = new ConcurrentHashMap<>();
    private final Map<String, Deque<Long>> captchaHits = new ConcurrentHashMap<>();
    private final Map<String, Deque<Long>> verifyFailures = new ConcurrentHashMap<>();
    private final Deque<Long> globalHits = new ArrayDeque<>();

    /** Counts every OTP request from this IP (even later-rejected ones) so captcha guessing is throttled too. */
    public void checkAndCountIp(String ip) throws OtpGuardException {
        consume(ipHits, ip, ipMax, windowSeconds * 1000L, "Too many requests. Please try again later.");
    }

    public void checkAndCountCaptchaFetch(String ip) throws OtpGuardException {
        consume(captchaHits, ip, captchaFetchMax, windowSeconds * 1000L, "Too many requests. Please try again later.");
    }

    /** Called only once the captcha passed, right before the SMS is sent. */
    public void checkAndCountMobileAndGlobal(String mobile) throws OtpGuardException {
        long now = System.currentTimeMillis();

        Deque<Long> hits = mobileHits.computeIfAbsent(mobile, k -> new ArrayDeque<>());
        synchronized (hits) {
            prune(hits, now - windowSeconds * 1000L);
            Long last = hits.peekLast();
            if (last != null && now - last < cooldownSeconds * 1000L) {
                long wait = (cooldownSeconds * 1000L - (now - last) + 999) / 1000;
                throw new OtpGuardException(OtpGuardException.RATE_LIMITED,
                        "OTP already sent. Please wait " + wait + " seconds before requesting again.", wait);
            }
            if (hits.size() >= mobileMax) {
                long wait = retryAfter(hits, windowSeconds * 1000L, now);
                throw new OtpGuardException(OtpGuardException.RATE_LIMITED,
                        "Too many OTP requests for this number. Please try again later.", wait);
            }
            synchronized (globalHits) {
                prune(globalHits, now - 3_600_000L);
                if (globalHits.size() >= globalMaxPerHour) {
                    throw new OtpGuardException(OtpGuardException.RATE_LIMITED,
                            "OTP service is busy. Please try again after some time.", 600);
                }
                globalHits.addLast(now);
            }
            hits.addLast(now);
        }
    }

    /** Brute force protection for OTP verification. */
    public void checkVerifyAllowed(String mobile) throws OtpGuardException {
        long now = System.currentTimeMillis();
        Deque<Long> fails = verifyFailures.get(mobile);
        if (fails == null) return;
        synchronized (fails) {
            prune(fails, now - windowSeconds * 1000L);
            if (fails.size() >= verifyMaxFailures) {
                throw new OtpGuardException(OtpGuardException.RATE_LIMITED,
                        "Too many wrong attempts. Please try again later.",
                        retryAfter(fails, windowSeconds * 1000L, now));
            }
        }
    }

    public void recordVerifyFailure(String mobile) {
        Deque<Long> fails = verifyFailures.computeIfAbsent(mobile, k -> new ArrayDeque<>());
        synchronized (fails) {
            fails.addLast(System.currentTimeMillis());
        }
    }

    public void clearVerifyFailures(String mobile) {
        verifyFailures.remove(mobile);
    }

    private void consume(Map<String, Deque<Long>> store, String key, int max, long windowMs, String message)
            throws OtpGuardException {
        long now = System.currentTimeMillis();
        Deque<Long> hits = store.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (hits) {
            prune(hits, now - windowMs);
            if (hits.size() >= max) {
                throw new OtpGuardException(OtpGuardException.RATE_LIMITED, message, retryAfter(hits, windowMs, now));
            }
            hits.addLast(now);
        }
    }

    private static void prune(Deque<Long> hits, long cutoff) {
        while (!hits.isEmpty() && hits.peekFirst() < cutoff) hits.pollFirst();
    }

    private static long retryAfter(Deque<Long> hits, long windowMs, long now) {
        Long oldest = hits.peekFirst();
        if (oldest == null) return 1;
        return Math.max(1, (oldest + windowMs - now + 999) / 1000);
    }

    /** Frees memory of entries nobody has touched for a while. */
    @Scheduled(fixedDelay = 300_000L)
    public void cleanup() {
        long cutoff = System.currentTimeMillis() - windowSeconds * 1000L;
        for (Map<String, Deque<Long>> store : java.util.List.of(ipHits, mobileHits, verifyFailures, captchaHits)) {
            store.entrySet().removeIf(e -> {
                synchronized (e.getValue()) {
                    prune(e.getValue(), cutoff);
                    return e.getValue().isEmpty();
                }
            });
        }
    }
}
