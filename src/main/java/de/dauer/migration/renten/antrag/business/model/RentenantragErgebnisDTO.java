package de.dauer.migration.renten.antrag.business.model;

import de.dauer.migration.renten.antrag.controller.model.Prozessinformation;
import lombok.Builder;

@Builder
public record RentenantragErgebnisDTO(Prozessinformation prozessinformation) {

}
