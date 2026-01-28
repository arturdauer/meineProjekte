package de.dauer.migration.renten.antrag.process;

import de.dauer.migration.renten.antrag.business.service.RentenantragService;
import jakarta.inject.Inject;
import org.camunda.bpm.engine.delegate.JavaDelegate;

abstract class AbstractAntragTask implements JavaDelegate {

    @Inject
    RentenantragService rentenantragService;

    @Inject
    RentenantragVariablesDelegate delegate;
}
