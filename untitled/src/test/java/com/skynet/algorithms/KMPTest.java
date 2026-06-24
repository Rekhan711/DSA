package com.skynet.algorithms;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KMPTest {

    @Test
    void exactMatch_singleOccurrence() {
        List<Integer> positions = KMP.search("Alice Johnson", "Johnson");
        assertEquals(List.of(6), positions);
    }

    @Test
    void noMatch_returnsEmptyList() {
        List<Integer> positions = KMP.search("Alice Johnson", "Williams");
        assertTrue(positions.isEmpty());
    }

    @Test
    void multipleOccurrences_allFound() {
        // "ab" occurs at positions 0 and 2 in "ababc"
        List<Integer> positions = KMP.search("ababc", "ab");
        assertEquals(List.of(0, 2), positions);
    }

    @Test
    void caseInsensitive_matchFound() {
        assertTrue(KMP.contains("Alice JOHNSON", "johnson"));
    }

    @Test
    void emptyPattern_returnsEmptyList() {
        List<Integer> positions = KMP.search("hello world", "");
        assertTrue(positions.isEmpty());
    }

    @Test
    void patternLongerThanText_returnsEmptyList() {
        List<Integer> positions = KMP.search("ab", "abcdef");
        assertTrue(positions.isEmpty());
    }

    @Test
    void patternEqualsText_matchAtZero() {
        List<Integer> positions = KMP.search("hello", "hello");
        assertEquals(List.of(0), positions);
    }

    @Test
    void failureFunction_correctForABAB() {
        // pattern = "abab" → failure = [0, 0, 1, 2]
        int[] fail = KMP.buildFailureFunction("abab");
        assertArrayEquals(new int[]{0, 0, 1, 2}, fail);
    }

    @Test
    void failureFunction_allSameChars() {
        // pattern = "aaaa" → failure = [0, 1, 2, 3]
        int[] fail = KMP.buildFailureFunction("aaaa");
        assertArrayEquals(new int[]{0, 1, 2, 3}, fail);
    }

    @Test
    void overlappingMatches_allFoundInManifest() {
        // Searching "aa" in "aaaa" — should find at 0, 1, 2
        List<Integer> positions = KMP.search("aaaa", "aa");
        assertEquals(List.of(0, 1, 2), positions);
    }

    @Test
    void searchInLargeManifest_findsCorrectPositions() {
        // Simulated manifest of names
        String manifest = "Alice Johnson; Bob Williams; Carol Johnson; David Lee";
        List<Integer> positions = KMP.search(manifest, "Johnson");
        assertEquals(2, positions.size()); // appears twice
    }
}