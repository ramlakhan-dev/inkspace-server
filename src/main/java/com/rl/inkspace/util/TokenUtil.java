package com.rl.inkspace.util;


import org.apache.commons.codec.digest.DigestUtils;

public class TokenUtil {

    public static String hashToken(String token) {
        return DigestUtils.sha256Hex(token);
    }
}
