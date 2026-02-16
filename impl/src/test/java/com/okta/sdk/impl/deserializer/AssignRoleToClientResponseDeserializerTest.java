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
            "\"id\": \"client123\"," +
            "\"label\": \"Super Administrator\"," +
            "\"assignmentType\": \"USER\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"SUPER_ADMIN\"," +
            "\"created\": \"2024-01-15T10:30:00Z\"," +
            "\"lastUpdated\": \"2024-06-20T14:45:00Z\"," +
            "\"resource-set\": \"res_set_abc\"," +
            "\"role\": \"cr0123\"" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json, AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "client123");
        assertEquals(result.getLabel(), "Super Administrator");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.USER);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.SUPER_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getResourceSet(), "res_set_abc");
        assertEquals(result.getRole(), "cr0123");
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"client456\", \"type\": \"ORG_ADMIN\"}";

        AssignRoleToClient200Response result = objectMapper.readValue(json, AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "client456");
        assertEquals(result.getType(), RoleType.ORG_ADMIN);
        assertNull(result.getLabel());
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"clientNull\"," +
            "\"label\": null," +
            "\"assignmentType\": null," +
            "\"status\": null," +
            "\"type\": null," +
            "\"created\": null," +
            "\"lastUpdated\": null" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json, AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "clientNull");
        assertNull(result.getLabel());
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        AssignRoleToClient200Response result = objectMapper.readValue(json, AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertNull(result.getId());
    }

    @Test
    public void testDeserialize_withInvalidEnumValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"clientBadEnum\"," +
            "\"type\": \"INVALID_TYPE\"," +
            "\"status\": \"INVALID_STATUS\"," +
            "\"assignmentType\": \"INVALID_ASSIGNMENT\"" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json, AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "clientBadEnum");
        assertEquals(result.getType(), RoleType.UNKNOWN_DEFAULT_OPEN_API);
        assertEquals(result.getStatus(), LifecycleStatus.UNKNOWN_DEFAULT_OPEN_API);
        assertEquals(result.getAssignmentType(), RoleAssignmentType.UNKNOWN_DEFAULT_OPEN_API);
    }

    @Test
    public void testDeserialize_withEmbeddedAndLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"clientEmbed\"," +
            "\"type\": \"SUPER_ADMIN\"," +
            "\"_embedded\": {}," +
            "\"_links\": {}" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json, AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "clientEmbed");
        assertEquals(result.getType(), RoleType.SUPER_ADMIN);
    }

    @Test
    public void testDeserialize_withCustomRoleFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"clientCustom\"," +
            "\"type\": \"CUSTOM\"," +
            "\"resource-set\": \"res_set_custom\"," +
            "\"role\": \"cr_custom\"" +
            "}";

        AssignRoleToClient200Response result = objectMapper.readValue(json, AssignRoleToClient200Response.class);

        assertNotNull(result);
        assertEquals(result.getResourceSet(), "res_set_custom");
        assertEquals(result.getRole(), "cr_custom");
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", AssignRoleToClient200Response.class);
    }
}
