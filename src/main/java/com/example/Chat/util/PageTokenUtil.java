package com.example.Chat.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class PageTokenUtil {
    public static String encodeOffset(int offset) {
        return Base64.getUrlEncoder().encodeToString(("o:" + offset).getBytes(StandardCharsets.UTF_8));
    }
    public static int decodeOffset(String token) {
        if (token == null || token.isBlank()) return 0;
        try {
            String s = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            if (!s.startsWith("o:")) return 0;
            return Integer.parseInt(s.substring(2));
        } catch (Exception e) {
            return 0;
        }
    }
}
