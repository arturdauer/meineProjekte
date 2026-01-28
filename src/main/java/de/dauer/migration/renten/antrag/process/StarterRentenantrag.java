package de.dauer.migration.renten.antrag.process;

import de.dauer.migration.renten.antrag.business.model.RentenantragDTO;
import jakarta.inject.Inject;
import org.apache.commons.lang3.RandomStringUtils;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.variable.Variables;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StarterRentenantrag {
    static final String PROCESS_Rentenantrag = "RentenantragVerarbeitung";

    @Inject
    private RuntimeService runtimeService;

    public String strateRentenantrag(final RentenantragDTO rentenantrag) {
        Map<String, Object> inputVar = Variables.createVariables()
                .putValue(RentenantragVariablesDelegate.RENTENANTRAG, rentenantrag);

        final ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                PROCESS_Rentenantrag,
                ermittleBusinessKey(rentenantrag),
                inputVar
        );

        return processInstance.getRootProcessInstanceId();
    }

    private String ermittleBusinessKey(final RentenantragDTO rentenantrag) {
        return String.join(":", rentenantrag.businesspartnerId(), RandomStringUtils.random(10));
    }

}
