/*
 * Copyright 2024-Present Okta, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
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
    public void testDeserialize_withAllStandardFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"city\": \"San Francisco\"," +
            "\"costCenter\": \"CC123\"," +
            "\"countryCode\": \"US\"," +
            "\"department\": \"Engineering\"," +
            "\"displayName\": \"Joe Coder\"," +
            "\"division\": \"Product\"," +
            "\"email\": \"joe@example.com\"," +
            "\"employeeNumber\": \"E001\"," +
            "\"firstName\": \"Joe\"," +
            "\"honorificPrefix\": \"Mr.\"," +
            "\"honorificSuffix\": \"Jr.\"," +
            "\"lastName\": \"Coder\"," +
            "\"locale\": \"en_US\"," +
            "\"login\": \"joe@example.com\"," +
            "\"manager\": \"Jane Boss\"," +
            "\"managerId\": \"M001\"," +
            "\"middleName\": \"A\"," +
            "\"mobilePhone\": \"+1-555-0100\"," +
            "\"nickName\": \"Joey\"," +
            "\"organization\": \"Acme Inc\"," +
            "\"postalAddress\": \"123 Main St\"," +
            "\"preferredLanguage\": \"en\"," +
            "\"primaryPhone\": \"+1-555-0101\"," +
            "\"profileUrl\": \"https://example.com/joe\"," +
            "\"secondEmail\": \"joe2@example.com\"," +
            "\"state\": \"CA\"," +
            "\"streetAddress\": \"123 Main St\"," +
            "\"timezone\": \"America/Los_Angeles\"," +
            "\"title\": \"Senior Engineer\"," +
            "\"userType\": \"Employee\"," +
            "\"zipCode\": \"94105\"" +
            "}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getCity(), "San Francisco");
        assertEquals(result.getCostCenter(), "CC123");
        assertEquals(result.getCountryCode(), "US");
        assertEquals(result.getDepartment(), "Engineering");
        assertEquals(result.getDisplayName(), "Joe Coder");
        assertEquals(result.getDivision(), "Product");
        assertEquals(result.getEmail(), "joe@example.com");
        assertEquals(result.getEmployeeNumber(), "E001");
        assertEquals(result.getFirstName(), "Joe");
        assertEquals(result.getHonorificPrefix(), "Mr.");
        assertEquals(result.getHonorificSuffix(), "Jr.");
        assertEquals(result.getLastName(), "Coder");
        assertEquals(result.getLocale(), "en_US");
        assertEquals(result.getLogin(), "joe@example.com");
        assertEquals(result.getManager(), "Jane Boss");
        assertEquals(result.getManagerId(), "M001");
        assertEquals(result.getMiddleName(), "A");
        assertEquals(result.getMobilePhone(), "+1-555-0100");
        assertEquals(result.getNickName(), "Joey");
        assertEquals(result.getOrganization(), "Acme Inc");
        assertEquals(result.getPostalAddress(), "123 Main St");
        assertEquals(result.getPreferredLanguage(), "en");
        assertEquals(result.getPrimaryPhone(), "+1-555-0101");
        assertEquals(result.getProfileUrl(), "https://example.com/joe");
        assertEquals(result.getSecondEmail(), "joe2@example.com");
        assertEquals(result.getState(), "CA");
        assertEquals(result.getStreetAddress(), "123 Main St");
        assertEquals(result.getTimezone(), "America/Los_Angeles");
        assertEquals(result.getTitle(), "Senior Engineer");
        assertEquals(result.getUserType(), "Employee");
        assertEquals(result.getZipCode(), "94105");
    }

    @Test
    public void testDeserialize_withAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"firstName\": \"Joe\"," +
            "\"lastName\": \"Coder\"," +
            "\"customField1\": \"customValue1\"," +
            "\"customField2\": 42" +
            "}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getFirstName(), "Joe");
        assertEquals(result.getLastName(), "Coder");
        assertEquals(result.getAdditionalProperties().get("customField1"), "customValue1");
        assertEquals(result.getAdditionalProperties().get("customField2"), 42);
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertNull(result.getFirstName());
        assertNull(result.getLastName());
        assertNull(result.getEmail());
    }

    @Test
    public void testDeserialize_withOnlyAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{\"customAttr\": \"value\", \"anotherCustom\": true}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getAdditionalProperties().get("customAttr"), "value");
        assertEquals(result.getAdditionalProperties().get("anotherCustom"), true);
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"email\": \"test@example.com\", \"login\": \"test@example.com\"}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getEmail(), "test@example.com");
        assertEquals(result.getLogin(), "test@example.com");
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", UserProfile.class);
    }

    @Test
    public void testConstructor_withNullClass() {
        UserProfileDeserializer deserializer = new UserProfileDeserializer(null);
        assertNotNull(deserializer);
    }

    @Test
    public void testConstructor_default() {
        UserProfileDeserializer deserializer = new UserProfileDeserializer();
        assertNotNull(deserializer);
    }
}
