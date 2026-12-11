package com.bolbbang.promise;

import java.security.SecureRandom;

/** 영수증 링크 코드. 영문 대소문자·숫자 22자 = 약 131비트라 추측으로 맞히기 사실상 불가능 */
public final class Codes {
    private Codes() {}

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    public static final int LENGTH = 22;

    public static String next() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        return sb.toString();
    }
}
