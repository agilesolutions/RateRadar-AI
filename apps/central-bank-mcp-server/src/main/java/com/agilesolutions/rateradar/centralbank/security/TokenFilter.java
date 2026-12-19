package com.agilesolutions.rateradar.centralbank.security;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
/** Local demo boundary; use TLS and an authenticated gateway for remote deployments. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TokenFilter implements Filter {
    private final byte[] expected;
    public TokenFilter(@Value("${rateradar.token}") String token) {
        if (token.isBlank()) throw new IllegalArgumentException("MCP token must not be blank");
        expected = ("Bearer " + token).getBytes(StandardCharsets.UTF_8);
    }
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var req = (HttpServletRequest) request; var res = (HttpServletResponse) response;
        if (req.getHeader("Origin") != null) { res.sendError(403); return; }
        String auth = req.getHeader("Authorization");
        if (auth == null || !MessageDigest.isEqual(expected, auth.getBytes(StandardCharsets.UTF_8))) {
            res.sendError(401); return;
        }
        chain.doFilter(request, response);
    }
}
