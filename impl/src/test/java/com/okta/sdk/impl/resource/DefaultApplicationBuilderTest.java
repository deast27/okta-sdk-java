package com.okta.sdk.impl.resource;

import com.okta.sdk.resource.api.ApplicationApi;
import com.okta.sdk.resource.model.Application;
import com.okta.sdk.resource.model.ApplicationSignOnMode;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class DefaultApplicationBuilderTest {

    private ApplicationApi applicationApi;

    @BeforeMethod
    public void setUp() {
        applicationApi = mock(ApplicationApi.class);
        when(applicationApi.createApplication(any(Application.class), anyBoolean(), any()))
            .thenReturn(new Application());
    }

    @Test
    public void testBuildWithAllFields() {
        DefaultApplicationBuilder<com.okta.sdk.resource.application.ApplicationBuilder> builder = new DefaultApplicationBuilder<>();
        builder.setName("TestApp")
            .setLabel("Test Application")
            .setErrorRedirectUrl("https://error.example.com")
            .setLoginRedirectUrl("https://login.example.com")
            .setSelfService(true)
            .setSignOnMode(ApplicationSignOnMode.BROWSER_PLUGIN)
            .setIOS(false)
            .setWeb(true);

        builder.buildAndCreate(applicationApi);

        ArgumentCaptor<Application> captor = ArgumentCaptor.forClass(Application.class);
        verify(applicationApi).createApplication(captor.capture(), eq(false), isNull());
        Application app = captor.getValue();
        assertEquals(app.getLabel(), "Test Application");
        assertEquals(app.getSignOnMode(), ApplicationSignOnMode.BROWSER_PLUGIN);
        assertNotNull(app.getAccessibility());
        assertEquals(app.getAccessibility().getErrorRedirectUrl(), "https://error.example.com");
        assertEquals(app.getAccessibility().getLoginRedirectUrl(), "https://login.example.com");
        assertTrue(app.getAccessibility().getSelfService());
        assertNotNull(app.getVisibility());
    }

    @Test
    public void testBuildMinimal() {
        DefaultApplicationBuilder<com.okta.sdk.resource.application.ApplicationBuilder> builder = new DefaultApplicationBuilder<>();
        builder.setLabel("Minimal App");
        builder.buildAndCreate(applicationApi);

        ArgumentCaptor<Application> captor = ArgumentCaptor.forClass(Application.class);
        verify(applicationApi).createApplication(captor.capture(), eq(false), isNull());
        assertEquals(captor.getValue().getLabel(), "Minimal App");
    }
}
