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

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.LinksCustomRoleResponse;
import com.okta.sdk.resource.model.ListGroupAssignedRoles200ResponseInner;
import com.okta.sdk.resource.model.RoleAssignmentType;
import com.okta.sdk.resource.model.RoleType;
import com.okta.sdk.resource.model.StandardRoleEmbedded;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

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
    public void testDeserialize_withAllFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"fullRole\"," +
            "\"label\": \"Super Admin\"," +
            "\"assignmentType\": \"USER\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"SUPER_ADMIN\"," +
            "\"created\": \"2024-01-15T10:30:00Z\"," +
            "\"lastUpdated\": \"2024-06-20T14:45:00Z\"," +
            "\"resource-set\": \"rs_abc\"," +
            "\"role\": \"cr0role\"," +
            "\"_embedded\": {}," +
            "\"_links\": {}" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "fullRole");
        assertEquals(result.getLabel(), "Super Admin");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.USER);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.SUPER_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getResourceSet(), "rs_abc");
        assertEquals(result.getRole(), "cr0role");
    }

    @Test
    public void testDeserialize_withNullIdAndLabel_succeeds() throws JsonProcessingException {
        String json = "{\"id\": null, \"label\": null, \"type\": \"ORG_ADMIN\"}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getLabel());
        assertEquals(result.getType(), RoleType.ORG_ADMIN);
    }

    @Test
    public void testDeserialize_withNullResourceSetAndRole_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"test\", \"resource-set\": null, \"role\": null}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "test");
        assertNull(result.getResourceSet());
        assertNull(result.getRole());
    }

    @Test
    public void testDeserialize_withNullEmbeddedAndLinks_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"test\", \"_embedded\": null, \"_links\": null}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "test");
    }

    @Test
    public void testSetFieldValueSafe_withDisallowedField_throwsException() throws IOException {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();
        ObjectMapper mapper = new ObjectMapper();
        JsonParser jp = mapper.getFactory().createParser("{\"id\": \"test\"}");
        DeserializationContext ctxt = mapper.getDeserializationContext();

        try {
            deserializer.callSetFieldValueSafe(new ListGroupAssignedRoles200ResponseInner(),
                "disallowedField", "value", ctxt);
            fail("Expected JsonMappingException");
        } catch (JsonMappingException e) {
            assertTrue(e.getMessage().contains("Field not allowed"));
        }
    }

    @Test
    public void testSetFieldValueSafe_withNonExistentField_throwsException() throws IOException {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();
        ObjectMapper mapper = new ObjectMapper();
        JsonParser jp = mapper.getFactory().createParser("{}");
        DeserializationContext ctxt = mapper.getDeserializationContext();

        try {
            deserializer.callSetFieldValueSafe(new Object() {},
                "id", "value", ctxt);
            fail("Expected JsonMappingException");
        } catch (JsonMappingException e) {
            assertTrue(e.getMessage().contains("Cannot access field"));
        }
    }

    @Test
    public void testHasNonNullValue_withMissingField() throws IOException {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();
        ObjectMapper mapper = new ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode node = mapper.readTree("{}");

        assertFalse(deserializer.callHasNonNullValue(node, "missing"));
    }

    @Test
    public void testHasNonNullValue_withNullField() throws IOException {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();
        ObjectMapper mapper = new ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode node = mapper.readTree("{\"field\": null}");

        assertFalse(deserializer.callHasNonNullValue(node, "field"));
    }

    @Test
    public void testHasNonNullValue_withPresentField() throws IOException {
        TestableRoleAssignmentDeserializer deserializer = new TestableRoleAssignmentDeserializer();
        ObjectMapper mapper = new ObjectMapper();
        com.fasterxml.jackson.databind.JsonNode node = mapper.readTree("{\"field\": \"value\"}");

        assertTrue(deserializer.callHasNonNullValue(node, "field"));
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
        protected void setAssignmentType(ListGroupAssignedRoles200ResponseInner response,
                RoleAssignmentType assignmentType) {
            response.setAssignmentType(assignmentType);
        }

        @Override
        protected void setStatus(ListGroupAssignedRoles200ResponseInner response,
                LifecycleStatus status) {
            response.setStatus(status);
        }

        @Override
        protected void setType(ListGroupAssignedRoles200ResponseInner response, RoleType type) {
            response.setType(type);
        }

        @Override
        protected void setEmbedded(ListGroupAssignedRoles200ResponseInner response,
                StandardRoleEmbedded embedded) {
            response.setEmbedded(embedded);
        }

        @Override
        protected void setLinks(ListGroupAssignedRoles200ResponseInner response,
                LinksCustomRoleResponse links) {
            response.setLinks(links);
        }

        void callSetFieldValueSafe(Object target, String fieldName, Object value,
                DeserializationContext ctxt) throws JsonMappingException {
            setFieldValueSafe(target, fieldName, value, ctxt);
        }

        boolean callHasNonNullValue(com.fasterxml.jackson.databind.JsonNode node, String fieldName) {
            return hasNonNullValue(node, fieldName);
        }
    }
}
