package com.okta.sdk.impl.resource;

import com.okta.sdk.resource.api.UserApi;
import com.okta.sdk.resource.model.*;
import com.okta.sdk.resource.user.UserBuilder;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class DefaultUserBuilderExtendedTest {

    private UserApi userApi;

    @BeforeMethod
    public void setUp() {
        userApi = mock(UserApi.class);
        when(userApi.createUser(any(CreateUserRequest.class), any(), anyBoolean(), any()))
            .thenReturn(new User());
    }

    @Test
    public void testBuildWithAllProfileFields() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setMiddleName("M")
            .setLogin("joe@example.com")
            .setSecondEmail("joe2@example.com")
            .setMobilePhone("555-1234")
            .setHonorificPrefix("Mr.")
            .setHonorificSuffix("Jr.")
            .setTitle("Engineer")
            .setDisplayName("Joe Coder")
            .setNickName("joey")
            .setProfileUrl("https://example.com/joe")
            .setPrimaryPhone("555-5678")
            .setStreetAddress("123 Main St")
            .setCity("Anytown")
            .setState("CA")
            .setZipCode("12345")
            .setCountryCode("US")
            .setPostalAddress("123 Main St, Anytown, CA")
            .setPreferredLanguage("en")
            .setLocale("en_US")
            .setTimezone("America/Los_Angeles")
            .setEmployeeNumber("E001")
            .setCostCenter("CC1")
            .setOrganization("Okta")
            .setDivision("Engineering")
            .setDepartment("SDK")
            .setManagerId("mgr001")
            .setManager("Jane Manager");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        CreateUserRequest req = captor.getValue();
        UserProfile profile = req.getProfile();

        assertEquals(profile.getEmail(), "joe@example.com");
        assertEquals(profile.getFirstName(), "Joe");
        assertEquals(profile.getLastName(), "Coder");
        assertEquals(profile.getMiddleName(), "M");
        assertEquals(profile.getLogin(), "joe@example.com");
        assertEquals(profile.getSecondEmail(), "joe2@example.com");
        assertEquals(profile.getMobilePhone(), "555-1234");
        assertEquals(profile.getHonorificPrefix(), "Mr.");
        assertEquals(profile.getHonorificSuffix(), "Jr.");
        assertEquals(profile.getTitle(), "Engineer");
        assertEquals(profile.getDisplayName(), "Joe Coder");
        assertEquals(profile.getNickName(), "joey");
        assertEquals(profile.getProfileUrl(), "https://example.com/joe");
        assertEquals(profile.getPrimaryPhone(), "555-5678");
        assertEquals(profile.getStreetAddress(), "123 Main St");
        assertEquals(profile.getCity(), "Anytown");
        assertEquals(profile.getState(), "CA");
        assertEquals(profile.getZipCode(), "12345");
        assertEquals(profile.getCountryCode(), "US");
        assertEquals(profile.getPostalAddress(), "123 Main St, Anytown, CA");
        assertEquals(profile.getPreferredLanguage(), "en");
        assertEquals(profile.getLocale(), "en_US");
        assertEquals(profile.getTimezone(), "America/Los_Angeles");
        assertEquals(profile.getEmployeeNumber(), "E001");
        assertEquals(profile.getCostCenter(), "CC1");
        assertEquals(profile.getOrganization(), "Okta");
        assertEquals(profile.getDivision(), "Engineering");
        assertEquals(profile.getDepartment(), "SDK");
        assertEquals(profile.getManagerId(), "mgr001");
        assertEquals(profile.getManager(), "Jane Manager");
    }

    @Test
    public void testLoginDefaultsToEmail() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        assertEquals(captor.getValue().getProfile().getLogin(), "joe@example.com");
    }

    @Test
    public void testBuildWithPassword() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setPassword("P@ssw0rd".toCharArray());

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        assertNotNull(captor.getValue().getCredentials());
        assertNotNull(captor.getValue().getCredentials().getPassword());
    }

    @Test
    public void testBuildWithSecurityQuestion() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setSecurityQuestion("What is your pet?")
            .setSecurityQuestionAnswer("Spot");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        RecoveryQuestionCredential question = captor.getValue().getCredentials().getRecoveryQuestion();
        assertEquals(question.getQuestion(), "What is your pet?");
        assertEquals(question.getAnswer(), "Spot");
    }

    @Test
    public void testBuildWithProvider() {
        UserBuilder builder = new DefaultUserBuilder();
        AuthenticationProvider provider = new AuthenticationProvider();
        provider.setType(AuthenticationProviderType.OKTA);
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setProvider(provider);

        builder.buildAndCreate(userApi);

        ArgumentCaptor<Boolean> providerCaptor = ArgumentCaptor.forClass(Boolean.class);
        verify(userApi).createUser(any(CreateUserRequest.class), isNull(), providerCaptor.capture(), isNull());
        assertTrue(providerCaptor.getValue());
    }

    @Test
    public void testBuildWithActive() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setActive(true);

        builder.buildAndCreate(userApi);

        ArgumentCaptor<Boolean> activeCaptor = ArgumentCaptor.forClass(Boolean.class);
        verify(userApi).createUser(any(CreateUserRequest.class), activeCaptor.capture(), eq(false), isNull());
        assertTrue(activeCaptor.getValue());
    }

    @Test
    public void testBuildWithGroups() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setGroups(new ArrayList<>(Arrays.asList("group1", "group2")))
            .addGroup("group3");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        List<String> groupIds = captor.getValue().getGroupIds();
        assertEquals(groupIds.size(), 3);
        assertTrue(groupIds.contains("group1"));
        assertTrue(groupIds.contains("group3"));
    }

    @Test
    public void testBuildWithUserType() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setType("typeId123");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        assertNotNull(captor.getValue().getType());
        assertEquals(captor.getValue().getType().getId(), "typeId123");
    }

    @Test
    public void testBuildWithNextLogin() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setNextLogin(UserNextLogin.CHANGE_PASSWORD);

        builder.buildAndCreate(userApi);

        verify(userApi).createUser(any(CreateUserRequest.class), isNull(), eq(false), eq(UserNextLogin.CHANGE_PASSWORD));
    }

    @Test
    public void testBuildWithBcryptPasswordHash() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setBcryptPasswordHash("hashedvalue", "saltsalt", 10);

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        PasswordCredentialHash hash = captor.getValue().getCredentials().getPassword().getHash();
        assertEquals(hash.getAlgorithm(), PasswordCredentialHashAlgorithm.BCRYPT);
        assertEquals(hash.getWorkFactor(), Integer.valueOf(10));
        assertEquals(hash.getSalt(), "saltsalt");
        assertEquals(hash.getValue(), "hashedvalue");
    }

    @Test
    public void testBuildWithBcryptPasswordHashString() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setBcryptPasswordHash("$2a$10$aabbccddeeaabbccddeeaabbccddeeaabbccddeeaabbccddeeff");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        assertNotNull(captor.getValue().getCredentials().getPassword().getHash());
    }

    @Test
    public void testBuildWithSha256PasswordHash() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setSha256PasswordHash("hashvalue", "saltvalue", "PREFIX");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        PasswordCredentialHash hash = captor.getValue().getCredentials().getPassword().getHash();
        assertEquals(hash.getAlgorithm(), PasswordCredentialHashAlgorithm.SHA_256);
        assertEquals(hash.getSalt(), "saltvalue");
        assertEquals(hash.getSaltOrder(), "PREFIX");
    }

    @Test
    public void testBuildWithSha512PasswordHash() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setSha512PasswordHash("hashvalue", "saltvalue", "POSTFIX");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        PasswordCredentialHash hash = captor.getValue().getCredentials().getPassword().getHash();
        assertEquals(hash.getAlgorithm(), PasswordCredentialHashAlgorithm.SHA_512);
    }

    @Test
    public void testBuildWithSha1PasswordHash() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setSha1PasswordHash("hashvalue", "saltvalue", "PREFIX");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        PasswordCredentialHash hash = captor.getValue().getCredentials().getPassword().getHash();
        assertEquals(hash.getAlgorithm(), PasswordCredentialHashAlgorithm.SHA_1);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testBuildWithPasswordAndHashThrows() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setPassword("password".toCharArray())
            .setBcryptPasswordHash("hashedvalue", "saltsalt", 10);

        builder.buildAndCreate(userApi);
    }

    @Test
    public void testBuildWithPasswordHookImport() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .usePasswordHookForImport();

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        assertEquals(captor.getValue().getCredentials().getPassword().getHook().getType(), "default");
    }

    @Test
    public void testBuildWithPasswordHookImportCustomType() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .usePasswordHookForImport("custom");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        assertEquals(captor.getValue().getCredentials().getPassword().getHook().getType(), "custom");
    }

    @Test
    public void testBuildWithCustomProfileProperty() {
        UserBuilder builder = new DefaultUserBuilder();
        builder.setEmail("joe@example.com")
            .setFirstName("Joe")
            .setLastName("Coder")
            .setCustomProfileProperty("customField", "customValue");

        builder.buildAndCreate(userApi);

        ArgumentCaptor<CreateUserRequest> captor = ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userApi).createUser(captor.capture(), isNull(), eq(false), isNull());
        assertEquals(captor.getValue().getProfile().getAdditionalProperties().get("customField"), "customValue");
    }
}
