package com.papeleria.security;

import com.papeleria.service.BitacoraService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class BitacoraFilter extends OncePerRequestFilter {

    private final BitacoraService bitacoraService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } finally {
            registrar(request, response);
        }
    }

    private void registrar(HttpServletRequest request, HttpServletResponse response) {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if (!path.startsWith("/api")
                || path.startsWith("/api/auth")
                || path.startsWith("/api/v3")
                || path.startsWith("/api/swagger")
                || path.equals("/api/error")) {
            return;
        }

        if ("GET".equals(method) || "OPTIONS".equals(method) || "HEAD".equals(method)) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof EmpleadoPrincipal principal)) {
            return;
        }

        int estado = response.getStatus();
        bitacoraService.registrar(
                principal.getIdEmpleado(),
                principal.getEmail(),
                method + " " + path,
                estado < 400 ? "Operación realizada" : "Operación rechazada",
                method,
                path,
                estado,
                obtenerIp(request),
                estado < 400
        );
    }

    private String obtenerIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
