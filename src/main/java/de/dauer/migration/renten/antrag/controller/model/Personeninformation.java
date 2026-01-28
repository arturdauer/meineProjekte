package de.dauer.migration.renten.antrag.controller.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.dauer.migration.renten.antrag.model.Anrede;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record Personeninformation(@Valid @NotNull Anrede anrede,
                                  String nachname,
                                  String vorname,
                                  LocalDate geburtsdatum,
                                  @JsonProperty("kinderVorhanden") Boolean elterneigenschaft,
                                  String steuerId) {
}


