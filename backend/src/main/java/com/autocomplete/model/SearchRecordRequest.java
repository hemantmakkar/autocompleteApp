package com.autocomplete.model;

import jakarta.validation.constraints.NotBlank;

public record SearchRecordRequest(
        @NotBlank String query
) {
}
