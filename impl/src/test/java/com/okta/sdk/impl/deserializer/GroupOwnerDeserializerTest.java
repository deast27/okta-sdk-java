package com.okta.sdk.impl.deserializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.okta.sdk.resource.model.GroupOwner;
import com.okta.sdk.resource.model.GroupOwnerOriginType;
import com.okta.sdk.resource.model.GroupOwnerType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GroupOwnerDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        SimpleModule module = new SimpleModule();
        module.addDeserializer(GroupOwner.class, new GroupOwnerDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserializeWithAllFields() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"owner123\"," +
            "\"displayName\": \"John Doe\"," +
            "\"lastUpdated\": \"2025-12-10T19:57:11Z\"," +
            "\"originId\": \"origin123\"," +
            "\"originType\": \"APPLICATION\"," +
            "\"resolved\": true," +
            "\"type\": \"USER\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "owner123");
        assertEquals(result.getOriginId(), "origin123");
        assertEquals(result.getOriginType(), GroupOwnerOriginType.APPLICATION);
        assertTrue(result.getResolved());
        assertEquals(result.getType(), GroupOwnerType.USER);
    }

    @Test
    public void testDeserializeWithNonStandardDateFormat() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"owner456\"," +
            "\"lastUpdated\": \"Wed Dec 10 19:57:11 UTC 2025\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "owner456");
    }

    @Test
    public void testDeserializeWithSingleDigitDayFormat() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"owner789\"," +
            "\"lastUpdated\": \"Wed Dec  7 19:57:11 UTC 2025\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "owner789");
    }

    @Test
    public void testDeserializeWithInvalidDate() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerBadDate\"," +
            "\"lastUpdated\": \"not-a-date\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerBadDate");
    }

    @Test
    public void testDeserializeWithNullValues() throws JsonProcessingException {
        String json = "{" +
            "\"id\": null," +
            "\"displayName\": null," +
            "\"lastUpdated\": null," +
            "\"originId\": null," +
            "\"originType\": null," +
            "\"resolved\": null," +
            "\"type\": null" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertNull(result.getId());
    }

    @Test
    public void testDeserializeEmptyJson() throws JsonProcessingException {
        String json = "{}";
        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);
        assertNotNull(result);
        assertNull(result.getId());
    }

    @Test
    public void testDeserializeWithMissingFields() throws JsonProcessingException {
        String json = "{\"id\": \"ownerOnly\"}";
        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);
        assertNotNull(result);
        assertEquals(result.getId(), "ownerOnly");
    }

    @Test
    public void testDeserializeWithGroupOriginType() throws JsonProcessingException {
        String json = "{\"id\": \"o1\", \"originType\": \"APPLICATION\", \"type\": \"GROUP\"}";
        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);
        assertEquals(result.getOriginType(), GroupOwnerOriginType.APPLICATION);
        assertEquals(result.getType(), GroupOwnerType.GROUP);
    }

    @Test
    public void testDeserializeWithIso8601MillisDate() throws JsonProcessingException {
        String json = "{\"id\": \"o2\", \"lastUpdated\": \"2025-12-10T19:57:11.123Z\"}";
        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);
        assertNotNull(result);
    }

    @Test
    public void testDefaultConstructor() {
        GroupOwnerDeserializer deserializer = new GroupOwnerDeserializer();
        assertNotNull(deserializer);
    }

    @Test
    public void testParameterizedConstructor() {
        GroupOwnerDeserializer deserializer = new GroupOwnerDeserializer(GroupOwner.class);
        assertNotNull(deserializer);
    }
}
