package com.company.fastweb.core.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StringUtils 测试类
 *
 * @author FastWeb
 */
class StringUtilsTest {

    @Test
    void testIsValidMobile() {
        assertTrue(StringUtils.isValidMobile("13800138000"));
        assertTrue(StringUtils.isValidMobile("15912345678"));
        assertFalse(StringUtils.isValidMobile("12800138000"));
        assertFalse(StringUtils.isValidMobile("1380013800"));
        assertFalse(StringUtils.isValidMobile(""));
        assertFalse(StringUtils.isValidMobile(null));
    }

    @Test
    void testIsValidEmail() {
        assertTrue(StringUtils.isValidEmail("test@example.com"));
        assertTrue(StringUtils.isValidEmail("user.name@domain.co.uk"));
        assertFalse(StringUtils.isValidEmail("invalid-email"));
        assertFalse(StringUtils.isValidEmail("@example.com"));
        assertFalse(StringUtils.isValidEmail(""));
        assertFalse(StringUtils.isValidEmail(null));
    }

    @Test
    void testMaskMobile() {
        assertEquals("138****8000", StringUtils.maskMobile("13800138000"));
        assertEquals("159****5678", StringUtils.maskMobile("15912345678"));
        assertEquals("1234567890", StringUtils.maskMobile("1234567890")); // 长度不对
        assertNull(StringUtils.maskMobile(null));
    }

    @Test
    void testMaskEmail() {
        assertEquals("t***t@example.com", StringUtils.maskEmail("test@example.com"));
        assertEquals("u***e@domain.co.uk", StringUtils.maskEmail("user.name@domain.co.uk"));
        assertEquals("ab", StringUtils.maskEmail("ab")); // 没有@符号
        assertNull(StringUtils.maskEmail(null));
    }

    @Test
    void testCamelToUnderline() {
        assertEquals("user_name", StringUtils.camelToUnderline("userName"));
        assertEquals("user_info_dto", StringUtils.camelToUnderline("userInfoDTO"));
        assertEquals("simple", StringUtils.camelToUnderline("simple"));
        assertEquals("", StringUtils.camelToUnderline(""));
        assertNull(StringUtils.camelToUnderline(null));
    }

    @Test
    void testUnderlineToCamel() {
        assertEquals("userName", StringUtils.underlineToCamel("user_name"));
        assertEquals("userInfoDto", StringUtils.underlineToCamel("user_info_dto"));
        assertEquals("simple", StringUtils.underlineToCamel("simple"));
        assertEquals("", StringUtils.underlineToCamel(""));
        assertNull(StringUtils.underlineToCamel(null));
    }

    @Test
    void testTruncate() {
        assertEquals("Hello...", StringUtils.truncate("Hello, World!", 8));
        assertEquals("Hello", StringUtils.truncate("Hello", 10));
        assertEquals("", StringUtils.truncate("", 5));
        assertNull(StringUtils.truncate(null, 5));
    }

    @Test
    void testSplitToList() {
        assertEquals(3, StringUtils.splitToList("a,b,c", ",").size());
        assertEquals(2, StringUtils.splitToList("a; b", ";").size());
        assertTrue(StringUtils.splitToList("", ",").isEmpty());
        assertTrue(StringUtils.splitToList(null, ",").isEmpty());
    }
}