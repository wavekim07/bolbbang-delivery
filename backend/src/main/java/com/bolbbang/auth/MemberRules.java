package com.bolbbang.auth;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** 회원가입 입력 규칙. 틀리면 화면에 보일 문장을, 맞으면 null을 돌려줌 */
public final class MemberRules {
    private MemberRules() {}

    private static final Pattern LOGIN_ID = Pattern.compile("[a-z0-9_]{4,20}");

    public static String checkLoginId(String id) {
        if (id == null || id.isEmpty()) return "아이디를 적어 주세요";
        if (!LOGIN_ID.matcher(id).matches()) return "아이디는 영문 소문자·숫자·_ 로 4~20자예요";
        return null;
    }

    public static String checkPassword(String pw) {
        if (pw == null || pw.isEmpty()) return "비밀번호를 적어 주세요";
        if (pw.length() < 8) return "비밀번호는 8자 이상이에요";
        // bcrypt는 72바이트까지만 보므로 그보다 길면 거절 (뒷부분이 무시되는 일을 막음)
        if (pw.getBytes(StandardCharsets.UTF_8).length > 72) return "비밀번호가 너무 길어요 (영문 기준 72자까지)";
        return null;
    }

    public static String checkNickname(String nick) {
        if (nick == null || nick.isEmpty()) return "닉네임을 적어 주세요";
        if (nick.codePointCount(0, nick.length()) > 10) return "닉네임은 10자까지예요";
        if (nick.chars().anyMatch(Character::isISOControl)) return "닉네임에 쓸 수 없는 글자가 있어요";
        return null;
    }
}
