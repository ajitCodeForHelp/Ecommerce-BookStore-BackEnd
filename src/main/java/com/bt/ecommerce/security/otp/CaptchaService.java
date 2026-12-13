package com.bt.ecommerce.security.otp;

import com.bt.ecommerce.exception.OtpGuardException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Self hosted image captcha (no third party keys needed).
 * Each captcha is single use, expires after otp.captcha.ttl-seconds (default 120)
 * and is thrown away after the first verification attempt (right or wrong).
 *
 * Set otp.captcha.enabled=false to switch it off (e.g. for old app versions).
 */
@Service
public class CaptchaService {

    // no 0/O/1/I/L to avoid confusing characters
    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 5;
    private static final int MAX_STORED = 20_000;

    @Value("${otp.captcha.enabled:true}") private boolean enabled;
    @Value("${otp.captcha.ttl-seconds:120}") private long ttlSeconds;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    private static class Entry {
        final String answer;
        final long expiresAt;
        Entry(String answer, long expiresAt) { this.answer = answer; this.expiresAt = expiresAt; }
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** @return [captchaId, "data:image/png;base64,..."] */
    public String[] generate() throws OtpGuardException {
        if (store.size() >= MAX_STORED) {
            cleanup();
            if (store.size() >= MAX_STORED) {
                throw new OtpGuardException(OtpGuardException.RATE_LIMITED, "Server busy. Please try again shortly.", 30);
            }
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) text.append(CHARS.charAt(random.nextInt(CHARS.length())));
        String id = UUID.randomUUID().toString();
        store.put(id, new Entry(text.toString(), System.currentTimeMillis() + ttlSeconds * 1000L));
        return new String[]{id, "data:image/png;base64," + Base64.getEncoder().encodeToString(render(text.toString()))};
    }

    /** Single use: the captcha is removed whether or not the answer was right. */
    public void verify(String captchaId, String answer) throws OtpGuardException {
        if (!enabled) return;
        if (captchaId == null || captchaId.isBlank() || answer == null || answer.isBlank()) {
            throw new OtpGuardException(OtpGuardException.CAPTCHA_FAILED, "Please enter the captcha.", 0);
        }
        Entry entry = store.remove(captchaId);
        if (entry == null || entry.expiresAt < System.currentTimeMillis()) {
            throw new OtpGuardException(OtpGuardException.CAPTCHA_FAILED, "Captcha expired. Please try again.", 0);
        }
        if (!entry.answer.equalsIgnoreCase(answer.trim())) {
            throw new OtpGuardException(OtpGuardException.CAPTCHA_FAILED, "Wrong captcha. Please try again.", 0);
        }
    }

    @Scheduled(fixedDelay = 60_000L)
    public void cleanup() {
        long now = System.currentTimeMillis();
        store.entrySet().removeIf(e -> e.getValue().expiresAt < now);
    }

    private byte[] render(String text) {
        int w = 160, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(245, 247, 250));
            g.fillRect(0, 0, w, h);

            // background noise
            for (int i = 0; i < 90; i++) {
                g.setColor(randomColor(150, 220));
                g.fillOval(random.nextInt(w), random.nextInt(h), 2 + random.nextInt(3), 2 + random.nextInt(3));
            }
            for (int i = 0; i < 6; i++) {
                g.setColor(randomColor(120, 200));
                g.setStroke(new BasicStroke(1f + random.nextFloat() * 1.5f));
                g.drawLine(random.nextInt(w), random.nextInt(h), random.nextInt(w), random.nextInt(h));
            }

            // characters, each rotated / shifted a little
            int x = 14;
            for (char c : text.toCharArray()) {
                Font font = new Font(Font.SANS_SERIF, Font.BOLD, 30 + random.nextInt(6));
                g.setFont(font);
                g.setColor(randomColor(20, 110));
                AffineTransform old = g.getTransform();
                g.rotate(Math.toRadians(random.nextInt(41) - 20), x + 10, h / 2.0);
                g.drawString(String.valueOf(c), x, 36 + random.nextInt(10));
                g.setTransform(old);
                x += 27 + random.nextInt(4);
            }

            // strike-through curves over the text
            for (int i = 0; i < 2; i++) {
                g.setColor(randomColor(40, 140));
                g.setStroke(new BasicStroke(1.6f));
                g.drawArc(random.nextInt(30) - 10, random.nextInt(h / 2), w, 20 + random.nextInt(30),
                        random.nextInt(180), 120 + random.nextInt(120));
            }
        } finally {
            g.dispose();
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Could not render captcha", e);
        }
    }

    private Color randomColor(int min, int max) {
        return new Color(min + random.nextInt(max - min), min + random.nextInt(max - min), min + random.nextInt(max - min));
    }
}
