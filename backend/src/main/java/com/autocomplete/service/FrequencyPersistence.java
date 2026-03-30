package com.autocomplete.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.autocomplete.config.AutocompleteProperties;
import com.autocomplete.model.FrequencySnapshot;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.autocomplete.trie.PrefixTrie;

@Component
public class FrequencyPersistence {

    private final AutocompleteProperties properties;
    private final ObjectMapper objectMapper;

    public FrequencyPersistence(AutocompleteProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public void loadInto(ConcurrentHashMap<String, Long> counts, PrefixTrie trie) {
        Path path = Path.of(properties.getFrequencyFile()).toAbsolutePath().normalize();
        if (!Files.isRegularFile(path)) {
            return;
        }
        try {
            FrequencySnapshot snap = objectMapper.readValue(path.toFile(), FrequencySnapshot.class);
            for (Map.Entry<String, Long> e : snap.getCounts().entrySet()) {
                if (e.getKey() == null || e.getKey().isBlank()) {
                    continue;
                }
                String key = PrefixTrie.normalizeKey(e.getKey());
                long v = e.getValue() != null ? e.getValue() : 0L;
                counts.merge(key, v, Long::sum);
                trie.insert(e.getKey().trim(), 0L);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load frequency file: " + path, e);
        }
    }

    public void save(ConcurrentHashMap<String, Long> counts) {
        Path path = Path.of(properties.getFrequencyFile()).toAbsolutePath().normalize();
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            FrequencySnapshot snap = new FrequencySnapshot();
            snap.setCounts(Map.copyOf(counts));
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), snap);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save frequency file: " + path, e);
        }
    }
}
