package de.dauer.migration.renten.antrag.repository.entity;

import de.dauer.migration.renten.common.repository.BasisEntity;
import de.dauer.migration.renten.common.repository.ProzessInformationEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;

@Entity
@Table(name = "ANTRAG")
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(toBuilder = true)
@Getter
@Setter
public class AntragEntity extends BasisEntity {

    @Serial
    private static final long serialVersionUID = -6744320187180064800L;

    @Embedded
    @AttributeOverride(name = "camundaProcessInstanceId",
            column = @Column(name = "CAMUNDA_PROCESS_INSTANCE_ID", length = 36))
    private ProzessInformationEntity camundaInformation;

    private String vorgangId;

    @Column(name = "businesspartnerId")
    private String businesspartnerId;


}
