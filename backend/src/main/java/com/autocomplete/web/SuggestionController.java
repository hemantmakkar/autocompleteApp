package com.autocomplete.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autocomplete.model.SearchRecordRequest;
import com.autocomplete.model.SuggestionsResponse;
import com.autocomplete.service.SuggestionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class SuggestionController {

    private final SuggestionService suggestionService;

    public SuggestionController(SuggestionService suggestionService) {
        this.suggestionService = suggestionService;
    }

    @GetMapping("/suggestions")
    public SuggestionsResponse suggestions(@RequestParam(name = "q", required = false) String q) {
        List<String> list = suggestionService.suggestions(q == null ? "" : q);
        return new SuggestionsResponse(list);
    }

    @PostMapping("/searches")
    public ResponseEntity<Void> recordSearch(@Valid @RequestBody SearchRecordRequest body) {
        suggestionService.recordSearch(body.query());
        return ResponseEntity.noContent().build();
    }
}
