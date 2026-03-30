package com.autocomplete;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.autocomplete.config.AutocompleteProperties;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableConfigurationProperties(AutocompleteProperties.class)
public class AutocompleteApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutocompleteApplication.class, args);
    }
}
