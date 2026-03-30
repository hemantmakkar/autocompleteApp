package com.autocomplete.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "autocomplete.frequency-file=${java.io.tmpdir}/typeahead-test-freq-${random.uuid}.json"
})
class SuggestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void emptyPrefixReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/suggestions").param("q", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions.length()").value(0));
    }

    @Test
    void recordSearchBoostsRanking() throws Exception {
        mockMvc.perform(get("/api/suggestions").param("q", "j"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[0]").exists());

        mockMvc.perform(post("/api/searches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"json parser\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/suggestions").param("q", "j"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[0]").value("json parser"));
    }
}
