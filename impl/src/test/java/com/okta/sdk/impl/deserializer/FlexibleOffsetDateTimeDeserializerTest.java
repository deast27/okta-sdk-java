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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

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
    public void testDeserialize_withIso8601Format_succeeds() throws JsonProcessingException {
        String json = "\"2024-12-10T19:57:11Z\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNotNull(result);
        assertEquals(result.getYear(), 2024);
        assertEquals(result.getMonthValue(), 12);
        assertEquals(result.getDayOfMonth(), 10);
        assertEquals(result.getHour(), 19);
        assertEquals(result.getMinute(), 57);
        assertEquals(result.getSecond(), 11);
    }

    @Test
    public void testDeserialize_withIso8601WithOffset_succeeds() throws JsonProcessingException {
        String json = "\"2024-06-15T10:30:00+05:30\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNotNull(result);
        assertEquals(result.getYear(), 2024);
        assertEquals(result.getMonthValue(), 6);
        assertEquals(result.getDayOfMonth(), 15);
        assertEquals(result.getOffset(), ZoneOffset.ofHoursMinutes(5, 30));
    }

    @Test
    public void testDeserialize_withNonStandardFormat_succeeds() throws JsonProcessingException {
        String json = "\"Wed Dec 10 19:57:11 UTC 2025\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNotNull(result);
        assertEquals(result.getYear(), 2025);
        assertEquals(result.getMonthValue(), 12);
        assertEquals(result.getDayOfMonth(), 10);
        assertEquals(result.getHour(), 19);
        assertEquals(result.getMinute(), 57);
        assertEquals(result.getSecond(), 11);
    }

    @Test
    public void testDeserialize_withSingleDigitDayFormat_succeeds() throws JsonProcessingException {
        String json = "\"Sat Dec  7 19:57:11 UTC 2024\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNotNull(result);
        assertEquals(result.getYear(), 2024);
        assertEquals(result.getMonthValue(), 12);
        assertEquals(result.getDayOfMonth(), 7);
    }

    @Test
    public void testDeserialize_withInvalidDateString_returnsNull() throws JsonProcessingException {
        String json = "\"not-a-date\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNull(result);
    }

    @Test
    public void testDeserialize_withEmptyString_returnsNull() throws JsonProcessingException {
        String json = "\"\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNull(result);
    }

    @Test
    public void testDeserialize_withIso8601WithMilliseconds_succeeds() throws JsonProcessingException {
        String json = "\"2024-12-10T15:30:00.123Z\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNotNull(result);
        assertEquals(result.getYear(), 2024);
        assertEquals(result.getMonthValue(), 12);
        assertEquals(result.getDayOfMonth(), 10);
    }

    @Test
    public void testDeserialize_withNonStandardFormatDifferentMonth_succeeds() throws JsonProcessingException {
        String json = "\"Mon Jan 15 08:30:00 UTC 2024\"";

        OffsetDateTime result = objectMapper.readValue(json, OffsetDateTime.class);

        assertNotNull(result);
        assertEquals(result.getYear(), 2024);
        assertEquals(result.getMonthValue(), 1);
        assertEquals(result.getDayOfMonth(), 15);
    }
}
