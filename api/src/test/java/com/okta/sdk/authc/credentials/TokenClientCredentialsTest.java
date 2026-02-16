package com.okta.sdk.authc.credentials;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class TokenClientCredentialsTest {

    @Test
    public void testGetCredentials() {
        TokenClientCredentials creds = new TokenClientCredentials("00abc123");
        assertEquals(creds.getCredentials(), "00abc123");
    }

    @Test
    public void testToStringDoesNotExposeSecret() {
        TokenClientCredentials creds = new TokenClientCredentials("00abc123");
        assertEquals(creds.toString(), "<TokenClientCredentials>");
        assertFalse(creds.toString().contains("00abc123"));
    }

    @Test
    public void testEqualsAndHashCode() {
        TokenClientCredentials creds1 = new TokenClientCredentials("00abc123");
        TokenClientCredentials creds2 = new TokenClientCredentials("00abc123");
        TokenClientCredentials creds3 = new TokenClientCredentials("00xyz789");

        assertEquals(creds1, creds2);
        assertNotEquals(creds1, creds3);
        assertEquals(creds1.hashCode(), creds2.hashCode());
    }

    @Test
    public void testEqualsSameObject() {
        TokenClientCredentials creds = new TokenClientCredentials("00abc123");
        assertEquals(creds, creds);
    }

    @Test
    public void testEqualsNull() {
        TokenClientCredentials creds = new TokenClientCredentials("00abc123");
        assertNotEquals(creds, null);
    }

    @Test
    public void testEqualsDifferentType() {
        TokenClientCredentials creds = new TokenClientCredentials("00abc123");
        assertNotEquals(creds, "00abc123");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testNullSecretThrows() {
        new TokenClientCredentials(null);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testEmptySecretThrows() {
        new TokenClientCredentials("");
    }
}
