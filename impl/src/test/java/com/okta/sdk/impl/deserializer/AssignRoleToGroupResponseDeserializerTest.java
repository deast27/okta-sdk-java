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
import com.okta.sdk.resource.model.AssignRoleToGroup200Response;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.RoleAssignmentType;
import com.okta.sdk.resource.model.RoleType;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class AssignRoleToGroupResponseDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.addMixIn(AssignRoleToGroup200Response.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(AssignRoleToGroup200Response.class,
            new AssignRoleToGroupResponseDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withAllFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"group123\"," +
            "\"label\": \"Application Administrator\"," +
            "\"assignmentType\": \"GROUP\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"APP_ADMIN\"," +
            "\"created\": \"2024-01-15T10:30:00Z\"," +
            "\"lastUpdated\": \"2024-06-20T14:45:00Z\"," +
            "\"resource-set\": \"res_set_xyz\"," +
            "\"role\": \"cr9876\"" +
            "}";

        AssignRoleToGroup200Response result = objectMapper.readValue(json, AssignRoleToGroup200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "group123");
        assertEquals(result.getLabel(), "Application Administrator");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.GROUP);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.APP_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getResourceSet(), "res_set_xyz");
        assertEquals(result.getRole(), "cr9876");
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"group456\", \"type\": \"USER_ADMIN\"}";

        AssignRoleToGroup200Response result = objectMapper.readValue(json, AssignRoleToGroup200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "group456");
        assertEquals(result.getType(), RoleType.USER_ADMIN);
        assertNull(result.getLabel());
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"groupNull\"," +
            "\"label\": null," +
            "\"assignmentType\": null," +
            "\"status\": null," +
            "\"type\": null," +
            "\"created\": null," +
            "\"lastUpdated\": null" +
            "}";

        AssignRoleToGroup200Response result = objectMapper.readValue(json, AssignRoleToGroup200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "groupNull");
        assertNull(result.getLabel());
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        AssignRoleToGroup200Response result = objectMapper.readValue(json, AssignRoleToGroup200Response.class);

        assertNotNull(result);
        assertNull(result.getId());
    }

    @Test
    public void testDeserialize_withInvalidEnumValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"groupBadEnum\"," +
            "\"type\": \"INVALID_TYPE\"," +
            "\"status\": \"INVALID_STATUS\"," +
            "\"assignmentType\": \"INVALID_ASSIGNMENT\"" +
            "}";

        AssignRoleToGroup200Response result = objectMapper.readValue(json, AssignRoleToGroup200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "groupBadEnum");
        assertEquals(result.getType(), RoleType.UNKNOWN_DEFAULT_OPEN_API);
        assertEquals(result.getStatus(), LifecycleStatus.UNKNOWN_DEFAULT_OPEN_API);
        assertEquals(result.getAssignmentType(), RoleAssignmentType.UNKNOWN_DEFAULT_OPEN_API);
    }

    @Test
    public void testDeserialize_withEmbeddedAndLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"groupEmbed\"," +
            "\"type\": \"ORG_ADMIN\"," +
            "\"_embedded\": {}," +
            "\"_links\": {}" +
            "}";

        AssignRoleToGroup200Response result = objectMapper.readValue(json, AssignRoleToGroup200Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "groupEmbed");
        assertEquals(result.getType(), RoleType.ORG_ADMIN);
    }

    @Test
    public void testDeserialize_withCustomRoleFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"groupCustom\"," +
            "\"type\": \"CUSTOM\"," +
            "\"resource-set\": \"res_set_grp\"," +
            "\"role\": \"cr_grp\"" +
            "}";

        AssignRoleToGroup200Response result = objectMapper.readValue(json, AssignRoleToGroup200Response.class);

        assertNotNull(result);
        assertEquals(result.getResourceSet(), "res_set_grp");
        assertEquals(result.getRole(), "cr_grp");
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", AssignRoleToGroup200Response.class);
    }
}
