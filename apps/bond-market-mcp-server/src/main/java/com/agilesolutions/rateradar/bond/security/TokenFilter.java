package com.agilesolutions.rateradar.bond.security;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
@Component
public class TokenFilter implements Filter {
    private final String token;
    public TokenFilter(@Value("${rateradar.mcp-token:}") String token) { this.token=token; }
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        var req=(HttpServletRequest)request; var res=(HttpServletResponse)response;
        if (!token.isBlank() && req.getRequestURI().startsWith("/mcp")) {
            String supplied=req.getHeader("Authorization");
            if (supplied==null || !MessageDigest.isEqual(("Bearer "+token).getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8))) {
                res.setStatus(401); res.setHeader("WWW-Authenticate","Bearer"); return;
            }
        }
        chain.doFilter(request,response);
    }
}
