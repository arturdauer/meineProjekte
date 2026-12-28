package de.dauer.migration.renten.luba;

import de.dauer.migration.generated.model.Material;
import de.dauer.migration.renten.luba.domain.MaterialEntity;
import de.dauer.migration.renten.luba.domain.dao.MaterialRepository;
import de.dauer.migration.renten.luba.mapper.MaterialMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import org.apache.ibatis.annotations.Param;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
@RequestMapping("/sap")
@Tag(name = "Migration", description = "API für Migration")
public class sapController {

    private static final String USER = "Artur";
    private static final String PW = "TeSt";

    @Inject
    MaterialRepository materialRepository;

    @Inject
    MaterialMapper mapper;

    @GetMapping("/material/{id}")
    public ResponseEntity<?> getMaterial(@PathVariable Integer id,
                                         @RequestHeader HttpHeaders headers) {
                return ResponseEntity.accepted().body("DU HAST EE GESCHAFFT CI CD zu bauen");
//
//
//        String authorization = headers.getFirst("Authorization");
//        if (authorization == null || authorization.isBlank()) {
//            return ResponseEntity.status(487).body("Credentianals Incorrect");
//        }
//
//        if (!isCallAllowed(authorization)) {
//            return ResponseEntity.status(487).body("Credentianals Incorrect");
//        }
//
//        MaterialEntity material = materialRepository.findByMaterialId(id).get();
//        final Material materialRes = mapper.toDto(material);
//        return ResponseEntity.accepted().body(materialRes);
    }

    boolean isCallAllowed(String authorization) {
        String base64Credentials = authorization.substring("Basic ".length());

        byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);

        String credentials = new String(decodedBytes, StandardCharsets.UTF_8);

        String[] values = credentials.split(":", 2);

        String username = values[0];
        String password = values[1];

        return USER.equalsIgnoreCase(username) && PW.equalsIgnoreCase(password);
    }
}
