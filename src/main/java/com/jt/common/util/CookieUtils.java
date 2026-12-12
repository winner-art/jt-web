package com.jt.common.util;

import java.net.URLDecoder;
import java.net.URLEncoder;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 本地 Mock：对齐原 jt-common 的 Cookie 工具，Cookie 值统一做 URL 编码，避免中文/JSON 特殊字符非法。
 */
public class CookieUtils {

    private static final int COOKIE_MAX_AGE_CLOSE = 0;

    public static String getCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                try {
                    return URLDecoder.decode(cookie.getValue(), "UTF-8");
                } catch (Exception e) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    public static void setCookie(HttpServletRequest request, HttpServletResponse response, String cookieName,
            String cookieValue, int cookieMaxage) {
        try {
            cookieValue = URLEncoder.encode(cookieValue, "UTF-8");
        } catch (Exception e) {
            // 编码失败时按原值写入
        }
        Cookie cookie = new Cookie(cookieName, cookieValue);
        cookie.setMaxAge(cookieMaxage);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    public static void deleteCookie(HttpServletRequest request, HttpServletResponse response, String cookieName) {
        setCookie(request, response, cookieName, "", COOKIE_MAX_AGE_CLOSE);
    }
}
