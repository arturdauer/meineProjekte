package de.dauer.migration.renten.antrag.process;

import de.dauer.migration.renten.antrag.business.model.RentenantragDTO;
import de.dauer.migration.renten.antrag.business.service.RentenantragService;
import de.dauer.migration.renten.common.camunda.AbstractProcessVariablesDelegate;
import jakarta.inject.Inject;
import org.springframework.stereotype.Component;

@Component
public class RentenantragVariablesDelegate extends AbstractProcessVariablesDelegate {
    public static final String PROZESS_RENTENAUFTRAG = "RentenantragVerarbeitung";

    public static final String RENTENANTRAG = "antrag";

    @Inject
    private RentenantragService rentenantragService;

    RentenantragDTO getEingansdatanAntrag() {
        return businessProcess.getCurrentVariable(RENTENANTRAG);
    }
}
