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
            "\"id\": \"user123\"," +
            "\"label\": \"Help Desk Administrator\"," +
            "\"assignmentType\": \"USER\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"HELP_DESK_ADMIN\"," +
            "\"created\": \"2024-01-15T10:30:00Z\"," +
            "\"lastUpdated\": \"2024-06-20T14:45:00Z\"," +
            "\"resource-set\": \"res_set_user\"," +
            "\"role\": \"cr_user_role\"" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json, AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "user123");
        assertEquals(result.getLabel(), "Help Desk Administrator");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.USER);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.HELP_DESK_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getResourceSet(), "res_set_user");
        assertEquals(result.getRole(), "cr_user_role");
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"user456\", \"type\": \"READ_ONLY_ADMIN\"}";

        AssignRoleToUser201Response result = objectMapper.readValue(json, AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "user456");
        assertEquals(result.getType(), RoleType.READ_ONLY_ADMIN);
        assertNull(result.getLabel());
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userNull\"," +
            "\"label\": null," +
            "\"assignmentType\": null," +
            "\"status\": null," +
            "\"type\": null," +
            "\"created\": null," +
            "\"lastUpdated\": null" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json, AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userNull");
        assertNull(result.getLabel());
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        AssignRoleToUser201Response result = objectMapper.readValue(json, AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertNull(result.getId());
    }

    @Test
    public void testDeserialize_withInvalidEnumValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userBadEnum\"," +
            "\"type\": \"INVALID_TYPE\"," +
            "\"status\": \"INVALID_STATUS\"," +
            "\"assignmentType\": \"INVALID_ASSIGNMENT\"" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json, AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userBadEnum");
        assertEquals(result.getType(), RoleType.UNKNOWN_DEFAULT_OPEN_API);
        assertEquals(result.getStatus(), LifecycleStatus.UNKNOWN_DEFAULT_OPEN_API);
        assertEquals(result.getAssignmentType(), RoleAssignmentType.UNKNOWN_DEFAULT_OPEN_API);
    }

    @Test
    public void testDeserialize_withEmbeddedAndLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userEmbed\"," +
            "\"type\": \"REPORT_ADMIN\"," +
            "\"_embedded\": {}," +
            "\"_links\": {}" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json, AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getId(), "userEmbed");
        assertEquals(result.getType(), RoleType.REPORT_ADMIN);
    }

    @Test
    public void testDeserialize_withCustomRoleFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"userCustom\"," +
            "\"type\": \"CUSTOM\"," +
            "\"resource-set\": \"res_set_usr\"," +
            "\"role\": \"cr_usr\"" +
            "}";

        AssignRoleToUser201Response result = objectMapper.readValue(json, AssignRoleToUser201Response.class);

        assertNotNull(result);
        assertEquals(result.getResourceSet(), "res_set_usr");
        assertEquals(result.getRole(), "cr_usr");
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", AssignRoleToUser201Response.class);
    }
}
