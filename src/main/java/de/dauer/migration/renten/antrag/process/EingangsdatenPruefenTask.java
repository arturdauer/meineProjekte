package de.dauer.migration.renten.antrag.process;

import de.dauer.migration.renten.antrag.business.model.RentenantragDTO;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.springframework.stereotype.Component;

@Component
class EingangsdatenPruefenTask extends AbstractAntragTask {

    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        RentenantragDTO rentenantragDTO = delegate.getEingansdatanAntrag();

        final Long id = rentenantragService.legeAntragAn(rentenantragDTO);

        System.out.println("Datenbank Id = " + id);
    }
}
