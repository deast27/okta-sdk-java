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
            "\"n\": \"base64encodedmodulus\"," +
            "\"use\": \"enc\"," +
            "\"kid\": \"key123\"," +
            "\"status\": \"ACTIVE\"" +
            "}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getE(), "AQAB");
        assertEquals(result.getKty(), ListJwk200ResponseInner.KtyEnum.RSA);
        assertEquals(result.getN(), "base64encodedmodulus");
        assertEquals(result.getUse(), ListJwk200ResponseInner.UseEnum.ENC);
        assertEquals(result.getKid(), "key123");
        assertEquals(result.getStatus(), ListJwk200ResponseInner.StatusEnum.ACTIVE);
    }

    @Test
    public void testDeserialize_withMinimalFields_succeeds() throws JsonProcessingException {
        String json = "{\"kty\": \"RSA\", \"use\": \"enc\"}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getKty(), ListJwk200ResponseInner.KtyEnum.RSA);
        assertEquals(result.getUse(), ListJwk200ResponseInner.UseEnum.ENC);
        assertNull(result.getE());
        assertNull(result.getN());
        assertNull(result.getKid());
    }

    @Test
    public void testDeserialize_withEncryptionUse_succeeds() throws JsonProcessingException {
        String json = "{\"kty\": \"RSA\", \"use\": \"enc\", \"kid\": \"enc-key\"}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getUse(), ListJwk200ResponseInner.UseEnum.ENC);
        assertEquals(result.getKid(), "enc-key");
    }

    @Test
    public void testDeserialize_withNullValues_handlesGracefully() throws JsonProcessingException {
        String json = "{" +
            "\"e\": null," +
            "\"kty\": null," +
            "\"n\": null," +
            "\"use\": null," +
            "\"kid\": null," +
            "\"status\": null," +
            "\"_links\": null" +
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
    public void testDeserialize_withEmptyJson_succeeds() throws JsonProcessingException {
        String json = "{}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertNull(result.getE());
        assertNull(result.getKty());
    }

    @Test
    public void testDeserialize_withLinks_succeeds() throws JsonProcessingException {
        String json = "{" +
            "\"kty\": \"RSA\"," +
            "\"use\": \"enc\"," +
            "\"kid\": \"key456\"," +
            "\"_links\": {}" +
            "}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getKid(), "key456");
        assertNotNull(result.getLinks());
    }

    @Test
    public void testDeserialize_withInactiveStatus_succeeds() throws JsonProcessingException {
        String json = "{\"kid\": \"inactiveKey\", \"status\": \"INACTIVE\"}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getStatus(), ListJwk200ResponseInner.StatusEnum.INACTIVE);
    }

    @Test(expectedExceptions = JsonProcessingException.class)
    public void testDeserialize_withMalformedJson_throws() throws JsonProcessingException {
        objectMapper.readValue("{ not valid json }", ListJwk200ResponseInner.class);
    }

    @Test
    public void testConstructor_withNullClass() {
        JwkResponseDeserializer deserializer = new JwkResponseDeserializer(null);
        assertNotNull(deserializer);
    }

    @Test
    public void testConstructor_default() {
        JwkResponseDeserializer deserializer = new JwkResponseDeserializer();
        assertNotNull(deserializer);
    }
}
