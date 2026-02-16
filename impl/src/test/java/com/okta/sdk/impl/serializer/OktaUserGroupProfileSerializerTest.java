package com.okta.sdk.impl.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.okta.sdk.resource.model.OktaUserGroupProfile;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class OktaUserGroupProfileSerializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addSerializer(OktaUserGroupProfile.class, new OktaUserGroupProfileSerializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testSerializeAllFields() throws JsonProcessingException {
        OktaUserGroupProfile profile = new OktaUserGroupProfile();
        profile.setName("Test Group");
        profile.setDescription("Test Description");

        String json = objectMapper.writeValueAsString(profile);

        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"Test Group\""));
        assertTrue(json.contains("\"description\":\"Test Description\""));
    }

    @Test
    public void testSerializeEmpty() throws JsonProcessingException {
        OktaUserGroupProfile profile = new OktaUserGroupProfile();
        String json = objectMapper.writeValueAsString(profile);
        assertNotNull(json);
        assertEquals(json, "{}");
    }

    @Test
    public void testSerializeWithAdditionalProperties() throws JsonProcessingException {
        OktaUserGroupProfile profile = new OktaUserGroupProfile();
        profile.setName("Group");
        profile.getAdditionalProperties().put("custom", "val");

        String json = objectMapper.writeValueAsString(profile);

        assertTrue(json.contains("\"custom\":\"val\""));
    }

    @Test
    public void testConstructors() {
        OktaUserGroupProfileSerializer s1 = new OktaUserGroupProfileSerializer();
        OktaUserGroupProfileSerializer s2 = new OktaUserGroupProfileSerializer(OktaUserGroupProfile.class);
        assertNotNull(s1);
        assertNotNull(s2);
    }
}
