package com.okta.sdk.impl.oauth2;

import org.testng.annotations.Test;

import java.time.Instant;

import static org.testng.Assert.*;

public class OAuth2AccessTokenTest {

    @Test
    public void testGettersAndSetters() {
        OAuth2AccessToken token = new OAuth2AccessToken();
        token.setTokenType("Bearer");
        token.setExpiresIn(3600);
        token.setAccessToken("access_token_value");
        token.setIdToken("id_token_value");
        token.setScope("okta.users.manage");

        assertEquals(token.getTokenType(), "Bearer");
        assertEquals(token.getExpiresIn(), Integer.valueOf(3600));
        assertEquals(token.getAccessToken(), "access_token_value");
        assertEquals(token.getIdToken(), "id_token_value");
        assertEquals(token.getScope(), "okta.users.manage");
    }

    @Test
    public void testIssuedAt() {
        OAuth2AccessToken token = new OAuth2AccessToken();
        token.setExpiresIn(3600);
        Instant issuedAt = token.getIssuedAt();
        assertNotNull(issuedAt);
        assertTrue(issuedAt.isBefore(Instant.now().plusSeconds(1)));
        assertTrue(issuedAt.isAfter(Instant.now().minusSeconds(5)));
    }

    @Test
    public void testHasNotExpired() {
        OAuth2AccessToken token = new OAuth2AccessToken();
        token.setExpiresIn(3600);
        assertFalse(token.hasExpired());
    }

    @Test
    public void testHasExpired() {
        OAuth2AccessToken token = new OAuth2AccessToken();
        token.setExpiresIn(3600);
        token.expireNow();
        assertTrue(token.hasExpired());
    }

    @Test
    public void testGetExpiresAt() {
        OAuth2AccessToken token = new OAuth2AccessToken();
        token.setExpiresIn(3600);
        Instant expiresAt = token.getExpiresAt();
        assertNotNull(expiresAt);
        assertTrue(expiresAt.isAfter(Instant.now()));
    }

    @Test
    public void testToString() {
        OAuth2AccessToken token = new OAuth2AccessToken();
        token.setTokenType("Bearer");
        token.setExpiresIn(3600);
        token.setAccessToken("secret");
        token.setScope("okta.users.manage");

        String str = token.toString();
        assertNotNull(str);
        assertTrue(str.contains("Bearer"));
        assertTrue(str.contains("okta.users.manage"));
        assertFalse(str.contains("secret"));
        assertTrue(str.contains("xxxxx"));
    }

    @Test
    public void testExpireNow() {
        OAuth2AccessToken token = new OAuth2AccessToken();
        token.setExpiresIn(3600);
        assertFalse(token.hasExpired());
        token.expireNow();
        assertTrue(token.hasExpired());
    }
}
