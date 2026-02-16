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
            "\"costCenter\": \"Engineering\"," +
            "\"countryCode\": \"US\"," +
            "\"department\": \"Platform\"," +
            "\"displayName\": \"Joe Coder\"," +
            "\"division\": \"Tech\"," +
            "\"email\": \"joe@example.com\"," +
            "\"employeeNumber\": \"E12345\"," +
            "\"firstName\": \"Joe\"," +
            "\"honorificPrefix\": \"Mr.\"," +
            "\"honorificSuffix\": \"Jr.\"," +
            "\"lastName\": \"Coder\"," +
            "\"locale\": \"en_US\"," +
            "\"login\": \"joe@example.com\"," +
            "\"manager\": \"Jane Manager\"," +
            "\"managerId\": \"M001\"," +
            "\"middleName\": \"Michael\"," +
            "\"mobilePhone\": \"555-0100\"," +
            "\"nickName\": \"Joey\"," +
            "\"organization\": \"Okta\"," +
            "\"postalAddress\": \"123 Main St\"," +
            "\"preferredLanguage\": \"en\"," +
            "\"primaryPhone\": \"555-0101\"," +
            "\"profileUrl\": \"https://example.com/joe\"," +
            "\"secondEmail\": \"joe2@example.com\"," +
            "\"state\": \"CA\"," +
            "\"streetAddress\": \"123 Main St\"," +
            "\"timezone\": \"America/Los_Angeles\"," +
            "\"title\": \"Engineer\"," +
            "\"userType\": \"Employee\"," +
            "\"zipCode\": \"94105\"" +
            "}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getCity(), "San Francisco");
        assertEquals(result.getCostCenter(), "Engineering");
        assertEquals(result.getCountryCode(), "US");
        assertEquals(result.getDepartment(), "Platform");
        assertEquals(result.getDisplayName(), "Joe Coder");
        assertEquals(result.getDivision(), "Tech");
        assertEquals(result.getEmail(), "joe@example.com");
        assertEquals(result.getEmployeeNumber(), "E12345");
        assertEquals(result.getFirstName(), "Joe");
        assertEquals(result.getHonorificPrefix(), "Mr.");
        assertEquals(result.getHonorificSuffix(), "Jr.");
        assertEquals(result.getLastName(), "Coder");
        assertEquals(result.getLocale(), "en_US");
        assertEquals(result.getLogin(), "joe@example.com");
        assertEquals(result.getManager(), "Jane Manager");
        assertEquals(result.getManagerId(), "M001");
        assertEquals(result.getMiddleName(), "Michael");
        assertEquals(result.getMobilePhone(), "555-0100");
        assertEquals(result.getNickName(), "Joey");
        assertEquals(result.getOrganization(), "Okta");
        assertEquals(result.getPostalAddress(), "123 Main St");
        assertEquals(result.getPreferredLanguage(), "en");
        assertEquals(result.getPrimaryPhone(), "555-0101");
        assertEquals(result.getProfileUrl(), "https://example.com/joe");
        assertEquals(result.getSecondEmail(), "joe2@example.com");
        assertEquals(result.getState(), "CA");
        assertEquals(result.getStreetAddress(), "123 Main St");
        assertEquals(result.getTimezone(), "America/Los_Angeles");
        assertEquals(result.getTitle(), "Engineer");
        assertEquals(result.getUserType(), "Employee");
        assertEquals(result.getZipCode(), "94105");
    }

    @Test
    public void testDeserialize_withAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"firstName\": \"Joe\"," +
            "\"lastName\": \"Coder\"," +
            "\"customAttr1\": \"customValue1\"," +
            "\"customAttr2\": 42" +
            "}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getFirstName(), "Joe");
        assertEquals(result.getLastName(), "Coder");
        assertEquals(result.getAdditionalProperties().get("customAttr1"), "customValue1");
        assertEquals(result.getAdditionalProperties().get("customAttr2"), 42);
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertNull(result.getFirstName());
        assertNull(result.getLastName());
        assertNull(result.getEmail());
        assertTrue(result.getAdditionalProperties().isEmpty());
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"login\": \"joe@example.com\", \"email\": \"joe@example.com\"}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getLogin(), "joe@example.com");
        assertEquals(result.getEmail(), "joe@example.com");
        assertNull(result.getCity());
    }

    @Test
    public void testDeserialize_withOnlyAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{\"custom1\": \"val1\", \"custom2\": true, \"custom3\": [1,2,3]}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getAdditionalProperties().get("custom1"), "val1");
        assertEquals(result.getAdditionalProperties().get("custom2"), true);
        assertNotNull(result.getAdditionalProperties().get("custom3"));
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", UserProfile.class);
    }
}
