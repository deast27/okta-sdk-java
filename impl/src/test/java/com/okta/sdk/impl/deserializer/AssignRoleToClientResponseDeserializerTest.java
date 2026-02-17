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
import com.okta.sdk.resource.model.AssignRoleToClient200Response;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.RoleAssignmentType;
import com.okta.sdk.resource.model.RoleType;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class AssignRoleToClientResponseDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.addMixIn(AssignRoleToClient200Response.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(AssignRoleToClient200Response.class,
            new AssignRoleToClientResponseDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withAllFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"clientRole123\"," +
            "\"label\": \"App Admin\"," +
            "\"assignmentType\": \"GROUP\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"APP_ADMIN\"," +
            "\"created\": \"2024-01-15T10:30:00Z\"," +
            "\"lastUpdated\": \"2024-06-20T14:45:00Z\"" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json,
            AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "clientRole123");
        assertEquals(result.getLabel(), "App Admin");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.GROUP);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.APP_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withCustomRoleFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"customClientRole\"," +
            "\"type\": \"CUSTOM\"," +
            "\"resource-set\": \"iam_resource_set_xyz\"," +
            "\"role\": \"cr0987654321\"" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json,
            AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "customClientRole");
        assertEquals(result.getResourceSet(), "iam_resource_set_xyz");
        assertEquals(result.getRole(), "cr0987654321");
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        AssignRoleToClient200Response result = objectMapper.readValue("{}",
            AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": null," +
            "\"label\": null," +
            "\"assignmentType\": null," +
            "\"status\": null," +
            "\"type\": null," +
            "\"created\": null," +
            "\"lastUpdated\": null" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json,
            AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getLabel());
    }

    @Test
    public void testDeserialize_withInvalidEnumValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"badEnums\"," +
            "\"type\": \"INVALID_TYPE\"," +
            "\"status\": \"INVALID_STATUS\"," +
            "\"assignmentType\": \"INVALID_ASSIGNMENT\"" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json,
            AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "badEnums");
    }

    @Test
    public void testDeserialize_withEmbedded_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"roleEmbed\"," +
            "\"type\": \"ORG_ADMIN\"," +
            "\"_embedded\": {}" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json,
            AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "roleEmbed");
        assertEquals(result.getType(), RoleType.ORG_ADMIN);
    }

    @Test
    public void testDeserialize_withLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"roleLinks\"," +
            "\"type\": \"HELP_DESK_ADMIN\"," +
            "\"_links\": {}" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json,
            AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "roleLinks");
        assertEquals(result.getType(), RoleType.HELP_DESK_ADMIN);
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", AssignRoleToClient200Response.class);
    }
}
