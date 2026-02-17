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
            "\"displayName\": \"John Doe\"," +
            "\"division\": \"Tech\"," +
            "\"email\": \"john@example.com\"," +
            "\"employeeNumber\": \"E123\"," +
            "\"firstName\": \"John\"," +
            "\"honorificPrefix\": \"Mr.\"," +
            "\"honorificSuffix\": \"Jr.\"," +
            "\"lastName\": \"Doe\"," +
            "\"locale\": \"en_US\"," +
            "\"login\": \"john@example.com\"," +
            "\"manager\": \"Jane Manager\"," +
            "\"managerId\": \"mgr456\"," +
            "\"middleName\": \"Michael\"," +
            "\"mobilePhone\": \"+1-555-0100\"," +
            "\"nickName\": \"Johnny\"," +
            "\"organization\": \"Okta\"," +
            "\"postalAddress\": \"123 Main St\"," +
            "\"preferredLanguage\": \"en\"," +
            "\"primaryPhone\": \"+1-555-0101\"," +
            "\"profileUrl\": \"https://example.com/john\"," +
            "\"secondEmail\": \"john2@example.com\"," +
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
        assertEquals(result.getDisplayName(), "John Doe");
        assertEquals(result.getDivision(), "Tech");
        assertEquals(result.getEmail(), "john@example.com");
        assertEquals(result.getEmployeeNumber(), "E123");
        assertEquals(result.getFirstName(), "John");
        assertEquals(result.getHonorificPrefix(), "Mr.");
        assertEquals(result.getHonorificSuffix(), "Jr.");
        assertEquals(result.getLastName(), "Doe");
        assertEquals(result.getLocale(), "en_US");
        assertEquals(result.getLogin(), "john@example.com");
        assertEquals(result.getManager(), "Jane Manager");
        assertEquals(result.getManagerId(), "mgr456");
        assertEquals(result.getMiddleName(), "Michael");
        assertEquals(result.getMobilePhone(), "+1-555-0100");
        assertEquals(result.getNickName(), "Johnny");
        assertEquals(result.getOrganization(), "Okta");
        assertEquals(result.getPostalAddress(), "123 Main St");
        assertEquals(result.getPreferredLanguage(), "en");
        assertEquals(result.getPrimaryPhone(), "+1-555-0101");
        assertEquals(result.getProfileUrl(), "https://example.com/john");
        assertEquals(result.getSecondEmail(), "john2@example.com");
        assertEquals(result.getState(), "CA");
        assertEquals(result.getStreetAddress(), "123 Main St");
        assertEquals(result.getTimezone(), "America/Los_Angeles");
        assertEquals(result.getTitle(), "Engineer");
        assertEquals(result.getUserType(), "Employee");
        assertEquals(result.getZipCode(), "94105");
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";
        UserProfile result = objectMapper.readValue(json, UserProfile.class);
        assertNotNull(result);
    }

    @Test
    public void testDeserialize_withAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"firstName\": \"John\"," +
            "\"customField1\": \"custom1\"," +
            "\"customField2\": 42" +
            "}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getFirstName(), "John");
        assertEquals(result.getAdditionalProperties().get("customField1"), "custom1");
        assertEquals(result.getAdditionalProperties().get("customField2"), 42);
    }

    @Test
    public void testDeserialize_withOnlyAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{\"customA\": \"valueA\", \"customB\": \"valueB\"}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getAdditionalProperties().get("customA"), "valueA");
        assertEquals(result.getAdditionalProperties().get("customB"), "valueB");
    }

    @Test
    public void testDeserialize_withSubsetOfFields_succeeds() throws JsonProcessingException {
        String json = "{\"firstName\": \"Jane\", \"lastName\": \"Smith\", \"email\": \"jane@test.com\"}";

        UserProfile result = objectMapper.readValue(json, UserProfile.class);

        assertNotNull(result);
        assertEquals(result.getFirstName(), "Jane");
        assertEquals(result.getLastName(), "Smith");
        assertEquals(result.getEmail(), "jane@test.com");
        assertNull(result.getCity());
        assertNull(result.getDepartment());
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", UserProfile.class);
    }
}
