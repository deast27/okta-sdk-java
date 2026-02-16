package com.okta.sdk.impl.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.okta.sdk.resource.model.GroupProfile;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GroupProfileSerializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addSerializer(GroupProfile.class, new GroupProfileSerializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testSerializeAllFields() throws JsonProcessingException {
        GroupProfile profile = new GroupProfile();
        profile.setName("Test Group");
        profile.setDescription("A test group");

        String json = objectMapper.writeValueAsString(profile);

        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"Test Group\""));
        assertTrue(json.contains("\"description\":\"A test group\""));
    }

    @Test
    public void testSerializeEmpty() throws JsonProcessingException {
        GroupProfile profile = new GroupProfile();
        String json = objectMapper.writeValueAsString(profile);
        assertNotNull(json);
        assertEquals(json, "{}");
    }

    @Test
    public void testSerializeNameOnly() throws JsonProcessingException {
        GroupProfile profile = new GroupProfile();
        profile.setName("NameOnly");
        String json = objectMapper.writeValueAsString(profile);
        assertTrue(json.contains("\"name\":\"NameOnly\""));
        assertFalse(json.contains("description"));
    }

    @Test
    public void testConstructors() {
        GroupProfileSerializer s1 = new GroupProfileSerializer();
        GroupProfileSerializer s2 = new GroupProfileSerializer(GroupProfile.class);
        assertNotNull(s1);
        assertNotNull(s2);
    }
}
