package com.skynet.algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class KMP {

    private KMP() { /* utility class */ }

    public static List<Integer> search(String text, String pattern) {
        Objects.requireNonNull(text,    "text must not be null");
        Objects.requireNonNull(pattern, "pattern must not be null");

        if (pattern.isEmpty()) return Collections.emptyList();

        // Normalise to lower-case for case-insensitive matching
        String t = text.toLowerCase();
        String p = pattern.toLowerCase();

        int n = t.length();
        int m = p.length();

        if (m > n) return Collections.emptyList();

        // Build failure function
        int[] fail = buildFailureFunction(p);

        List<Integer> matches = new ArrayList<>();
        int j = 0; // number of chars matched so far in pattern

        for (int i = 0; i < n; i++) {
            // On mismatch after j > 0, fall back using failure function
            while (j > 0 && t.charAt(i) != p.charAt(j)) {
                j = fail[j - 1];
            }
            if (t.charAt(i) == p.charAt(j)) {
                j++;
            }
            if (j == m) {
                // Full match ends at index i; start index = i - m + 1
                matches.add(i - m + 1);
                // Continue searching after overlap using failure function
                j = fail[j - 1];
            }
        }

        return Collections.unmodifiableList(matches);
    }

    static int[] buildFailureFunction(String pattern) {
        int m    = pattern.length();
        int[] lps = new int[m]; // lps = longest proper prefix which is also suffix
        lps[0]   = 0;           // single char has no proper prefix

        int len = 0; // length of previous longest prefix suffix
        int i   = 1;

        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    // Don't advance i; try a shorter prefix
                    len = lps[len - 1];
                } else {
                    lps[i] = 0;
                    i++;
                }
            }
        }
        return lps;
    }

    public static boolean contains(String text, String pattern) {
        return !search(text, pattern).isEmpty();
    }
}