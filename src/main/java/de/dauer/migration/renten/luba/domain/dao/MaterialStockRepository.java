package de.dauer.migration.renten.luba.domain.dao;

import de.dauer.migration.renten.luba.domain.MaterialStockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialStockRepository
        extends JpaRepository<MaterialStockEntity, Long> {

    List<MaterialStockEntity> findByMaterial_Matnr(String matnr);

    List<MaterialStockEntity> findByWerks(String werks);

    Optional<MaterialStockEntity> findByMaterial_MatnrAndWerksAndLgort(
            String matnr,
            String werks,
            String lgort
    );
}
