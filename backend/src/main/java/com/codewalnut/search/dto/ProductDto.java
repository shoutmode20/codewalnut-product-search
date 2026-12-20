package com.codewalnut.search.dto;

import com.codewalnut.search.model.Category;

public record ProductDto(
        String id,
        String name,
        Category category,
        int priceCents
) {
}

