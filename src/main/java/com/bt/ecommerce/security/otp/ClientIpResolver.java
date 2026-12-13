package com.bt.ecommerce.security.otp;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.InetAddress;

/**
 * Finds the real client IP without letting a bot spoof it.
 *
 * Forwarding headers (X-Forwarded-For / X-Real-IP) are only believed when the TCP peer is a
 * loopback/private address, i.e. our own reverse proxy (nginx etc). A client that talks to the
 * app directly can never choose its own IP.
 *
 * X-Forwarded-For is read from the RIGHT because proxies append to it, the left part can be forged
 * by the client. otp.ratelimit.trusted-proxy-hops = how many proxies sit in front of the app
 * (1 = only nginx, 2 = Cloudflare + nginx, ...).
 */
@Component
public class ClientIpResolver {

    @Value("${otp.ratelimit.trusted-proxy-hops:1}")
    private int trustedProxyHops;

    public String resolve(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        if (!isInternal(remote)) {
            return remote;
        }
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            String[] parts = xff.split(",");
            int idx = Math.max(0, parts.length - Math.max(1, trustedProxyHops));
            String candidate = parts[idx].trim();
            if (!candidate.isEmpty()) return candidate;
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return remote;
    }

    private boolean isInternal(String ip) {
        try {
            InetAddress a = InetAddress.getByName(ip);
            return a.isLoopbackAddress() || a.isSiteLocalAddress() || a.isLinkLocalAddress();
        } catch (Exception e) {
            return false;
        }
    }
}
