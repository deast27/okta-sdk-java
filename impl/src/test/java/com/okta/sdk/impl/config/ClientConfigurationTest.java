package com.okta.sdk.impl.config;

import com.okta.commons.http.config.BaseUrlResolver;
import com.okta.sdk.client.AuthenticationScheme;
import com.okta.sdk.client.AuthorizationMode;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.function.UnaryOperator;

import static org.testng.Assert.*;

public class ClientConfigurationTest {

    @Test
    public void testApiToken() {
        ClientConfiguration config = new ClientConfiguration();
        config.setApiToken("test-token");
        assertEquals(config.getApiToken(), "test-token");
    }

    @Test
    public void testAuthenticationScheme() {
        ClientConfiguration config = new ClientConfiguration();
        config.setAuthenticationScheme(AuthenticationScheme.SSWS);
        assertEquals(config.getAuthenticationScheme(), AuthenticationScheme.SSWS);
    }

    @Test
    public void testAuthorizationMode() {
        ClientConfiguration config = new ClientConfiguration();
        config.setAuthorizationMode(AuthorizationMode.PRIVATE_KEY);
        assertEquals(config.getAuthorizationMode(), AuthorizationMode.PRIVATE_KEY);
    }

    @Test
    public void testClientId() {
        ClientConfiguration config = new ClientConfiguration();
        config.setClientId("client123");
        assertEquals(config.getClientId(), "client123");
    }

    @Test
    public void testScopes() {
        ClientConfiguration config = new ClientConfiguration();
        Set<String> scopes = new HashSet<>();
        scopes.add("okta.users.manage");
        config.setScopes(scopes);
        assertEquals(config.getScopes().size(), 1);
        assertTrue(config.getScopes().contains("okta.users.manage"));
    }

    @Test
    public void testPrivateKey() {
        ClientConfiguration config = new ClientConfiguration();
        config.setPrivateKey("key-data");
        assertEquals(config.getPrivateKey(), "key-data");
    }

    @Test
    public void testOAuth2AccessToken() {
        ClientConfiguration config = new ClientConfiguration();
        config.setOAuth2AccessToken("token123");
        assertEquals(config.getOAuth2AccessToken(), "token123");
    }

    @Test
    public void testCacheManagerEnabled() {
        ClientConfiguration config = new ClientConfiguration();
        config.setCacheManagerEnabled(true);
        assertTrue(config.isCacheManagerEnabled());
    }

    @Test
    public void testCacheManagerTtl() {
        ClientConfiguration config = new ClientConfiguration();
        config.setCacheManagerTtl(300);
        assertEquals(config.getCacheManagerTtl(), 300);
    }

    @Test
    public void testCacheManagerTti() {
        ClientConfiguration config = new ClientConfiguration();
        config.setCacheManagerTti(120);
        assertEquals(config.getCacheManagerTti(), 120);
    }

    @Test
    public void testCacheManagerCaches() {
        ClientConfiguration config = new ClientConfiguration();
        config.setCacheManagerCaches(new LinkedHashMap<>());
        assertNotNull(config.getCacheManagerCaches());
    }

    @Test
    public void testKid() {
        ClientConfiguration config = new ClientConfiguration();
        config.setKid("kid123");
        assertEquals(config.getKid(), "kid123");
    }

    @Test
    public void testJwtSigner() {
        ClientConfiguration config = new ClientConfiguration();
        assertFalse(config.hasCustomJwtSigner());
        assertNull(config.getJwtSigner());

        UnaryOperator<byte[]> signer = bytes -> bytes;
        config.setJwtSigner(signer, "RS256");
        assertTrue(config.hasCustomJwtSigner());
        assertNotNull(config.getJwtSigner());
        assertEquals(config.getJwtSigningAlgorithm(), "RS256");
    }

    @Test
    public void testBaseUrlWithResolver() {
        ClientConfiguration config = new ClientConfiguration();
        BaseUrlResolver resolver = () -> "https://resolved.example.com";
        config.setBaseUrlResolver(resolver);

        assertEquals(config.getBaseUrl(), "https://resolved.example.com");
        assertEquals(config.getBaseUrlResolver(), resolver);
    }

    @Test
    public void testBaseUrlDirect() {
        ClientConfiguration config = new ClientConfiguration();
        config.setBaseUrl("https://direct.example.com");
        assertEquals(config.getBaseUrl(), "https://direct.example.com");
    }

    @Test
    public void testToString() {
        ClientConfiguration config = new ClientConfiguration();
        config.setCacheManagerTtl(300);
        config.setCacheManagerTti(120);
        config.setAuthorizationMode(AuthorizationMode.SSWS);
        config.setClientId("client123");

        String str = config.toString();
        assertNotNull(str);
        assertTrue(str.contains("cacheManagerTtl=300"));
        assertTrue(str.contains("client123"));
    }

    @Test
    public void testToStringWithPrivateKey() {
        ClientConfiguration config = new ClientConfiguration();
        config.setPrivateKey("secret-key");
        String str = config.toString();
        assertTrue(str.contains("xxxxx"));
        assertFalse(str.contains("secret-key"));
    }

    @Test
    public void testClientCredentialsResolver() {
        ClientConfiguration config = new ClientConfiguration();
        assertNull(config.getClientCredentialsResolver());
    }
}
