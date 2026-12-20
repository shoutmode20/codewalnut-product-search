package com.codewalnut.search.service;

import com.codewalnut.search.dto.ProductDto;
import com.codewalnut.search.dto.SearchResponse;
import com.codewalnut.search.repository.ProductRepository;
import com.codewalnut.search.service.SearchQueryValidator.ValidatedSearchParams;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductSearchService {

    private final ProductRepository productRepository;
    private final SearchQueryValidator validator;

    public ProductSearchService(ProductRepository productRepository, SearchQueryValidator validator) {
        this.productRepository = productRepository;
        this.validator = validator;
    }

    @Transactional(readOnly = true)
    public SearchResponse search(String q, String category, String page, String size) {
        ValidatedSearchParams params = validator.validate(q, category, page, size);
        PageRequest pageable = PageRequest.of(params.page(), params.size());
        Page<ProductDto> result = productRepository.searchActive(
                params.escapedLikePrefix(),
                params.category(),
                pageable
        );
        long total = result.getTotalElements();
        int totalPages = total == 0 ? 0 : result.getTotalPages();
        return new SearchResponse(
                result.getContent(),
                params.page(),
                params.size(),
                total,
                totalPages
        );
    }
}

