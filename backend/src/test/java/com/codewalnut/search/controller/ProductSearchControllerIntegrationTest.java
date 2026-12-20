package com.codewalnut.search.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.seed.generated-count=50")
@AutoConfigureMockMvc
@SuppressWarnings("null")
class ProductSearchControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void searchPrefixAndCategoryExcludesInactiveAndOrdersDeterministically() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", " ALPHA ")
                        .param("category", "TOOLS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.totalPages", is(1)))
                .andExpect(jsonPath("$.items", hasSize(3)))
                .andExpect(jsonPath("$.items[0].id", is("FIX-001")))
                .andExpect(jsonPath("$.items[1].id", is("FIX-002")))
                .andExpect(jsonPath("$.items[2].id", is("FIX-003")))
                .andExpect(jsonPath("$.items[0].nameKey").doesNotExist())
                .andExpect(jsonPath("$.items[0].active").doesNotExist());
    }

    @Test
    void regexCharactersAreTreatedLiterally() throws Exception {
        mockMvc.perform(get("/api/products/search").param("q", "A+B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.items[0].id", is("FIX-005")));

        mockMvc.perform(get("/api/products/search").param("q", ".*"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void paginationAndOutOfRangePageReturnExpectedTotals() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].id", is("FIX-001")))
                .andExpect(jsonPath("$.items[1].id", is("FIX-002")));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].id", is("FIX-003")));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "2")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void invalidParametersReturn400() throws Exception {
        mockMvc.perform(get("/api/products/search").param("category", "TO"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search").param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search").param("page", "1001"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search").param("size", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search").param("size", "101"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search").param("size", "abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/search").param("q", "x".repeat(81)))
                .andExpect(status().isBadRequest());
    }
}

