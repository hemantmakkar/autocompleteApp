package com.autocomplete.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "autocomplete")
public class AutocompleteProperties {

    /**
     * Path to JSON file storing search frequency counts (persisted across restarts).
     */
    private String frequencyFile = "data/search-frequencies.json";

    public String getFrequencyFile() {
        return frequencyFile;
    }

    public void setFrequencyFile(String frequencyFile) {
        this.frequencyFile = frequencyFile;
    }
}
