package com.petmily.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Set;

@Component
public class CsrfOriginFilter extends OncePerRequestFilter {
    private static final Set<String> ALLOWED_ORIGINS = Set.of(
            "https://petmilyreal.netlify.app",
            "https://175.45.192.191"
    );
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("X-Content-Type-Options", "nosniff");
        if (!SAFE_METHODS.contains(request.getMethod().toUpperCase())) {
            String origin = request.getHeader("Origin");
            if (origin == null || origin.isBlank()) {
                String referer = request.getHeader("Referer");
                if (referer != null && !referer.isBlank()) {
                    try {
                        URI uri = URI.create(referer);
                        origin = uri.getScheme() + "://" + uri.getAuthority();
                    } catch (IllegalArgumentException ignored) {
                        origin = null;
                    }
                }
            }

            if (origin == null || (!ALLOWED_ORIGINS.contains(normalizeOrigin(origin)) && !isSameOrigin(request, origin))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "허용되지 않은 출처의 요청입니다.");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private String normalizeOrigin(String value) {
        try {
            URI uri = URI.create(value);
            if (uri.getScheme() == null || uri.getHost() == null || uri.getUserInfo() != null
                    || uri.getRawPath() != null && !uri.getRawPath().isEmpty()
                    || uri.getRawQuery() != null || uri.getRawFragment() != null) return "";
            String scheme = uri.getScheme().toLowerCase();
            int port = uri.getPort();
            String authority = uri.getHost().toLowerCase()
                    + (port == -1 || (scheme.equals("https") && port == 443) || (scheme.equals("http") && port == 80)
                    ? "" : ":" + port);
            return scheme + "://" + authority;
        } catch (IllegalArgumentException e) {
            return "";
        }
    }

    private boolean isSameOrigin(HttpServletRequest request, String origin) {
        String scheme = request.getHeader("X-Forwarded-Proto");
        if (scheme != null && scheme.contains(",")) scheme = scheme.substring(0, scheme.indexOf(','));
        if (scheme == null || scheme.isBlank()) scheme = request.getScheme();
        String host = request.getHeader("X-Forwarded-Host");
        if (host != null && host.contains(",")) host = host.substring(0, host.indexOf(','));
        if (host == null || host.isBlank()) host = request.getHeader("Host");
        return host != null && normalizeOrigin(origin).equals(normalizeOrigin(scheme + "://" + host.trim()));
    }
}
