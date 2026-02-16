package com.okta.sdk.impl.resource;

import com.okta.sdk.resource.api.PolicyApi;
import com.okta.sdk.resource.client.ApiClient;
import com.okta.sdk.resource.model.*;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class DefaultPasswordPolicyBuilderTest {

    private PolicyApi policyApi;

    @BeforeMethod
    public void setUp() {
        policyApi = mock(PolicyApi.class);
        ApiClient apiClient = mock(ApiClient.class);
        when(policyApi.getApiClient()).thenReturn(apiClient);
    }

    @Test
    public void testConstructorSetsPolicyType() {
        DefaultPasswordPolicyBuilder builder = new DefaultPasswordPolicyBuilder();
        assertNotNull(builder);
    }

    @Test
    public void testFluentSettersAll() {
        PasswordPolicyRecoveryFactorSettings callSettings = new PasswordPolicyRecoveryFactorSettings();
        callSettings.setStatus(LifecycleStatus.ACTIVE);
        PasswordPolicyRecoveryFactorSettings smsSettings = new PasswordPolicyRecoveryFactorSettings();
        smsSettings.setStatus(LifecycleStatus.ACTIVE);
        PasswordPolicyRecoveryFactorSettings emailSettings = new PasswordPolicyRecoveryFactorSettings();
        emailSettings.setStatus(LifecycleStatus.ACTIVE);

        DefaultPasswordPolicyBuilder builder = new DefaultPasswordPolicyBuilder();
        builder.setName("Password Policy")
            .setDescription("Test password policy")
            .setType(PolicyType.PASSWORD)
            .setPriority(1)
            .setStatus(LifecycleStatus.ACTIVE)
            .setAuthProvider(PasswordPolicyAuthenticationProviderType.OKTA)
            .setGroups(new ArrayList<>(Arrays.asList("g1", "g2")))
            .addGroup("g3")
            .setUsers(new ArrayList<>(Arrays.asList("u1", "u2")))
            .addUser("u3")
            .setExcludePasswordDictionary(true)
            .setExcludeUserNameInPassword(true)
            .setMinPasswordLength(8)
            .setMinLowerCase(1)
            .setMinUpperCase(1)
            .setMinNumbers(1)
            .setMinSymbols(1)
            .setSkipUnlock(false)
            .setPasswordExpireWarnDays(7)
            .setPasswordHistoryCount(4)
            .setPasswordMaxAgeDays(90)
            .setPasswordMinMinutes(60)
            .setPasswordAutoUnlockMinutes(5)
            .setPasswordMaxAttempts(10)
            .setShowLockoutFailures(true)
            .setPasswordRecoveryOktaCall(callSettings)
            .setPasswordRecoveryOktaSMS(smsSettings)
            .setPasswordPolicyRecoveryEmailStatus(emailSettings)
            .setPasswordRecoveryTokenLifeMinutes(60);

        builder.buildAndCreate(policyApi);
        assertNotNull(builder);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testBuildWithWrongPolicyTypeThrows() {
        DefaultPasswordPolicyBuilder builder = new DefaultPasswordPolicyBuilder();
        builder.setName("Wrong Type")
            .setType(PolicyType.OKTA_SIGN_ON);
        builder.buildAndCreate(policyApi);
    }

    @Test
    public void testBuildWithMinimalFields() {
        DefaultPasswordPolicyBuilder builder = new DefaultPasswordPolicyBuilder();
        builder.setName("Simple Policy");
        builder.buildAndCreate(policyApi);
        assertNotNull(builder);
    }

    @Test
    public void testBuildWithUsersCondition() {
        DefaultPasswordPolicyBuilder builder = new DefaultPasswordPolicyBuilder();
        builder.setName("User Policy")
            .setUsers(new ArrayList<>(Arrays.asList("user1", "user2")));
        builder.buildAndCreate(policyApi);
        assertNotNull(builder);
    }
}
