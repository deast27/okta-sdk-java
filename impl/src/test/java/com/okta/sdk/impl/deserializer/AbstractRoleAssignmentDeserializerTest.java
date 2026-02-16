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

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.testng.Assert.*;

public class AbstractRoleAssignmentDeserializerTest {

    private ObjectMapper objectMapper;

    static class SimpleTarget {
        String id;
        String label;
    }

    static class DisallowedFieldDeserializer extends AbstractRoleAssignmentDeserializer<SimpleTarget> {
        DisallowedFieldDeserializer() {
            super(SimpleTarget.class);
        }

        @Override
        protected SimpleTarget createInstance() {
            return new SimpleTarget();
        }

        @Override
        protected void setAssignmentType(SimpleTarget response, RoleAssignmentType assignmentType) {}

        @Override
        protected void setStatus(SimpleTarget response, LifecycleStatus status) {}

        @Override
        protected void setType(SimpleTarget response, RoleType type) {}

        @Override
        protected void setEmbedded(SimpleTarget response, StandardRoleEmbedded embedded) {}

        @Override
        protected void setLinks(SimpleTarget response, LinksCustomRoleResponse links) {}

        @Override
        public SimpleTarget deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
            JsonNode node = jp.getCodec().readTree(jp);
            SimpleTarget target = createInstance();
            if (node.has("triggerDisallowed") && !node.get("triggerDisallowed").isNull()) {
                setFieldValueSafe(target, "notAllowedField", "value", ctxt);
            }
            if (node.has("triggerNotFound") && !node.get("triggerNotFound").isNull()) {
                setFieldValueSafe(target, "id", "value", ctxt);
            }
            return target;
        }
    }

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
    public void testDeserialize_withEmbeddedTargets_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"roleEmbed\"," +
            "\"type\": \"SUPER_ADMIN\"," +
            "\"_embedded\": {\"targets\": {}}" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "roleEmbed");
        assertNotNull(result.getEmbedded());
    }

    @Test
    public void testDeserialize_withLinksAssignee_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"roleLinks\"," +
            "\"type\": \"APP_ADMIN\"," +
            "\"_links\": {\"assignee\": {\"href\": \"https://example.com\"}}" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "roleLinks");
        assertNotNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withNullEmbedded_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"roleNullEmbed\"," +
            "\"_embedded\": null," +
            "\"_links\": null" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "roleNullEmbed");
        assertNull(result.getEmbedded());
        assertNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withAllFieldsIncludingEmbeddedAndLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"roleFull\"," +
            "\"label\": \"Full Role\"," +
            "\"assignmentType\": \"GROUP\"," +
            "\"status\": \"ACTIVE\"," +
            "\"type\": \"ORG_ADMIN\"," +
            "\"created\": \"2024-01-15T10:30:00Z\"," +
            "\"lastUpdated\": \"2024-06-20T14:45:00Z\"," +
            "\"resource-set\": \"res_set_full\"," +
            "\"role\": \"cr_full\"," +
            "\"_embedded\": {}," +
            "\"_links\": {}" +
            "}";

        ListGroupAssignedRoles200ResponseInner result = objectMapper.readValue(json,
            ListGroupAssignedRoles200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "roleFull");
        assertEquals(result.getLabel(), "Full Role");
        assertEquals(result.getAssignmentType(), RoleAssignmentType.GROUP);
        assertEquals(result.getStatus(), LifecycleStatus.ACTIVE);
        assertEquals(result.getType(), RoleType.ORG_ADMIN);
        assertNotNull(result.getCreated());
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getResourceSet(), "res_set_full");
        assertEquals(result.getRole(), "cr_full");
    }

    @Test(expectedExceptions = JsonMappingException.class)
    public void testSetFieldValueSafe_withDisallowedField_throws() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(SimpleTarget.class, new DisallowedFieldDeserializer());
        mapper.registerModule(module);

        mapper.readValue("{\"triggerDisallowed\": true}", SimpleTarget.class);
    }

    @Test(expectedExceptions = JsonMappingException.class)
    public void testSetFieldValueSafe_withFieldNotFound_throws() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        DisallowedFieldDeserializer deser = new DisallowedFieldDeserializer() {
            @Override
            public SimpleTarget deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
                JsonNode node = jp.getCodec().readTree(jp);
                Object target = new Object();
                setFieldValueSafe(target, "id", "value", ctxt);
                return new SimpleTarget();
            }
        };
        module.addDeserializer(SimpleTarget.class, deser);
        mapper.registerModule(module);

        mapper.readValue("{}", SimpleTarget.class);
    }
}
