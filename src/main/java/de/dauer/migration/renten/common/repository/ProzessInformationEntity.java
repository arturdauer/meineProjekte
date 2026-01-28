package de.dauer.migration.renten.common.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jdk.jfr.Name;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ProzessInformationEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 484952481642342197L;

    @NotNull(message = "Camunda-Prozessinstanz-Id fehlt.")
    @Size(min = 1, max = 36, message = "Die Camunda-Prozessinstanz-Id ist laenger als 36 Zeichen.")
    @Column(name = "processInstanceId")
    private String processInstanceId;
}
