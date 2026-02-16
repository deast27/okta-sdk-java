package com.okta.sdk.impl.resource;

import com.okta.sdk.resource.api.PolicyApi;
import com.okta.sdk.resource.client.ApiClient;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.OktaSignOnPolicy;
import com.okta.sdk.resource.model.Policy;
import com.okta.sdk.resource.model.PolicyType;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class DefaultOktaSignOnPolicyBuilderTest {

    private PolicyApi policyApi;

    @BeforeMethod
    public void setUp() {
        policyApi = mock(PolicyApi.class);
        ApiClient apiClient = mock(ApiClient.class);
        when(policyApi.getApiClient()).thenReturn(apiClient);
    }

    @Test
    public void testSetGroups() {
        DefaultOktaSignOnPolicyBuilder builder = new DefaultOktaSignOnPolicyBuilder();
        builder.setGroups(new ArrayList<>(Arrays.asList("g1", "g2")));
        builder.addGroup("g3");
        assertNotNull(builder);
    }

    @Test
    public void testSetUsers() {
        DefaultOktaSignOnPolicyBuilder builder = new DefaultOktaSignOnPolicyBuilder();
        builder.setUsers(new ArrayList<>(Arrays.asList("u1", "u2")));
        builder.addUser("u3");
        assertNotNull(builder);
    }

    @Test
    public void testFluentChaining() {
        DefaultOktaSignOnPolicyBuilder builder = new DefaultOktaSignOnPolicyBuilder();
        builder.setName("Sign On Policy")
            .setDescription("Test")
            .setType(PolicyType.OKTA_SIGN_ON)
            .setPriority(1)
            .setStatus(LifecycleStatus.ACTIVE)
            .setGroups(new ArrayList<>(Arrays.asList("g1")))
            .setUsers(new ArrayList<>(Arrays.asList("u1")));
        assertNotNull(builder);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testBuildWithWrongPolicyTypeThrows() {
        DefaultOktaSignOnPolicyBuilder builder = new DefaultOktaSignOnPolicyBuilder();
        builder.setName("Wrong Type")
            .setType(PolicyType.PASSWORD);
        builder.buildAndCreate(policyApi);
    }
}
