package com.okta.sdk.impl.deserializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.okta.sdk.resource.model.UserProfile;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class UserProfileDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(UserProfile.class, new UserProfileDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserializeAllStandardFields() throws JsonProcessingException {
        String json = "{" +
            "\"city\": \"San Francisco\"," +
            "\"costCenter\": \"CC1\"," +
            "\"countryCode\": \"US\"," +
            "\"department\": \"Engineering\"," +
            "\"displayName\": \"Joe Coder\"," +
            "\"division\": \"R&D\"," +
            "\"email\": \"joe@example.com\"," +
            "\"employeeNumber\": \"E001\"," +
            "\"firstName\": \"Joe\"," +
            "\"honorificPrefix\": \"Mr.\"," +
            "\"honorificSuffix\": \"Jr.\"," +
            "\"lastName\": \"Coder\"," +
            "\"locale\": \"en_US\"," +
            "\"login\": \"joe@example.com\"," +
            "\"manager\": \"Jane\"," +
            "\"managerId\": \"mgr1\"," +
            "\"middleName\": \"M\"," +
            "\"mobilePhone\": \"555-1234\"," +
            "\"nickName\": \"joey\"," +
            "\"organization\": \"Okta\"," +
            "\"postalAddress\": \"123 Main St\"," +
            "\"preferredLanguage\": \"en\"," +
            "\"primaryPhone\": \"555-5678\"," +
            "\"profileUrl\": \"https://example.com\"," +
            "\"secondEmail\": \"joe2@example.com\"," +
            "\"state\": \"CA\"," +
            "\"streetAddress\": \"123 Main St\"," +
            "\"timezone\": \"PST\"," +
            "\"title\": \"Engineer\"," +
            "\"userType\": \"Employee\"," +
            "\"zipCode\": \"94105\"" +
            "}";

        UserProfile profile = objectMapper.readValue(json, UserProfile.class);

        assertEquals(profile.getCity(), "San Francisco");
        assertEquals(profile.getCostCenter(), "CC1");
        assertEquals(profile.getCountryCode(), "US");
        assertEquals(profile.getDepartment(), "Engineering");
        assertEquals(profile.getDisplayName(), "Joe Coder");
        assertEquals(profile.getDivision(), "R&D");
        assertEquals(profile.getEmail(), "joe@example.com");
        assertEquals(profile.getEmployeeNumber(), "E001");
        assertEquals(profile.getFirstName(), "Joe");
        assertEquals(profile.getHonorificPrefix(), "Mr.");
        assertEquals(profile.getHonorificSuffix(), "Jr.");
        assertEquals(profile.getLastName(), "Coder");
        assertEquals(profile.getLocale(), "en_US");
        assertEquals(profile.getLogin(), "joe@example.com");
        assertEquals(profile.getManager(), "Jane");
        assertEquals(profile.getManagerId(), "mgr1");
        assertEquals(profile.getMiddleName(), "M");
        assertEquals(profile.getMobilePhone(), "555-1234");
        assertEquals(profile.getNickName(), "joey");
        assertEquals(profile.getOrganization(), "Okta");
        assertEquals(profile.getPostalAddress(), "123 Main St");
        assertEquals(profile.getPreferredLanguage(), "en");
        assertEquals(profile.getPrimaryPhone(), "555-5678");
        assertEquals(profile.getProfileUrl(), "https://example.com");
        assertEquals(profile.getSecondEmail(), "joe2@example.com");
        assertEquals(profile.getState(), "CA");
        assertEquals(profile.getStreetAddress(), "123 Main St");
        assertEquals(profile.getTimezone(), "PST");
        assertEquals(profile.getTitle(), "Engineer");
        assertEquals(profile.getUserType(), "Employee");
        assertEquals(profile.getZipCode(), "94105");
    }

    @Test
    public void testDeserializeWithAdditionalProperties() throws JsonProcessingException {
        String json = "{\"firstName\": \"Joe\", \"customField\": \"customValue\", \"anotherField\": 42}";

        UserProfile profile = objectMapper.readValue(json, UserProfile.class);

        assertEquals(profile.getFirstName(), "Joe");
        assertEquals(profile.getAdditionalProperties().get("customField"), "customValue");
        assertEquals(profile.getAdditionalProperties().get("anotherField"), 42);
    }

    @Test
    public void testDeserializeEmptyJson() throws JsonProcessingException {
        String json = "{}";
        UserProfile profile = objectMapper.readValue(json, UserProfile.class);
        assertNotNull(profile);
    }

    @Test
    public void testConstructors() {
        UserProfileDeserializer d1 = new UserProfileDeserializer();
        UserProfileDeserializer d2 = new UserProfileDeserializer(UserProfile.class);
        assertNotNull(d1);
        assertNotNull(d2);
    }
}
