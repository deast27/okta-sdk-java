package com.okta.sdk.impl.resource;

import com.okta.sdk.resource.api.PolicyApi;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.Policy;
import com.okta.sdk.resource.model.PolicyType;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class DefaultPolicyBuilderTest {

    private PolicyApi policyApi;

    @BeforeMethod
    public void setUp() {
        policyApi = mock(PolicyApi.class);
        when(policyApi.createPolicy(any(Policy.class), anyBoolean())).thenReturn(new Policy());
    }

    @Test
    public void testBuildWithAllFields() {
        DefaultPolicyBuilder<com.okta.sdk.resource.policy.PolicyBuilder> builder = new DefaultPolicyBuilder<>();
        builder.setName("Test Policy")
            .setDescription("Test Description")
            .setType(PolicyType.OKTA_SIGN_ON)
            .setPriority(1)
            .setStatus(LifecycleStatus.ACTIVE);

        builder.buildAndCreate(policyApi);

        ArgumentCaptor<Policy> captor = ArgumentCaptor.forClass(Policy.class);
        ArgumentCaptor<Boolean> activeCaptor = ArgumentCaptor.forClass(Boolean.class);
        verify(policyApi).createPolicy(captor.capture(), activeCaptor.capture());
        assertEquals(captor.getValue().getName(), "Test Policy");
        assertEquals(captor.getValue().getDescription(), "Test Description");
        assertEquals(captor.getValue().getType(), PolicyType.OKTA_SIGN_ON);
        assertEquals(captor.getValue().getPriority(), Integer.valueOf(1));
        assertEquals(captor.getValue().getStatus(), LifecycleStatus.ACTIVE);
        assertTrue(activeCaptor.getValue());
    }

    @Test
    public void testBuildWithInactiveStatus() {
        DefaultPolicyBuilder<com.okta.sdk.resource.policy.PolicyBuilder> builder = new DefaultPolicyBuilder<>();
        builder.setName("Inactive Policy")
            .setType(PolicyType.PASSWORD)
            .setStatus(LifecycleStatus.INACTIVE);

        builder.buildAndCreate(policyApi);

        ArgumentCaptor<Boolean> activeCaptor = ArgumentCaptor.forClass(Boolean.class);
        verify(policyApi).createPolicy(any(Policy.class), activeCaptor.capture());
        assertFalse(activeCaptor.getValue());
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testBuildWithNoPolicyTypeThrows() {
        DefaultPolicyBuilder<com.okta.sdk.resource.policy.PolicyBuilder> builder = new DefaultPolicyBuilder<>();
        builder.setName("No Type Policy");
        builder.buildAndCreate(policyApi);
    }
}
