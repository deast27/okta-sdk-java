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
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.okta.sdk.resource.model.AssignRoleToUser201Response;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.RoleAssignmentType;
import com.okta.sdk.resource.model.RoleType;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class AssignRoleToUserResponseDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.addMixIn(AssignRoleToUser201Response.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(AssignRoleToUser201Response.class,
            new AssignRoleToUserResponseDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withAllFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userRole123\"," +
            "\"label\": \"User Administrator\"," +
            "\"assignmentType\": \"USER\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"USER_ADMIN\"," +
            "\"created\": \"2024-02-10T09:00:00Z\"," +
            "\"lastUpdated\": \"2024-05-20T16:30:00Z\"" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json,
            AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userRole123");
        assertEquals(result.getLabel(), "User Administrator");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.USER);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.USER_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"userMin\"}";

        AssignRoleToUser201Response result = objectMapper.readValue(json,
            AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userMin");
        assertNull(result.getLabel());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userNulls\"," +
            "\"label\": null," +
            "\"assignmentType\": null," +
            "\"status\": null," +
            "\"type\": null," +
            "\"created\": null," +
            "\"lastUpdated\": null" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json,
            AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userNulls");
        assertNull(result.getLabel());
    }

    @Test
    public void testDeserialize_withCustomRoleFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userCustom\"," +
            "\"type\": \"CUSTOM\"," +
            "\"resource-set\": \"iam_resource_set_user\"," +
            "\"role\": \"cr0user\"" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json,
            AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userCustom");
        assertEquals(result.getResourceSet(), "iam_resource_set_user");
        assertEquals(result.getRole(), "cr0user");
    }

    @Test
    public void testDeserialize_withInvalidEnumValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userBadEnum\"," +
            "\"type\": \"BOGUS_TYPE\"," +
            "\"status\": \"BOGUS_STATUS\"," +
            "\"assignmentType\": \"BOGUS_ASSIGNMENT\"" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json,
            AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userBadEnum");
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        AssignRoleToUser201Response result = objectMapper.readValue(json,
            AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertNull(result.getId());
    }

    @Test
    public void testDeserialize_withEmbeddedAndLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userLinks\"," +
            "\"type\": \"MOBILE_ADMIN\"," +
            "\"_embedded\": {}," +
            "\"_links\": {}" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json,
            AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userLinks");
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ bad }", AssignRoleToUser201Response.class);
    }
}
