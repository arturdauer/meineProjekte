package de.dauer.migration.renten.antrag.business.model;

import lombok.Builder;

import java.io.Serializable;
import java.util.List;

@Builder(toBuilder = true)
public record RentenantragDTO(
        String businesspartnerId,
        PersoneninformationDTO person,
        List<String> metainformation
        ) implements Serializable {}
