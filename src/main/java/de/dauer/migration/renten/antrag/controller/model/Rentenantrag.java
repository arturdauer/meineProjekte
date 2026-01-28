package de.dauer.migration.renten.antrag.controller.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
public record Rentenantrag(
        @Valid @NotNull String businesspartnerId,
        Personeninformation person,
        List<String> metainformation
        ) {}
