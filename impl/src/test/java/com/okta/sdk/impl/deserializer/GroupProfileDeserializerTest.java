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
import com.okta.sdk.resource.model.GroupProfile;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GroupProfileDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(GroupProfile.class, new GroupProfileDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withAllFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"name\": \"Test Group\"," +
            "\"description\": \"A test group\"," +
            "\"windowsDomainQualifiedName\": \"DOMAIN\\\\TestGroup\"," +
            "\"dn\": \"CN=TestGroup,OU=Groups,DC=example,DC=com\"," +
            "\"externalId\": \"ext-123\"," +
            "\"samAccountName\": \"TestGroup\"" +
            "}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "Test Group");
        assertEquals(result.getDescription(), "A test group");
        assertEquals(result.getWindowsDomainQualifiedName(), "DOMAIN\\TestGroup");
        assertEquals(result.getDn(), "CN=TestGroup,OU=Groups,DC=example,DC=com");
        assertEquals(result.getExternalId(), "ext-123");
        assertEquals(result.getSamAccountName(), "TestGroup");
    }

    @Test
    public void testDeserialize_withNameOnly_succeeds() throws JsonProcessingException {
        String json = "{\"name\": \"Simple Group\"}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "Simple Group");
        assertNull(result.getDescription());
        assertNull(result.getDn());
    }

    @Test
    public void testDeserialize_withDescriptionOnly_succeeds() throws JsonProcessingException {
        String json = "{\"description\": \"Just a description\"}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertNull(result.getName());
        assertEquals(result.getDescription(), "Just a description");
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{\"name\": null}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertNull(result.getName());
        assertNull(result.getDescription());
    }

    @Test
    public void testDeserialize_withUnknownFields_ignoresThem() throws JsonProcessingException {
        String json = "{\"name\": \"Group\", \"unknownField\": \"value\"}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "Group");
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ not valid }", GroupProfile.class);
    }

    @Test
    public void testConstructor_withNullClass() {
        GroupProfileDeserializer deserializer = new GroupProfileDeserializer(null);
        assertNotNull(deserializer);
    }

    @Test
    public void testConstructor_default() {
        GroupProfileDeserializer deserializer = new GroupProfileDeserializer();
        assertNotNull(deserializer);
    }
}
