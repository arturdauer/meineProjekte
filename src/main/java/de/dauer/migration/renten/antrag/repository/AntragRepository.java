package de.dauer.migration.renten.antrag.repository;

import de.dauer.migration.renten.antrag.repository.entity.AntragEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

public interface AntragRepository extends JpaRepository<AntragEntity, Long> {

//    @Query("select r from AntragRepository r where r.vorgangId = :vorgangId")
    Optional<AntragEntity> findByVorgangId(String vorgangId);
}
