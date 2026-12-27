package de.dauer.migration.renten.antrag.controller;

import de.dauer.migration.renten.antrag.business.model.PersoneninformationDTO;
import de.dauer.migration.renten.antrag.business.model.RentenantragDTO;
import de.dauer.migration.renten.antrag.controller.model.Prozessinformation;
import de.dauer.migration.renten.antrag.controller.model.Rentenantrag;
import de.dauer.migration.renten.antrag.controller.model.RentenantragErgebnis;
import de.dauer.migration.renten.antrag.model.Anrede;
import de.dauer.migration.renten.antrag.process.StarterRentenantrag;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/antrag")
@Tag(name = "Migration", description = "API für Migration")
public class MigrationController {

    private static final Logger LOGGER = LoggerFactory.getLogger(MigrationController.class);

    @Inject
    private StarterRentenantrag starterRentenantrag;

    @PostMapping("/id")
    public ResponseEntity<RentenantragErgebnis> bearbeiteAntrag(final @Valid @RequestBody Rentenantrag rentenantrag) {
        RentenantragDTO rentenantragDTO = RentenantragDTO.builder()
                .businesspartnerId(rentenantrag.businesspartnerId())
                .person(PersoneninformationDTO.builder()
                        .anrede(Anrede.valueOf(rentenantrag.person().anrede().name()))
                        .build())
                .build();
        final String pid = starterRentenantrag.strateRentenantrag(rentenantragDTO);
        var ergebnis = RentenantragErgebnis.builder().prozessinformation(Prozessinformation.builder().processInstanceId(pid).build()).build();

        return ResponseEntity.accepted().body(ergebnis);
    }

    @GetMapping("/id")
    public ResponseEntity<RentenantragErgebnis> get() {
        var ergebnis = RentenantragErgebnis.builder().prozessinformation(Prozessinformation.builder().processInstanceId("pid").build()).build();
        return ResponseEntity.accepted().body(ergebnis);
    }
}
