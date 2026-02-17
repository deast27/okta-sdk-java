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
            "\"lastUpdated\": \"2024-12-10T15:30:00Z\"," +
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
    public void testDeserialize_withNonStandardDateFormat_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"owner789\"," +
            "\"displayName\": \"Jane Doe\"," +
            "\"lastUpdated\": \"Wed Dec 10 19:57:11 UTC 2025\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "owner789");
        assertEquals(result.getDisplayName(), "Jane Doe");
        assertNotNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withSingleDigitDayDateFormat_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerSingleDay\"," +
            "\"lastUpdated\": \"Wed Dec  7 19:57:11 UTC 2025\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerSingleDay");
    }

    @Test
    public void testDeserialize_withInvalidDateFormat_returnsNullDate() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerBadDate\"," +
            "\"lastUpdated\": \"not-a-date\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerBadDate");
        assertNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withEmptyDateString_returnsNullDate() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerEmptyDate\"," +
            "\"lastUpdated\": \"\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerEmptyDate");
        assertNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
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
        assertNull(result.getDisplayName());
        assertNull(result.getLastUpdated());
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        GroupOwner result = objectMapper.readValue("{}", GroupOwner.class);

        assertNotNull(result);
        assertNull(result.getId());
        assertNull(result.getDisplayName());
    }

    @Test
    public void testDeserialize_withInvalidOriginType_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerBadOrigin\"," +
            "\"originType\": \"INVALID_ORIGIN\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerBadOrigin");
    }

    @Test
    public void testDeserialize_withInvalidType_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"id\": \"ownerBadType\"," +
            "\"type\": \"INVALID_TYPE\"" +
            "}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "ownerBadType");
    }

    @Test
    public void testDeserialize_withResolvedFalse_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"ownerResolved\", \"resolved\": false}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getResolved(), false);
    }

    @Test
    public void testDeserialize_withIdOnly_succeeds() throws JsonProcessingException {
        String json = "{\"id\": \"justAnId\"}";

        GroupOwner result = objectMapper.readValue(json, GroupOwner.class);

        assertNotNull(result);
        assertEquals(result.getId(), "justAnId");
        assertNull(result.getDisplayName());
        assertNull(result.getLastUpdated());
        assertNull(result.getOriginId());
        assertNull(result.getOriginType());
        assertNull(result.getType());
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", GroupOwner.class);
    }
}
