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
    public void testDeserialize_withAllKnownFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"name\": \"Engineering\"," +
            "\"description\": \"Engineering team group\"," +
            "\"windowsDomainQualifiedName\": \"DOMAIN\\\\Engineering\"," +
            "\"dn\": \"CN=Engineering,OU=Groups,DC=example,DC=com\"," +
            "\"externalId\": \"ext-12345\"," +
            "\"samAccountName\": \"Engineering\"" +
            "}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "Engineering");
        assertEquals(result.getDescription(), "Engineering team group");
        assertEquals(result.getWindowsDomainQualifiedName(), "DOMAIN\\Engineering");
        assertEquals(result.getDn(), "CN=Engineering,OU=Groups,DC=example,DC=com");
        assertEquals(result.getExternalId(), "ext-12345");
        assertEquals(result.getSamAccountName(), "Engineering");
    }

    @Test
    public void testDeserialize_withNameAndDescriptionOnly_succeeds() throws JsonProcessingException {
        String json = "{\"name\": \"Admins\", \"description\": \"Admin group\"}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "Admins");
        assertEquals(result.getDescription(), "Admin group");
        assertNull(result.getWindowsDomainQualifiedName());
        assertNull(result.getDn());
        assertNull(result.getExternalId());
        assertNull(result.getSamAccountName());
    }

    @Test
    public void testDeserialize_withNameOnlyEmptyDescription_succeeds() throws JsonProcessingException {
        String json = "{\"name\": null, \"description\": null}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertNull(result.getName());
        assertNull(result.getDescription());
    }

    @Test
    public void testDeserialize_withUnknownFields_ignoresThem() throws JsonProcessingException {
        String json = "{" +
            "\"name\": \"TestGroup\"," +
            "\"unknownField1\": \"value1\"," +
            "\"unknownField2\": 123" +
            "}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "TestGroup");
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", GroupProfile.class);
    }

    @Test
    public void testDeserialize_withNameOnly_succeeds() throws JsonProcessingException {
        String json = "{\"name\": \"OnlyName\"}";

        GroupProfile result = objectMapper.readValue(json, GroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "OnlyName");
        assertNull(result.getDescription());
    }
}
