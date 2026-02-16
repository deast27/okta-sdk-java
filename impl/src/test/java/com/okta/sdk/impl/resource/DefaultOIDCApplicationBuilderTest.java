package com.okta.sdk.impl.resource;

import com.okta.sdk.resource.api.ApplicationApi;
import com.okta.sdk.resource.client.ApiClient;
import com.okta.sdk.resource.model.*;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class DefaultOIDCApplicationBuilderTest {

    private ApplicationApi applicationApi;

    @BeforeMethod
    public void setUp() {
        applicationApi = mock(ApplicationApi.class);
        ApiClient apiClient = mock(ApiClient.class);
        when(applicationApi.getApiClient()).thenReturn(apiClient);
    }

    @Test
    public void testFluentSetters() {
        DefaultOIDCApplicationBuilder builder = new DefaultOIDCApplicationBuilder();
        builder.setLabel("Test OIDC App")
            .setApplicationType(OpenIdConnectApplicationType.WEB)
            .setClientUri("https://client.example.com")
            .setConsentMethod(OpenIdConnectApplicationConsentMethod.REQUIRED)
            .setGrantTypes(new ArrayList<>(Arrays.asList(GrantType.AUTHORIZATION_CODE)))
            .addGrantTypes(GrantType.REFRESH_TOKEN)
            .setLogoUri("https://logo.example.com")
            .setPolicyUri("https://policy.example.com")
            .setPostLogoutRedirectUris(new ArrayList<>(Arrays.asList("https://example.com/logout")))
            .setRedirectUris(new ArrayList<>(Arrays.asList("https://example.com/callback")))
            .addRedirectUris("https://example.com/callback2")
            .setResponseTypes(new ArrayList<>(Arrays.asList(OAuthResponseType.CODE)))
            .addResponseTypes(OAuthResponseType.TOKEN)
            .setTosUri("https://tos.example.com")
            .setClientId("client123")
            .setClientSecret("secret123")
            .setAutoKeyRotation(true)
            .setTokenEndpointAuthMethod(OAuthEndpointAuthenticationMethod.CLIENT_SECRET_POST)
            .setImplicitAssignment(false)
            .setInlineHookId("hook123")
            .setLoginUrl("https://login.example.com")
            .setRedirectUrl("https://redirect.example.com")
            .setErrorRedirectUrl("https://error.example.com")
            .setSelfService(true)
            .setIOS(false)
            .setWeb(true)
            .setName("oidc_client");

        assertNotNull(builder);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testBuildWithNoResponseTypeThrows() {
        DefaultOIDCApplicationBuilder builder = new DefaultOIDCApplicationBuilder();
        builder.setLabel("Test")
            .setApplicationType(OpenIdConnectApplicationType.WEB)
            .setGrantTypes(Arrays.asList(GrantType.AUTHORIZATION_CODE))
            .setTokenEndpointAuthMethod(OAuthEndpointAuthenticationMethod.CLIENT_SECRET_POST);
        builder.buildAndCreate(applicationApi);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testBuildWithNoGrantTypeThrows() {
        DefaultOIDCApplicationBuilder builder = new DefaultOIDCApplicationBuilder();
        builder.setLabel("Test")
            .setApplicationType(OpenIdConnectApplicationType.WEB)
            .setResponseTypes(Arrays.asList(OAuthResponseType.CODE))
            .setTokenEndpointAuthMethod(OAuthEndpointAuthenticationMethod.CLIENT_SECRET_POST);
        builder.buildAndCreate(applicationApi);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testBuildWithNoApplicationTypeThrows() {
        DefaultOIDCApplicationBuilder builder = new DefaultOIDCApplicationBuilder();
        builder.setLabel("Test")
            .setGrantTypes(Arrays.asList(GrantType.AUTHORIZATION_CODE))
            .setResponseTypes(Arrays.asList(OAuthResponseType.CODE))
            .setTokenEndpointAuthMethod(OAuthEndpointAuthenticationMethod.CLIENT_SECRET_POST);
        builder.buildAndCreate(applicationApi);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testBuildWithNoTokenEndpointAuthMethodThrows() {
        DefaultOIDCApplicationBuilder builder = new DefaultOIDCApplicationBuilder();
        builder.setLabel("Test")
            .setApplicationType(OpenIdConnectApplicationType.WEB)
            .setGrantTypes(Arrays.asList(GrantType.AUTHORIZATION_CODE))
            .setResponseTypes(Arrays.asList(OAuthResponseType.CODE));
        builder.buildAndCreate(applicationApi);
    }

    @Test
    public void testSetJwks() {
        DefaultOIDCApplicationBuilder builder = new DefaultOIDCApplicationBuilder();
        ListJwk200ResponseInner jwk = new ListJwk200ResponseInner();
        jwk.setE("AQAB");
        jwk.setN("modulus");
        builder.setJwks(Arrays.asList(jwk));
        assertNotNull(builder);
    }
}
