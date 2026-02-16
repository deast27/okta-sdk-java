package com.okta.sdk.resource.common;

import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpResponse;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class PagedListTest {

    @Test
    public void testDefaultConstructor() {
        PagedList<String> list = new PagedList<>();
        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testParameterizedConstructor() {
        List<String> items = Arrays.asList("a", "b", "c");
        PagedList<String> list = new PagedList<>(items, "https://self.com", "https://next.com?after=abc", null);
        assertEquals(list.size(), 3);
        assertEquals(list.getSelf(), "https://self.com");
        assertEquals(list.getNextPage(), "https://next.com?after=abc");
    }

    @Test
    public void testGetAfterWithValidUrl() {
        List<String> items = Arrays.asList("a");
        PagedList<String> list = new PagedList<>(items, "https://self.com",
            "https://example.com/api/v1/users?after=cursor123&limit=10", null);
        assertEquals(list.getAfter(), "cursor123");
    }

    @Test
    public void testGetAfterWithMalformedUrl() {
        List<String> items = Arrays.asList("a");
        PagedList<String> list = new PagedList<>(items, "https://self.com", "not-a-url", null);
        assertNull(list.getAfter());
    }

    @Test
    public void testHasMoreItemsTrue() {
        List<String> items = Arrays.asList("a");
        PagedList<String> list = new PagedList<>(items, "https://self.com",
            "https://example.com/api/v1/users?after=cursor123", null);
        assertTrue(list.hasMoreItems());
    }

    @Test
    public void testHasMoreItemsFalse() {
        List<String> items = Arrays.asList("a");
        PagedList<String> list = new PagedList<>(items, "https://self.com", "bad-url", null);
        assertFalse(list.hasMoreItems());
    }

    @Test
    public void testConstructPagedListWithLinkHeaders() {
        HttpResponse response = mock(HttpResponse.class);
        Header nextHeader = mock(Header.class);
        when(nextHeader.getValue()).thenReturn("<https://example.com/next?after=abc>; rel=\"next\"");
        Header selfHeader = mock(Header.class);
        when(selfHeader.getValue()).thenReturn("<https://example.com/self>; rel=\"self\"");
        when(response.getHeaders("link")).thenReturn(new Header[]{selfHeader, nextHeader});

        List<String> items = new ArrayList<>(Arrays.asList("a", "b"));
        Object result = PagedList.constructPagedList(response, items);

        assertTrue(result instanceof PagedList);
        PagedList<String> pagedList = (PagedList<String>) result;
        assertEquals(pagedList.size(), 2);
        assertEquals(pagedList.getSelf(), "https://example.com/self");
        assertEquals(pagedList.getNextPage(), "https://example.com/next?after=abc");
    }

    @Test
    public void testConstructPagedListNoLinkHeaders() {
        HttpResponse response = mock(HttpResponse.class);
        when(response.getHeaders("link")).thenReturn(new Header[0]);

        List<String> items = new ArrayList<>(Arrays.asList("a", "b"));
        Object result = PagedList.constructPagedList(response, items);

        assertTrue(result instanceof List);
        assertEquals(((List<?>) result).size(), 2);
    }

    @Test
    public void testConstructPagedListNullLinkHeaders() {
        HttpResponse response = mock(HttpResponse.class);
        when(response.getHeaders("link")).thenReturn(null);

        List<String> items = new ArrayList<>(Arrays.asList("a"));
        Object result = PagedList.constructPagedList(response, items);
        assertNotNull(result);
    }
}
