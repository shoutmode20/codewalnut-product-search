package com.codewalnut.search.service;

import com.codewalnut.search.model.Category;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class SearchQueryValidator {

    public static final int MAX_QUERY_LENGTH = 80;
    public static final int MIN_PAGE = 0;
    public static final int MAX_PAGE = 1000;
    public static final int DEFAULT_PAGE = 0;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;
    public static final int DEFAULT_SIZE = 20;

    public record ValidatedSearchParams(
            String normalizedPrefix,
            String escapedLikePrefix,
            Category category,
            int page,
            int size
    ) {
    }

    public ValidatedSearchParams validate(String rawQ, String rawCategory, String rawPage, String rawSize) {
        String normalizedPrefix = normalizePrefix(rawQ);
        String escapedPrefix = escapeLikePrefix(normalizedPrefix);
        Category category = parseCategory(rawCategory);
        int page = parseIntInRange(rawPage, "page", DEFAULT_PAGE, MIN_PAGE, MAX_PAGE);
        int size = parseIntInRange(rawSize, "size", DEFAULT_SIZE, MIN_SIZE, MAX_SIZE);
        return new ValidatedSearchParams(normalizedPrefix, escapedPrefix, category, page, size);
    }

    public String normalizePrefix(String rawQ) {
        if (rawQ == null) {
            return "";
        }
        String trimmed = rawQ.trim();
        if (trimmed.length() > MAX_QUERY_LENGTH) {
            throw new InvalidSearchParamException(
                    "Parameter 'q' must not exceed " + MAX_QUERY_LENGTH + " characters after trimming."
            );
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    public String escapeLikePrefix(String normalizedPrefix) {
        if (normalizedPrefix == null || normalizedPrefix.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder(normalizedPrefix.length());
        for (int i = 0; i < normalizedPrefix.length(); i++) {
            char c = normalizedPrefix.charAt(i);
            if (c == '\\' || c == '%' || c == '_') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public Category parseCategory(String rawCategory) {
        if (rawCategory == null) {
            return null;
        }
        String trimmed = rawCategory.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        for (Category c : Category.values()) {
            if (c.name().equals(trimmed)) {
                return c;
            }
        }
        throw new InvalidSearchParamException(
                "Parameter 'category' must be one of TOOLS, OFFICE, ELECTRONICS (case-sensitive)."
        );
    }

    public int parseIntInRange(String raw, String name, int defaultValue, int min, int max) {
        if (raw == null || raw.trim().isEmpty()) {
            return defaultValue;
        }
        int parsed;
        try {
            parsed = Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidSearchParamException("Parameter '" + name + "' must be a valid integer.");
        }
        if (parsed < min || parsed > max) {
            throw new InvalidSearchParamException(
                    "Parameter '" + name + "' must be between " + min + " and " + max + " inclusive."
            );
        }
        return parsed;
    }
}

