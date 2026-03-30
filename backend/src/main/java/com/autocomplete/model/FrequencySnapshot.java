package com.autocomplete.model;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FrequencySnapshot {

    private Map<String, Long> counts = new HashMap<>();

    public Map<String, Long> getCounts() {
        return counts;
    }

    public void setCounts(Map<String, Long> counts) {
        this.counts = counts != null ? counts : new HashMap<>();
    }
}
