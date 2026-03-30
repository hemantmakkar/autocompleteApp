package com.autocomplete.model;

import java.util.List;

public record SuggestionsResponse(List<String> suggestions) {
}
