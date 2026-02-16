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
        SimpleModule module = new SimpleModule();
        module.addDeserializer(GroupOwner.class, new GroupOwnerDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withAllFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"owner123\"," +
            "\"displayName\": \"John Doe\"," +
            "\"lastUpdated\": \"2024-12-10T19:57:11Z\"," +
            "\"originId\": \"origin456\"," +
            "\"originType\": \"APPLICATION\"," +
            "\"resolved\": true," +
            "\"type\": \"USER\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "owner123");
        assertEquals(result.getDisplayName(), "John Doe");
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getOriginId(), "origin456");
        assertEquals(result.getOriginType(), GroupOwnerOriginType.APPLICATION);
        assertEquals(result.getResolved(), true);
        assertEquals(result.getType(), GroupOwnerType.USER);
    }

    @Test
    public void testDeserialize_withIdOnly_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"owner789\"}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "owner789");
        assertNull(result.getDisplayName());
        assertNull(result.getLastUpdated());
        assertNull(result.getOriginId());
        assertNull(result.getOriginType());
        assertNull(result.getResolved());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerNull\"," +
            "\"displayName\": null," +
            "\"lastUpdated\": null," +
            "\"originId\": null," +
            "\"originType\": null," +
            "\"resolved\": null," +
            "\"type\": null" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerNull");
        assertNull(result.getDisplayName());
        assertNull(result.getLastUpdated());
        assertNull(result.getOriginId());
        assertNull(result.getOriginType());
        assertNull(result.getResolved());
        assertNull(result.getType());
    }

    @Test
    public void testDeserialize_withNonStandardDateFormat_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerDate\"," +
            "\"lastUpdated\": \"Wed Dec 10 19:57:11 UTC 2025\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerDate");
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getLastUpdated().getYear(), 2025);
        assertEquals(result.getLastUpdated().getMonthValue(), 12);
        assertEquals(result.getLastUpdated().getDayOfMonth(), 10);
    }

    @Test
    public void testDeserialize_withSingleDigitDayDate_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerSingleDay\"," +
            "\"lastUpdated\": \"Sat Dec  7 19:57:11 UTC 2024\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getLastUpdated().getDayOfMonth(), 7);
    }

    @Test
    public void testDeserialize_withInvalidDateFormat_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerBadDate\"," +
            "\"lastUpdated\": \"not-a-valid-date\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerBadDate");
        assertNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withInvalidEnumValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerBadEnum\"," +
            "\"originType\": \"INVALID_ORIGIN\"," +
            "\"type\": \"INVALID_TYPE\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerBadEnum");
        assertEquals(result.getOriginType(), GroupOwnerOriginType.UNKNOWN_DEFAULT_OPEN_API);
        assertEquals(result.getType(), GroupOwnerType.UNKNOWN_DEFAULT_OPEN_API);
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getDisplayName());
    }

    @Test
    public void testDeserialize_withGroupOwnerType_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"ownerGroup\", \"type\": \"GROUP\"}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getType(), GroupOwnerType.GROUP);
    }

    @Test
    public void testDeserialize_withResolvedFalse_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"ownerResolved\", \"resolved\": false}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getResolved(), false);
    }

    @Test
    public void testDeserialize_withIso8601Date_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerIso\"," +
            "\"lastUpdated\": \"2024-06-15T10:30:00Z\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertNotNull(result.getLastUpdated());
        assertEquals(result.getLastUpdated().getYear(), 2024);
        assertEquals(result.getLastUpdated().getMonthValue(), 6);
    }

    @Test
    public void testDeserialize_withEmptyDateString_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerEmptyDate\"," +
            "\"lastUpdated\": \"\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerEmptyDate");
        assertNull(result.getLastUpdated());
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", GroupOwner.class);
    }
}
