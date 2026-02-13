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
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.okta.sdk.resource.model.LifecycleStatus;
import com.okta.sdk.resource.model.LinksCustomRoleResponse;
import com.okta.sdk.resource.model.ListGroupAssignedRoles200ResponseInner;
import com.okta.sdk.resource.model.RoleAssignmentType;
import com.okta.sdk.resource.model.RoleType;
import com.okta.sdk.resource.model.StandardRoleEmbedded;

import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class AbstractRoleAssignmentDeserializerTest {

    private ObjectMapper objectMapper;
    private TestableDeserializer deserializer;

    static class FieldlessTarget {
    }

    static class ThrowingDeserializer extends AbstractRoleAssignmentDeserializer<ListGroupAssignedRoles200ResponseInner> {

        private static final long serialVersionUID = 1L;

        public ThrowingDeserializer() {
            super(ListGroupAssignedRoles200ResponseInner.class);
        }

        @Override
        protected ListGroupAssignedRoles200ResponseInner createInstance() {
            return new ListGroupAssignedRoles200ResponseInner();
        }

        @Override
        protected void setAssignmentType(ListGroupAssignedRoles200ResponseInner response, RoleAssignmentType assignmentType) {
            throw new IllegalArgumentException("test assignmentType error");
        }

        @Override
        protected void setStatus(ListGroupAssignedRoles200ResponseInner response, LifecycleStatus status) {
            throw new IllegalArgumentException("test status error");
        }

        @Override
        protected void setType(ListGroupAssignedRoles200ResponseInner response, RoleType type) {
            throw new IllegalArgumentException("test type error");
        }

        @Override
        protected void setEmbedded(ListGroupAssignedRoles200ResponseInner response, StandardRoleEmbedded embedded) {
            response.setEmbedded(embedded);
        }

        @Override
        protected void setLinks(ListGroupAssignedRoles200ResponseInner response, LinksCustomRoleResponse links) {
            response.setLinks(links);
        }
    }

    static class TestableDeserializer extends AbstractRoleAssignmentDeserializer<ListGroupAssignedRoles200ResponseInner> {

        private static final long serialVersionUID = 1L;

        public TestableDeserializer() {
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

        public void exposedSetFieldValueSafe(Object target, String fieldName, Object value, DeserializationContext ctxt) throws JsonMappingException {
            setFieldValueSafe(target, fieldName, value, ctxt);
        }

        public boolean exposedHasNonNullValue(JsonNode node, String fieldName) {
            return hasNonNullValue(node, fieldName);
        }
    }

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.addMixIn(ListGroupAssignedRoles200ResponseInner.class, IgnoreTypeInfoMixIn.class);

        deserializer = new TestableDeserializer();

        SimpleModule module = new SimpleModule();
        module.addDeserializer(ListGroupAssignedRoles200ResponseInner.class, deserializer);
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withEmbeddedObject_setsEmbedded() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"type\":\"SUPER_ADMIN\",\"_embedded\":{}}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role1");
        assertNotNull(result.getEmbedded());
    }

    @Test
    public void testDeserialize_withLinksObject_setsLinks() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"type\":\"SUPER_ADMIN\",\"_links\":{}}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role1");
        assertNotNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withBothEmbeddedAndLinks_setsBoth() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"type\":\"SUPER_ADMIN\",\"_embedded\":{},\"_links\":{}}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertNotNull(result.getEmbedded());
        assertNotNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withNullEmbedded_doesNotSetEmbedded() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"_embedded\":null}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertNull(result.getEmbedded());
    }

    @Test
    public void testDeserialize_withNullLinks_doesNotSetLinks() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"_links\":null}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withAllFieldsPresent_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\":\"roleAll\"," +
            "\"label\":\"Full Role\"," +
            "\"assignmentType\":\"GROUP\"," +
            "\"status\":\"ACTIVE\"," +
            "\"type\":\"ORG_ADMIN\"," +
            "\"created\":\"2024-01-01T00:00:00Z\"," +
            "\"lastUpdated\":\"2024-06-01T12:00:00Z\"," +
            "\"resource-set\":\"res123\"," +
            "\"role\":\"cr999\"," +
            "\"_embedded\":{}," +
            "\"_links\":{}" +
            "}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "roleAll");
        assertEquals(result.getLabel(), "Full Role");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.GROUP);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.ORG_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getResourceSet(), "res123");
        assertEquals(result.getRole(), "cr999");
        assertNotNull(result.getEmbedded());
        assertNotNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withNullResourceSetAndRole_handlesGracefully() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"resource-set\":null,\"role\":null}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role1");
        assertNull(result.getResourceSet());
        assertNull(result.getRole());
    }

    @Test
    public void testDeserialize_withOnlyResourceSetAndRole_succeeds() throws JsonProcessingException {
        String json = "{\"resource-set\":\"res_abc\",\"role\":\"cr_def\"}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getResourceSet(), "res_abc");
        assertEquals(result.getRole(), "cr_def");
    }

    @Test
    public void testDeserialize_withNullCreatedAndLastUpdated_handlesGracefully() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"created\":null,\"lastUpdated\":null}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role1");
        assertNull(result.getCreated());
        assertNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withNullIdAndLabel_handlesGracefully() throws JsonProcessingException {
        String json = "{\"id\":null,\"label\":null}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getLabel());
    }

    @Test
    public void testDeserialize_withNullAssignmentTypeStatusAndType_handlesGracefully() throws JsonProcessingException {
        String json = "{\"id\":\"role1\",\"assignmentType\":null,\"status\":null,\"type\":null}";
        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role1");
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
        assertNull(result.getType());
    }

    @Test(expectedExceptions = JsonMappingException.class)
    public void testSetFieldValueSafe_withDisallowedField_throws() throws JsonMappingException {
        DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
        ListGroupAssignedRoles200ResponseInner target = new ListGroupAssignedRoles200ResponseInner();
        deserializer.exposedSetFieldValueSafe(target, "notAllowed", "value", ctxt);
    }

    @Test(expectedExceptions = JsonMappingException.class)
    public void testSetFieldValueSafe_withNonExistentFieldOnTarget_throws() throws JsonMappingException {
        DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
        FieldlessTarget target = new FieldlessTarget();
        deserializer.exposedSetFieldValueSafe(target, "id", "value", ctxt);
    }

    @Test
    public void testSetFieldValueSafe_withAllowedExistingField_succeeds() throws JsonMappingException {
        DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
        ListGroupAssignedRoles200ResponseInner target = new ListGroupAssignedRoles200ResponseInner();
        deserializer.exposedSetFieldValueSafe(target, "id", "testId", ctxt);
        assertEquals(target.getId(), "testId");
    }

    @Test
    public void testSetFieldValueSafe_withLabelField_succeeds() throws JsonMappingException {
        DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
        ListGroupAssignedRoles200ResponseInner target = new ListGroupAssignedRoles200ResponseInner();
        deserializer.exposedSetFieldValueSafe(target, "label", "Test Label", ctxt);
        assertEquals(target.getLabel(), "Test Label");
    }

    @Test
    public void testSetFieldValueSafe_withResourceSetField_succeeds() throws JsonMappingException {
        DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
        ListGroupAssignedRoles200ResponseInner target = new ListGroupAssignedRoles200ResponseInner();
        deserializer.exposedSetFieldValueSafe(target, "resourceSet", "res_test", ctxt);
        assertEquals(target.getResourceSet(), "res_test");
    }

    @Test
    public void testSetFieldValueSafe_withRoleField_succeeds() throws JsonMappingException {
        DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
        ListGroupAssignedRoles200ResponseInner target = new ListGroupAssignedRoles200ResponseInner();
        deserializer.exposedSetFieldValueSafe(target, "role", "cr_test", ctxt);
        assertEquals(target.getRole(), "cr_test");
    }

    @Test
    public void testHasNonNullValue_withExistingNonNullField_returnsTrue() throws JsonProcessingException {
        JsonNode node = objectMapper.readTree("{\"id\":\"test\"}");
        assertTrue(deserializer.exposedHasNonNullValue(node, "id"));
    }

    @Test
    public void testHasNonNullValue_withMissingField_returnsFalse() throws JsonProcessingException {
        JsonNode node = objectMapper.readTree("{\"id\":\"test\"}");
        assertFalse(deserializer.exposedHasNonNullValue(node, "nonExistent"));
    }

    @Test
    public void testHasNonNullValue_withNullField_returnsFalse() throws JsonProcessingException {
        JsonNode node = objectMapper.readTree("{\"id\":null}");
        assertFalse(deserializer.exposedHasNonNullValue(node, "id"));
    }

    @Test
    public void testHasNonNullValue_withEmptyStringField_returnsTrue() throws JsonProcessingException {
        JsonNode node = objectMapper.readTree("{\"id\":\"\"}");
        assertTrue(deserializer.exposedHasNonNullValue(node, "id"));
    }

    @Test
    public void testHasNonNullValue_withNumericField_returnsTrue() throws JsonProcessingException {
        JsonNode node = objectMapper.readTree("{\"count\":42}");
        assertTrue(deserializer.exposedHasNonNullValue(node, "count"));
    }

    @Test
    public void testHasNonNullValue_withEmptyObject_returnsFalse() throws JsonProcessingException {
        JsonNode node = objectMapper.readTree("{}");
        assertFalse(deserializer.exposedHasNonNullValue(node, "id"));
    }

    @Test
    public void testDeserialize_withEmptyJson_returnsEmptyInstance() throws JsonProcessingException {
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
        assertNull(result.getResourceSet());
        assertNull(result.getRole());
        assertNull(result.getEmbedded());
        assertNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withAllNullValues_returnsEmptyInstance() throws JsonProcessingException {
        String json = "{" +
            "\"id\":null," +
            "\"label\":null," +
            "\"assignmentType\":null," +
            "\"status\":null," +
            "\"type\":null," +
            "\"created\":null," +
            "\"lastUpdated\":null," +
            "\"resource-set\":null," +
            "\"role\":null," +
            "\"_embedded\":null," +
            "\"_links\":null" +
            "}";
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
        assertNull(result.getResourceSet());
        assertNull(result.getRole());
        assertNull(result.getEmbedded());
        assertNull(result.getLinks());
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ not valid }", ListGroupAssignedRoles200ResponseInner.class);
    }

    @Test
    public void testDeserialize_withThrowingSetAssignmentType_handlesGracefully() throws JsonProcessingException {
        ObjectMapper throwingMapper = new ObjectMapper();
        throwingMapper.registerModule(new JavaTimeModule());
        throwingMapper.addMixIn(ListGroupAssignedRoles200ResponseInner.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(ListGroupAssignedRoles200ResponseInner.class, new ThrowingDeserializer());
        throwingMapper.registerModule(module);

        String json = "{\"id\":\"role1\",\"assignmentType\":\"USER\",\"status\":\"ACTIVE\",\"type\":\"SUPER_ADMIN\"}";
        ListGroupAssignedRoles200ResponseInner result = throwingMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role1");
        assertNull(result.getAssignmentType());
        assertNull(result.getStatus());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withThrowingSetType_handlesIndividualFields() throws JsonProcessingException {
        ObjectMapper throwingMapper = new ObjectMapper();
        throwingMapper.registerModule(new JavaTimeModule());
        throwingMapper.addMixIn(ListGroupAssignedRoles200ResponseInner.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(ListGroupAssignedRoles200ResponseInner.class, new ThrowingDeserializer());
        throwingMapper.registerModule(module);

        String json = "{\"id\":\"role2\",\"type\":\"APP_ADMIN\"}";
        ListGroupAssignedRoles200ResponseInner result = throwingMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role2");
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withThrowingSetStatus_handlesIndividualFields() throws JsonProcessingException {
        ObjectMapper throwingMapper = new ObjectMapper();
        throwingMapper.registerModule(new JavaTimeModule());
        throwingMapper.addMixIn(ListGroupAssignedRoles200ResponseInner.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(ListGroupAssignedRoles200ResponseInner.class, new ThrowingDeserializer());
        throwingMapper.registerModule(module);

        String json = "{\"id\":\"role3\",\"status\":\"INACTIVE\"}";
        ListGroupAssignedRoles200ResponseInner result = throwingMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "role3");
        assertNull(result.getStatus());
    }
}
