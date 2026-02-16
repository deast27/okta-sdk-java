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
        SimpleModule module = new SimpleModule();
        module.addDeserializer(ListJwk200ResponseInner.class, new JwkResponseDeserializer());
        objectMapper.registerModule(module);
    }

    @Test
    public void testDeserializeWithKidAndKty() throws JsonProcessingException {
        String json = "{\"kid\": \"key123\", \"kty\": \"RSA\", \"e\": \"AQAB\", \"n\": \"modulus_value\", \"status\": \"ACTIVE\"}";

        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);

        assertNotNull(result);
        assertEquals(result.getE(), "AQAB");
        assertEquals(result.getKty(), ListJwk200ResponseInner.KtyEnum.RSA);
        assertEquals(result.getN(), "modulus_value");
        assertEquals(result.getKid(), "key123");
        assertEquals(result.getStatus(), ListJwk200ResponseInner.StatusEnum.ACTIVE);
    }

    @Test
    public void testDeserializeMinimal() throws JsonProcessingException {
        String json = "{\"kid\": \"key789\"}";
        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);
        assertNotNull(result);
        assertEquals(result.getKid(), "key789");
    }

    @Test
    public void testDeserializeEmpty() throws JsonProcessingException {
        String json = "{}";
        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);
        assertNotNull(result);
    }

    @Test
    public void testDeserializeWithNullValues() throws JsonProcessingException {
        String json = "{\"kid\": null, \"e\": null, \"kty\": null}";
        ListJwk200ResponseInner result = objectMapper.readValue(json, ListJwk200ResponseInner.class);
        assertNotNull(result);
        assertNull(result.getKid());
    }

    @Test
    public void testConstructors() {
        JwkResponseDeserializer d1 = new JwkResponseDeserializer();
        JwkResponseDeserializer d2 = new JwkResponseDeserializer(ListJwk200ResponseInner.class);
        assertNotNull(d1);
        assertNotNull(d2);
    }
}
