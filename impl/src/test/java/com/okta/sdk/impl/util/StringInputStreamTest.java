package com.okta.sdk.impl.util;

import org.testng.annotations.Test;

import java.io.IOException;

import static org.testng.Assert.*;

public class StringInputStreamTest {

    @Test
    public void testConstructorAndToString() {
        StringInputStream sis = new StringInputStream("hello world");
        assertEquals(sis.toString(), "hello world");
    }

    @Test
    public void testReadBytes() throws IOException {
        StringInputStream sis = new StringInputStream("test");
        byte[] buf = new byte[4];
        int read = sis.read(buf);
        assertEquals(read, 4);
        assertEquals(new String(buf, "UTF-8"), "test");
    }

    @Test
    public void testAvailable() {
        StringInputStream sis = new StringInputStream("abc");
        assertEquals(sis.available(), 3);
    }

    @Test
    public void testEmptyString() {
        StringInputStream sis = new StringInputStream("");
        assertEquals(sis.toString(), "");
        assertEquals(sis.available(), 0);
    }

    @Test
    public void testUnicodeString() throws IOException {
        StringInputStream sis = new StringInputStream("\u00e9\u00e8\u00ea");
        assertTrue(sis.available() > 0);
        assertEquals(sis.toString(), "\u00e9\u00e8\u00ea");
    }
}
