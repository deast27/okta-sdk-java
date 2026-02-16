package com.okta.sdk.resource.client;

import org.testng.annotations.Test;

import java.util.*;
import java.util.function.Function;

import static org.testng.Assert.*;

public class PagedIterableTest {

    @Test
    public void testIterableCreatesNewIterators() {
        List<String> page = Arrays.asList("a", "b", "c");
        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            return new ApiResponse<>(200, headers, page);
        };

        PagedIterable<String> iterable = new PagedIterable<>(fetcher);

        Iterator<String> iter1 = iterable.iterator();
        Iterator<String> iter2 = iterable.iterator();

        assertNotSame(iter1, iter2);
    }

    @Test
    public void testForEachLoop() {
        List<String> page = Arrays.asList("x", "y");
        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            return new ApiResponse<>(200, headers, page);
        };

        PagedIterable<String> iterable = new PagedIterable<>(fetcher);

        List<String> collected = new ArrayList<>();
        for (String item : iterable) {
            collected.add(item);
        }

        assertEquals(collected.size(), 2);
        assertEquals(collected.get(0), "x");
        assertEquals(collected.get(1), "y");
    }

    @Test
    public void testMultipleIterations() {
        List<String> page = Arrays.asList("a");
        Function<String, ApiResponse<List<String>>> fetcher = url -> {
            Map<String, List<String>> headers = new HashMap<>();
            return new ApiResponse<>(200, headers, page);
        };

        PagedIterable<String> iterable = new PagedIterable<>(fetcher);

        int count1 = 0;
        for (String item : iterable) { count1++; }

        int count2 = 0;
        for (String item : iterable) { count2++; }

        assertEquals(count1, 1);
        assertEquals(count2, 1);
    }
}
