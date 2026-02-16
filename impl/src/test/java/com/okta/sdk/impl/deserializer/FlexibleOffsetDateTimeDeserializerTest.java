package com.okta.sdk.impl.deserializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;

import static org.testng.Assert.*;

public class FlexibleOffsetDateTimeDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(OffsetDateTime.class, new FlexibleOffsetDateTimeDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserializeIso8601Format() throws JsonProcessingException {
        String json = "\"2025-12-10T19:57:11Z\"";
        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);
        assertNotNull(result);
        assertEquals(result.getYear(), 2025);
        assertEquals(result.getMonthValue(), 12);
        assertEquals(result.getDayOfMonth(), 10);
    }

    @Test
    public void testDeserializeNonStandardFormat() throws JsonProcessingException {
        String json = "\"Wed Dec 10 19:57:11 UTC 2025\"";
        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);
        assertNotNull(result);
    }

    @Test
    public void testDeserializeSingleDigitDayFormat() throws JsonProcessingException {
        String json = "\"Sun Dec  7 19:57:11 UTC 2025\"";
        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);
        assertNotNull(result);
    }

    @Test
    public void testDeserializeInvalidDateReturnsNull() throws JsonProcessingException {
        String json = "\"not-a-valid-date-format\"";
        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);
        assertNull(result);
    }

    @Test
    public void testDeserializeEmptyStringReturnsNull() throws JsonProcessingException {
        String json = "\"\"";
        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);
        assertNull(result);
    }

    @Test
    public void testConstructors() {
        FlexibleOffsetDateTimeDeserializer d1 = new FlexibleOffsetDateTimeDeserializer();
        FlexibleOffsetDateTimeDeserializer d2 = new FlexibleOffsetDateTimeDeserializer(OffsetDateTime.class);
        assertNotNull(d1);
        assertNotNull(d2);
    }
}
