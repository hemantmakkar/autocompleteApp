package com.autocomplete.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.autocomplete.model.SeedTerm;
import com.autocomplete.trie.PrefixTrie;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.autocomplete.trie.PrefixTrie.Terminal;

import jakarta.annotation.PostConstruct;

@Service
public class SuggestionService {

    private static final String TERMS_RESOURCE = "data/terms.json";

    private final PrefixTrie trie = new PrefixTrie();
    private final ConcurrentHashMap<String, Long> searchCounts = new ConcurrentHashMap<>();
    private final FrequencyPersistence frequencyPersistence;
    private final ObjectMapper objectMapper;

    public SuggestionService(FrequencyPersistence frequencyPersistence, ObjectMapper objectMapper) {
        this.frequencyPersistence = frequencyPersistence;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() throws IOException {
        loadSeedTerms();
        frequencyPersistence.loadInto(searchCounts, trie);
    }

    private void loadSeedTerms() throws IOException {
        ClassPathResource resource = new ClassPathResource(TERMS_RESOURCE);
        if (!resource.exists()) {
            return;
        }
        try (InputStream in = resource.getInputStream()) {
            List<SeedTerm> seeds = objectMapper.readValue(in, new TypeReference<>() {
            });
            for (SeedTerm s : seeds) {
                if (s.term() == null || s.term().isBlank()) {
                    continue;
                }
                trie.insert(s.term().trim(), s.weight());
            }
        }
    }

    public List<String> suggestions(String rawPrefix) {
        String prefix = rawPrefix == null ? "" : rawPrefix.trim();
        if (prefix.isEmpty()) {
            return List.of();
        }
        List<Terminal> candidates = trie.termsWithPrefix(prefix);
        return candidates.stream()
                .sorted(byRank())
                .limit(10)
                .map(Terminal::displayTerm)
                .toList();
    }

    private Comparator<Terminal> byRank() {
        Comparator<Terminal> byFrequency = Comparator
                .comparingLong((Terminal t) -> searchCounts.getOrDefault(t.normalizedKey(), 0L))
                .reversed();
        Comparator<Terminal> bySeed = Comparator.comparingLong(Terminal::seedWeight).reversed();
        Comparator<Terminal> byLabel = Comparator.comparing(Terminal::displayTerm, String.CASE_INSENSITIVE_ORDER);
        return byFrequency.thenComparing(bySeed).thenComparing(byLabel);
    }

    public void recordSearch(String rawQuery) {
        String q = rawQuery == null ? "" : rawQuery.trim();
        if (q.isEmpty()) {
            return;
        }
        trie.insert(q, 0L);
        String key = PrefixTrie.normalizeKey(q);
        searchCounts.merge(key, 1L, Long::sum);
        frequencyPersistence.save(searchCounts);
    }
}
