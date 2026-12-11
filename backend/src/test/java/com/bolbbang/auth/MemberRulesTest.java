package com.bolbbang.auth;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class MemberRulesTest {
    @Test
    void 아이디_규칙() {
        assertNull(MemberRules.checkLoginId("pado_07"));
        assertNotNull(MemberRules.checkLoginId("abc"));          // 4자 미만
        assertNotNull(MemberRules.checkLoginId("a".repeat(21))); // 20자 초과
        assertNotNull(MemberRules.checkLoginId("Pado"));         // 대문자
        assertNotNull(MemberRules.checkLoginId("파도김"));        // 한글
        assertNotNull(MemberRules.checkLoginId(null));
    }

    @Test
    void 비밀번호_규칙() {
        assertNull(MemberRules.checkPassword("12345678"));
        assertNotNull(MemberRules.checkPassword("1234567"));
        assertNull(MemberRules.checkPassword("a".repeat(72)));
        assertNotNull(MemberRules.checkPassword("a".repeat(73)));
        assertNotNull(MemberRules.checkPassword("가".repeat(25))); // 75바이트
    }

    @Test
    void 닉네임_규칙() {
        assertNull(MemberRules.checkNickname("파도김"));
        assertNull(MemberRules.checkNickname("다람쥐🐿️친구"));
        assertNotNull(MemberRules.checkNickname(""));
        assertNotNull(MemberRules.checkNickname("열한글자닉네임입니다요"));
        assertNotNull(MemberRules.checkNickname("줄\n바꿈"));
    }
}
