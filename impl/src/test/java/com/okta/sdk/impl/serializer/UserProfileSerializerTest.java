package com.okta.sdk.impl.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.okta.sdk.resource.model.UserProfile;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class UserProfileSerializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addSerializer(UserProfile.class, new UserProfileSerializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testSerializeAllFields() throws JsonProcessingException {
        UserProfile profile = new UserProfile();
        profile.setEmail("joe@example.com");
        profile.setLogin("joe@example.com");
        profile.setFirstName("Joe");
        profile.setLastName("Coder");
        profile.setLocale("en_US");
        profile.setCity("San Francisco");
        profile.setCountryCode("US");
        profile.setDepartment("Engineering");
        profile.setDisplayName("Joe Coder");
        profile.setDivision("R&D");
        profile.setCostCenter("CC1");
        profile.setEmployeeNumber("E001");
        profile.setHonorificPrefix("Mr.");
        profile.setHonorificSuffix("Jr.");
        profile.setManager("Jane");
        profile.setManagerId("mgr1");
        profile.setMiddleName("M");
        profile.setMobilePhone("555-1234");
        profile.setNickName("joey");
        profile.setOrganization("Okta");
        profile.setPostalAddress("123 Main St");
        profile.setPreferredLanguage("en");
        profile.setPrimaryPhone("555-5678");
        profile.setProfileUrl("https://example.com");
        profile.setSecondEmail("joe2@example.com");
        profile.setState("CA");
        profile.setStreetAddress("123 Main St");
        profile.setTimezone("PST");
        profile.setTitle("Engineer");
        profile.setUserType("Employee");
        profile.setZipCode("94105");

        String json = objectMapper.writeValueAsString(profile);

        assertNotNull(json);
        assertTrue(json.contains("\"email\":\"joe@example.com\""));
        assertTrue(json.contains("\"firstName\":\"Joe\""));
        assertTrue(json.contains("\"lastName\":\"Coder\""));
        assertTrue(json.contains("\"city\":\"San Francisco\""));
        assertTrue(json.contains("\"department\":\"Engineering\""));
        assertTrue(json.contains("\"displayName\":\"Joe Coder\""));
        assertTrue(json.contains("\"division\":\"R&D\""));
        assertTrue(json.contains("\"costCenter\":\"CC1\""));
        assertTrue(json.contains("\"employeeNumber\":\"E001\""));
        assertTrue(json.contains("\"honorificPrefix\":\"Mr.\""));
        assertTrue(json.contains("\"honorificSuffix\":\"Jr.\""));
        assertTrue(json.contains("\"manager\":\"Jane\""));
        assertTrue(json.contains("\"managerId\":\"mgr1\""));
        assertTrue(json.contains("\"middleName\":\"M\""));
        assertTrue(json.contains("\"mobilePhone\":\"555-1234\""));
        assertTrue(json.contains("\"nickName\":\"joey\""));
        assertTrue(json.contains("\"organization\":\"Okta\""));
        assertTrue(json.contains("\"postalAddress\":\"123 Main St\""));
        assertTrue(json.contains("\"preferredLanguage\":\"en\""));
        assertTrue(json.contains("\"primaryPhone\":\"555-5678\""));
        assertTrue(json.contains("\"profileUrl\":\"https://example.com\""));
        assertTrue(json.contains("\"secondEmail\":\"joe2@example.com\""));
        assertTrue(json.contains("\"state\":\"CA\""));
        assertTrue(json.contains("\"streetAddress\":\"123 Main St\""));
        assertTrue(json.contains("\"timezone\":\"PST\""));
        assertTrue(json.contains("\"title\":\"Engineer\""));
        assertTrue(json.contains("\"userType\":\"Employee\""));
        assertTrue(json.contains("\"zipCode\":\"94105\""));
    }

    @Test
    public void testSerializeEmptyProfile() throws JsonProcessingException {
        UserProfile profile = new UserProfile();
        String json = objectMapper.writeValueAsString(profile);
        assertNotNull(json);
        assertEquals(json, "{}");
    }

    @Test
    public void testSerializeWithAdditionalProperties() throws JsonProcessingException {
        UserProfile profile = new UserProfile();
        profile.setFirstName("Joe");
        profile.getAdditionalProperties().put("customField", "customValue");
        profile.getAdditionalProperties().put("anotherField", 42);

        String json = objectMapper.writeValueAsString(profile);

        assertNotNull(json);
        assertTrue(json.contains("\"customField\":\"customValue\""));
        assertTrue(json.contains("\"anotherField\":42"));
    }

    @Test
    public void testConstructors() {
        UserProfileSerializer s1 = new UserProfileSerializer();
        UserProfileSerializer s2 = new UserProfileSerializer(UserProfile.class);
        assertNotNull(s1);
        assertNotNull(s2);
    }
}
