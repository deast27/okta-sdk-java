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
    public void testDeserializeAllFields() throws JsonProcessingException {
        String json = "{\"name\": \"Group Name\", \"description\": \"Group Description\"}";

        OktaUserGroupProfile profile = objectMapper.readValue(json, OktaUserGroupProfile.class);

        assertEquals(profile.getName(), "Group Name");
        assertEquals(profile.getDescription(), "Group Description");
    }

    @Test
    public void testDeserializeWithAdditionalProperties() throws JsonProcessingException {
        String json = "{\"name\": \"Group\", \"customProp\": \"customVal\", \"numProp\": 99}";

        OktaUserGroupProfile profile = objectMapper.readValue(json, OktaUserGroupProfile.class);

        assertEquals(profile.getName(), "Group");
        assertEquals(profile.getAdditionalProperties().get("customProp"), "customVal");
        assertEquals(profile.getAdditionalProperties().get("numProp"), 99);
    }

    @Test
    public void testDeserializeEmptyJson() throws JsonProcessingException {
        String json = "{}";
        OktaUserGroupProfile profile = objectMapper.readValue(json, OktaUserGroupProfile.class);
        assertNotNull(profile);
    }

    @Test
    public void testConstructors() {
        OktaUserGroupProfileDeserializer d1 = new OktaUserGroupProfileDeserializer();
        OktaUserGroupProfileDeserializer d2 = new OktaUserGroupProfileDeserializer(OktaUserGroupProfile.class);
        assertNotNull(d1);
        assertNotNull(d2);
    }
}
