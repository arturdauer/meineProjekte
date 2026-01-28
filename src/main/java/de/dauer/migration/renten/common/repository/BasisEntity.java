package de.dauer.migration.renten.common.repository;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

/**
 * Basis-Entity, von dem alle anderen Datenbank-Entities erben. Definiert die mandatorischen Felder für alle
 * Datenbank-Entitäten.
 */
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@MappedSuperclass
public abstract class BasisEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -7551179302010533062L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;
}
