package com.okta.sdk.resource.client;

import org.testng.annotations.Test;

import java.util.*;
import java.util.function.Function;

import static org.testng.Assert.*;

public class PagedIteratorTest {

    @Test
    public void testSinglePageIteration() {
        List<String> page1 = Arrays.asList("a", "b", "c");
        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            return new ApiResponse<>(200, headers, page1);
        };

        PagedIterator<String> iterator = new PagedIterator<>(fetcher);
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        assertEquals(collected.size(), 3);
        assertEquals(collected.get(0), "a");
        assertEquals(collected.get(2), "c");
    }

    @Test
    public void testMultiPageIteration() {
        List<String> page1 = Arrays.asList("a", "b");
        List<String> page2 = Arrays.asList("c", "d");

        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            if (url == null) {
                headers.put("Link", Collections.singletonList("<https://example.com/next>; rel=\"next\""));
                return new ApiResponse<>(200, headers, page1);
            } else {
                return new ApiResponse<>(200, headers, page2);
            }
        };

        PagedIterator<String> iterator = new PagedIterator<>(fetcher);
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        assertEquals(collected.size(), 4);
        assertEquals(collected.get(0), "a");
        assertEquals(collected.get(3), "d");
    }

    @Test
    public void testEmptyResponse() {
        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            return new ApiResponse<>(200, headers, Collections.emptyList());
        };

        PagedIterator<String> iterator = new PagedIterator<>(fetcher);
        assertFalse(iterator.hasNext());
    }

    @Test
    public void testNullResponseBody() {
        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            return new ApiResponse<>(200, headers, null);
        };

        PagedIterator<String> iterator = new PagedIterator<>(fetcher);
        assertFalse(iterator.hasNext());
    }

    @Test(expectedExceptions = NoSuchElementException.class)
    public void testNextOnEmptyThrows() {
        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            return new ApiResponse<>(200, headers, Collections.emptyList());
        };

        PagedIterator<String> iterator = new PagedIterator<>(fetcher);
        iterator.next();
    }

    @Test
    public void testLinkHeaderCaseInsensitive() {
        List<String> page1 = Arrays.asList("a");
        List<String> page2 = Arrays.asList("b");

        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            if (url == null) {
                headers.put("link", Collections.singletonList("<https://example.com/next>; rel=\"next\""));
                return new ApiResponse<>(200, headers, page1);
            } else {
                return new ApiResponse<>(200, headers, page2);
            }
        };

        PagedIterator<String> iterator = new PagedIterator<>(fetcher);
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        assertEquals(collected.size(), 2);
    }

    @Test
    public void testNullHeaders() {
        List<String> page1 = Arrays.asList("a");

        Function<String, ApiResponse<List<String>>> fetcher = url ->
            new ApiResponse<>(200, null, page1);

        PagedIterator<String> iterator = new PagedIterator<>(fetcher);
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        assertEquals(collected.size(), 1);
    }
}
