package de.dauer.migration.renten.antrag.business.model;

import de.dauer.migration.renten.antrag.model.Anrede;
import lombok.Builder;

import java.time.LocalDate;

@Builder(toBuilder = true)
public record PersoneninformationDTO(Anrede anrede,
                                     String nachname,
                                     String vorname,
                                     LocalDate geburtsdatum,
                                     Boolean elterneigenschaft,
                                     String steuerId) {
}


