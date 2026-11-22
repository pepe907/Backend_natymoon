package com.natymoo.backend.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CookieUtil {

    @Value("${app.jwt.cookie-name}")
    private String cookieName;

    @Value("${app.jwt.cookie-secure}")
    private boolean cookieSecure;

    public void crearCookieJwt(HttpServletResponse response, String token, long maxAgeMs) {
        Cookie cookie = new Cookie(cookieName, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge((int) (maxAgeMs / 1000));

        String sameSite = cookieSecure ? "None" : "Lax";
        cookie.setAttribute("SameSite", sameSite);

        response.addCookie(cookie);
    }

    public void limpiarCookieJwt(HttpServletResponse response) {
        Cookie cookie = new Cookie(cookieName, null);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(0);

        String sameSite = cookieSecure ? "None" : "Lax";
        cookie.setAttribute("SameSite", sameSite);

        response.addCookie(cookie);
    }

    public String obtenerTokenDeCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}