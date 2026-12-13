package com.prathviraj.expensetracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NaturalLanguageRequest(@NotBlank @Size(max = 500) String text) {
}
