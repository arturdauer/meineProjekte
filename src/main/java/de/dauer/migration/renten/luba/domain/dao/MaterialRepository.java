package de.dauer.migration.renten.luba.domain.dao;

import de.dauer.migration.renten.luba.domain.MaterialEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<MaterialEntity, Long> {

    Optional<MaterialEntity> findByMatnr(String matnr);

    Optional<MaterialEntity> findByMaterialId(Integer materialId);

    boolean existsByMatnr(String matnr);
}
