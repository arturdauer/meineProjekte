package de.dauer.migration.renten.antrag.business.service;

import de.dauer.migration.renten.antrag.repository.AntragRepository;
import de.dauer.migration.renten.antrag.repository.entity.AntragEntity;
import de.dauer.migration.renten.common.repository.ProzessInformationEntity;
import jakarta.inject.Inject;
import jakarta.inject.Qualifier;
import org.springframework.stereotype.Component;
import de.dauer.migration.renten.antrag.business.model.RentenantragDTO;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RentenantragServiceImpl implements RentenantragService {

    @Inject
    private AntragRepository repository;

    @Override
//    @Transactional( transactionManager = "antragTransactionManager")
    public Long legeAntragAn(RentenantragDTO rentenantrag) {
        AntragEntity antrag = AntragEntity.builder()
                .vorgangId("VA010001")
                .businesspartnerId(rentenantrag.businesspartnerId())
                .camundaInformation(ProzessInformationEntity.builder()
                        .processInstanceId("rentenantrag")
                        .build())
                .build();

        final AntragEntity persistenAntrag = repository.save(antrag);
        return persistenAntrag.getId();
    }
}
