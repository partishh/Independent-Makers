package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.exception.InvalidInputException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Shared validation and normalization helpers for service inputs.
 */
final class InputSupport {

    private InputSupport() {
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    static List<String> normalizeTags(List<String> rawTags) {
        if (rawTags == null) {
            return new ArrayList<>();
        }
        List<String> normalized = new ArrayList<>();
        Set<String> seenLower = new LinkedHashSet<>();
        for (String tag : rawTags) {
            if (tag == null || tag.trim().isEmpty()) {
                throw new InvalidInputException("Category tags must not be null or blank");
            }
            String trimmed = tag.trim();
            String key = trimmed.toLowerCase(Locale.ROOT);
            if (seenLower.add(key)) {
                normalized.add(trimmed);
            }
        }
        return normalized;
    }

    static void requirePositiveId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new InvalidInputException(fieldName + " must be a positive ID");
        }
    }
}
