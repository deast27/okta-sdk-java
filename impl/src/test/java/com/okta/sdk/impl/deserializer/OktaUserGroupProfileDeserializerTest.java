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
import com.okta.sdk.resource.model.OktaUserGroupProfile;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class OktaUserGroupProfileDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(OktaUserGroupProfile.class, new OktaUserGroupProfileDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withNameAndDescription_succeeds() throws JsonProcessingException {
        String json = "{\"name\": \"Engineering\", \"description\": \"Engineering team\"}";

        OktaUserGroupProfile result = objectMapper.readValue(json, OktaUserGroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "Engineering");
        assertEquals(result.getDescription(), "Engineering team");
        assertTrue(result.getAdditionalProperties().isEmpty());
    }

    @Test
    public void testDeserialize_withAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"name\": \"TestGroup\"," +
            "\"description\": \"A test group\"," +
            "\"customProp1\": \"value1\"," +
            "\"customProp2\": 42," +
            "\"customProp3\": true" +
            "}";

        OktaUserGroupProfile result = objectMapper.readValue(json, OktaUserGroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "TestGroup");
        assertEquals(result.getDescription(), "A test group");
        assertEquals(result.getAdditionalProperties().get("customProp1"), "value1");
        assertEquals(result.getAdditionalProperties().get("customProp2"), 42);
        assertEquals(result.getAdditionalProperties().get("customProp3"), true);
    }

    @Test
    public void testDeserialize_withOnlyAdditionalProperties_succeeds() throws JsonProcessingException {
        String json = "{\"custom1\": \"val1\", \"custom2\": \"val2\"}";

        OktaUserGroupProfile result = objectMapper.readValue(json, OktaUserGroupProfile.class);

        assertNotNull(result);
        assertNull(result.getName());
        assertNull(result.getDescription());
        assertEquals(result.getAdditionalProperties().get("custom1"), "val1");
        assertEquals(result.getAdditionalProperties().get("custom2"), "val2");
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        OktaUserGroupProfile result = objectMapper.readValue(json, OktaUserGroupProfile.class);

        assertNotNull(result);
        assertNull(result.getName());
        assertNull(result.getDescription());
        assertTrue(result.getAdditionalProperties().isEmpty());
    }

    @Test
    public void testDeserialize_withNameOnly_succeeds() throws JsonProcessingException {
        String json = "{\"name\": \"OnlyName\"}";

        OktaUserGroupProfile result = objectMapper.readValue(json, OktaUserGroupProfile.class);

        assertNotNull(result);
        assertEquals(result.getName(), "OnlyName");
        assertNull(result.getDescription());
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", OktaUserGroupProfile.class);
    }
}
