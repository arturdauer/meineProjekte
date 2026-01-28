package de.dauer.migration.renten.antrag.controller.model;

import lombok.Builder;

@Builder
public record Prozessinformation(String processInstanceId) {
}
