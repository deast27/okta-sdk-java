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
import com.okta.sdk.resource.model.ListJwk200ResponseInner;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class JwkResponseDeserializerTest {

    private ObjectMapper objectMapper;

    @BeforeMethod
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.addMixIn(ListJwk200ResponseInner.class, IgnoreTypeInfoMixIn.class);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(ListJwk200ResponseInner.class, new JwkResponseDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserialize_withAllFields_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"e\": \"AQAB\"," +
            "\"kty\": \"RSA\"," +
            "\"n\": \"modulus_value\"," +
            "\"use\": \"enc\"," +
            "\"kid\": \"kid123\"," +
            "\"status\": \"ACTIVE\"" +
            "}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getE(), "AQAB");
        assertEquals(result.getKty(), ListJwk200ResponseInner.KtyEnum.RSA);
        assertEquals(result.getN(), "modulus_value");
        assertEquals(result.getUse(), ListJwk200ResponseInner.UseEnum.ENC);
        assertEquals(result.getKid(), "kid123");
        assertEquals(result.getStatus(), ListJwk200ResponseInner.StatusEnum.ACTIVE);
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"kty\": \"RSA\", \"kid\": \"kid456\"}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getKty(), ListJwk200ResponseInner.KtyEnum.RSA);
        assertEquals(result.getKid(), "kid456");
        assertNull(result.getE());
        assertNull(result.getN());
        assertNull(result.getUse());
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"e\": null," +
            "\"kty\": null," +
            "\"n\": null," +
            "\"use\": null," +
            "\"kid\": null," +
            "\"status\": null" +
            "}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertNull(result.getE());
        assertNull(result.getKty());
        assertNull(result.getN());
        assertNull(result.getUse());
        assertNull(result.getKid());
    }

    @Test
    public void testDeserialize_withInactiveStatus_succeeds() throws JsonProcessingException {
        String json = "{\"kid\": \"kid789\", \"status\": \"INACTIVE\"}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getStatus(), ListJwk200ResponseInner.StatusEnum.INACTIVE);
    }

    @Test
    public void testDeserialize_withLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"kid\": \"kidWithLinks\"," +
            "\"kty\": \"RSA\"," +
            "\"_links\": {}" +
            "}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getKid(), "kidWithLinks");
    }

    @Test
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertNull(result.getKid());
        assertNull(result.getKty());
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ invalid }", ListJwk200ResponseInner.class);
    }

    @Test
    public void testDeserialize_withUnknownFields_ignores() throws JsonProcessingException {
        String json = "{" +
            "\"kid\": \"kidExtra\"," +
            "\"unknownField\": \"value\"" +
            "}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getKid(), "kidExtra");
    }
}
