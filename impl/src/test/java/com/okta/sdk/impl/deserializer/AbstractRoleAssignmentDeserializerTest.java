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
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.okta.sdk.resource.model.AssignRoleToClient200Response;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.LinksCustomRoleResponse;
import com.okta.sdk.resource.model.ListGroupAssignedRoles200ResponseInner;
import com.okta.sdk.resource.model.RoleAssignmentType;
import com.okta.sdk.resource.model.RoleType;
import com.okta.sdk.resource.model.StandardRoleEmbedded;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class AbstractRoleAssignmentDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.addMixIn(ListGroupAssignedRoles200ResponseInner.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(ListGroupAssignedRoles200ResponseInner.class,
            new RoleAssignmentDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withAllFieldsPopulated_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"role001\"," +
            "\"label\": \"Admin Role\"," +
            "\"assignmentType\": \"USER\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"SUPER_ADMIN\"," +
            "\"created\": \"2024-01-15T10:30:00Z\"," +
            "\"lastUpdated\": \"2024-06-20T14:45:00Z\"," +
            "\"resource-set\": \"iam_rs_abc\"," +
            "\"role\": \"cr0123\"," +
            "\"_embedded\": {}," +
            "\"_links\": {}" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "role001");
        assertEquals(result.getLabel(), "Admin Role");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.USER);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.SUPER_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getResourceSet(), "iam_rs_abc");
        assertEquals(result.getRole(), "cr0123");
    }

    @Test
    public void testDeserialize_withNullCreatedAndLastUpdated_skips() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"role002\"," +
            "\"created\": null," +
            "\"lastUpdated\": null" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "role002");
        assertNull(result.getCreated());
        assertNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withNullResourceSetAndRole_skips() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"role003\"," +
            "\"resource-set\": null," +
            "\"role\": null" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "role003");
    }

    @Test
    public void testDeserialize_withNullEmbeddedAndLinks_skips() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"role004\"," +
            "\"_embedded\": null," +
            "\"_links\": null" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "role004");
    }

    @Test
    public void testDeserialize_withNullId_skips() throws JsonProcessingException {
        String json = "{\"id\": null, \"label\": null}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getLabel());
    }

    @Test
    public void testHasNonNullValue_withMissingField_returnsFalse() throws JsonProcessingException {
        String json = "{}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getLabel());
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
        assertNull(result.getType());
        assertNull(result.getCreated());
        assertNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withDateMilliseconds_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"roleDate\"," +
            "\"created\": \"2024-12-10T15:30:00.123Z\"," +
            "\"lastUpdated\": \"2024-12-11T09:45:30.456Z\"" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withInactiveStatus_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"roleInactive\", \"status\": \"INACTIVE\"}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getStatus(), LifecycleStatus.INACTIVE);
    }

    @Test
    public void testDeserialize_withGroupAssignmentType_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"roleGroup\", \"assignmentType\": \"GROUP\"}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getAssignmentType(), RoleAssignmentType.GROUP);
    }

    @Test
    public void testSetFieldValueSafe_withDisallowedField_throwsJsonMappingException() {
        AbstractRoleAssignmentDeserializer<AssignRoleToClient200Response> deserializer =
            new AssignRoleToClientResponseDeserializer();

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.addMixIn(AssignRoleToClient200Response.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(AssignRoleToClient200Response.class, deserializer);
        mapper.registerModule(module);

        String json = "{\"id\": \"test\"}";
        try {
            AssignRoleToClient200Response response = mapper.readValue(json, AssignRoleToClient200Response.class);
            assertNotNull(response);

            deserializer.setFieldValueSafe(response, "disallowedField", "val",
                mapper.getDeserializationContext());
            fail("Expected JsonMappingException");
        } catch (JsonMappingException e) {
            assertTrue(e.getMessage().contains("Field not allowed"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e.getClass().getName());
        }
    }

    @Test
    public void testSetFieldValueSafe_withNonExistentAllowedField_throwsJsonMappingException() {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        try {
            deserializer.setFieldValueSafe(new Object(), "id", "val",
                mapper.getDeserializationContext());
            fail("Expected JsonMappingException");
        } catch (JsonMappingException e) {
            assertTrue(e.getMessage().contains("Cannot access field"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e.getClass().getName());
        }
    }

    @Test
    public void testSetFieldValueSafe_withValidAllowedField_setsValue() {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        ListGroupAssignedRoles200ResponseInner response = new ListGroupAssignedRoles200ResponseInner();
        try {
            deserializer.setFieldValueSafe(response, "id", "testId",
                mapper.getDeserializationContext());
            assertEquals(response.getId(), "testId");
        } catch (Exception e) {
            fail("Should not throw: " + e.getMessage());
        }
    }

    @Test
    public void testSetFieldValueSafe_withAllAllowedFields_succeeds() {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        ListGroupAssignedRoles200ResponseInner response = new ListGroupAssignedRoles200ResponseInner();
        try {
            deserializer.setFieldValueSafe(response, "id", "testId",
                mapper.getDeserializationContext());
            deserializer.setFieldValueSafe(response, "label", "testLabel",
                mapper.getDeserializationContext());
            deserializer.setFieldValueSafe(response, "resourceSet", "testRS",
                mapper.getDeserializationContext());
            deserializer.setFieldValueSafe(response, "role", "testRole",
                mapper.getDeserializationContext());
            java.time.OffsetDateTime now = java.time.OffsetDateTime.now();
            deserializer.setFieldValueSafe(response, "created", now,
                mapper.getDeserializationContext());
            deserializer.setFieldValueSafe(response, "lastUpdated", now,
                mapper.getDeserializationContext());

            assertEquals(response.getId(), "testId");
            assertEquals(response.getLabel(), "testLabel");
            assertEquals(response.getResourceSet(), "testRS");
            assertEquals(response.getRole(), "testRole");
            assertNotNull(response.getCreated());
            assertNotNull(response.getLastUpdated());
        } catch (Exception e) {
            fail("Should not throw: " + e.getMessage());
        }
    }

    private static class TestableRoleAssignmentDeserializer
            extends AbstractRoleAssignmentDeserializer<ListGroupAssignedRoles200ResponseInner> {

        private static final long serialVersionUID = 1L;

        TestableRoleAssignmentDeserializer() {
            super(ListGroupAssignedRoles200ResponseInner.class);
        }

        @Override
        protected ListGroupAssignedRoles200ResponseInner createInstance() {
            return new ListGroupAssignedRoles200ResponseInner();
        }

        @Override
        protected void setAssignmentType(ListGroupAssignedRoles200ResponseInner response, RoleAssignmentType assignmentType) {
            response.setAssignmentType(assignmentType);
        }

        @Override
        protected void setStatus(ListGroupAssignedRoles200ResponseInner response, LifecycleStatus status) {
            response.setStatus(status);
        }

        @Override
        protected void setType(ListGroupAssignedRoles200ResponseInner response, RoleType type) {
            response.setType(type);
        }

        @Override
        protected void setEmbedded(ListGroupAssignedRoles200ResponseInner response, StandardRoleEmbedded embedded) {
            response.setEmbedded(embedded);
        }

        @Override
        protected void setLinks(ListGroupAssignedRoles200ResponseInner response, LinksCustomRoleResponse links) {
            response.setLinks(links);
        }

        @Override
        public void setFieldValueSafe(Object target, String fieldName, Object value,
                com.fasterxml.jackson.databind.DeserializationContext ctxt) throws JsonMappingException {
            super.setFieldValueSafe(target, fieldName, value, ctxt);
        }
    }
}
