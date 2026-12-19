package com.codewalnut.search.service;

import com.codewalnut.search.model.Category;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SearchQueryValidatorTest {

    private final SearchQueryValidator validator = new SearchQueryValidator();

    @Test
    void validatesDefaultsWhenParamsAreMissingOrBlank() {
        var params = validator.validate("   ", " ", null, "");
        assertThat(params.normalizedPrefix()).isEmpty();
        assertThat(params.escapedLikePrefix()).isNull();
        assertThat(params.category()).isNull();
        assertThat(params.page()).isEqualTo(0);
        assertThat(params.size()).isEqualTo(20);
    }

    @Test
    void normalizesPrefixAndEscapesSqlLikeWildcards() {
        var params = validator.validate("  Alpha_100%\\Test  ", "TOOLS", "2", "50");
        assertThat(params.normalizedPrefix()).isEqualTo("alpha_100%\\test");
        assertThat(params.escapedLikePrefix()).isEqualTo("alpha\\_100\\%\\\\test");
        assertThat(params.category()).isEqualTo(Category.TOOLS);
        assertThat(params.page()).isEqualTo(2);
        assertThat(params.size()).isEqualTo(50);
    }

    @Test
    void rejectsQueryExceeding80CharactersAfterTrim() {
        String eightyOneChars = "a".repeat(81);
        assertThatThrownBy(() -> validator.validate("  " + eightyOneChars + "  ", null, null, null))
                .isInstanceOf(InvalidSearchParamException.class);
    }

    @Test
    void rejectsInvalidCategoryCaseSensitively() {
        assertThatThrownBy(() -> validator.validate(null, "tools", null, null))
                .isInstanceOf(InvalidSearchParamException.class);
        assertThatThrownBy(() -> validator.validate(null, "TO", null, null))
                .isInstanceOf(InvalidSearchParamException.class);
    }

    @Test
    void rejectsOutOfRangeOrNonNumericPageAndSize() {
        assertThatThrownBy(() -> validator.validate(null, null, "-1", null))
                .isInstanceOf(InvalidSearchParamException.class);
        assertThatThrownBy(() -> validator.validate(null, null, "1001", null))
                .isInstanceOf(InvalidSearchParamException.class);
        assertThatThrownBy(() -> validator.validate(null, null, "abc", null))
                .isInstanceOf(InvalidSearchParamException.class);

        assertThatThrownBy(() -> validator.validate(null, null, null, "0"))
                .isInstanceOf(InvalidSearchParamException.class);
        assertThatThrownBy(() -> validator.validate(null, null, null, "101"))
                .isInstanceOf(InvalidSearchParamException.class);
        assertThatThrownBy(() -> validator.validate(null, null, null, "ten"))
                .isInstanceOf(InvalidSearchParamException.class);
    }
}

