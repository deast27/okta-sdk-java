package com.okta.sdk.impl.deserializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.okta.sdk.resource.model.GroupProfile;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GroupProfileDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(GroupProfile.class, new GroupProfileDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserializeAllFields() throws JsonProcessingException {
        String json = "{" +
            "\"name\": \"Test Group\"," +
            "\"description\": \"A test group\"," +
            "\"windowsDomainQualifiedName\": \"domain\\\\group\"," +
            "\"dn\": \"cn=group,dc=example,dc=com\"," +
            "\"externalId\": \"ext123\"," +
            "\"samAccountName\": \"testgroup\"" +
            "}";

        GroupProfile profile = objectMapper.readValue(json, GroupProfile.class);

        assertEquals(profile.getName(), "Test Group");
        assertEquals(profile.getDescription(), "A test group");
        assertEquals(profile.getWindowsDomainQualifiedName(), "domain\\group");
        assertEquals(profile.getDn(), "cn=group,dc=example,dc=com");
        assertEquals(profile.getExternalId(), "ext123");
        assertEquals(profile.getSamAccountName(), "testgroup");
    }

    @Test
    public void testDeserializeMinimalFields() throws JsonProcessingException {
        String json = "{\"name\": \"Simple Group\"}";
        GroupProfile profile = objectMapper.readValue(json, GroupProfile.class);
        assertEquals(profile.getName(), "Simple Group");
        assertNull(profile.getDescription());
    }

    @Test
    public void testDeserializeEmptyJson() throws JsonProcessingException {
        String json = "{\"name\": null}";
        GroupProfile profile = objectMapper.readValue(json, GroupProfile.class);
        assertNotNull(profile);
        assertNull(profile.getName());
    }

    @Test
    public void testDeserializeWithUnknownFields() throws JsonProcessingException {
        String json = "{\"name\": \"Group\", \"unknownField\": \"value\"}";
        GroupProfile profile = objectMapper.readValue(json, GroupProfile.class);
        assertEquals(profile.getName(), "Group");
    }

    @Test
    public void testConstructors() {
        GroupProfileDeserializer d1 = new GroupProfileDeserializer();
        GroupProfileDeserializer d2 = new GroupProfileDeserializer(GroupProfile.class);
        assertNotNull(d1);
        assertNotNull(d2);
    }
}
