package de.dauer.migration.renten.luba.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "sap_material_stock",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "unique_material_location",
                        columnNames = {
                                "matnr",
                                "werks",
                                "lgort"
                        }
                )
        }
)
public class MaterialStockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_id")
    private Long stockId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "matnr",
            referencedColumnName = "matnr",
            nullable = false
    )
    private MaterialEntity material;

    @Column(name = "werks", nullable = false, length = 10)
    private String werks;

    @Column(name = "lgort", nullable = false, length = 10)
    private String lgort;

    @Column(name = "labst", precision = 15, scale = 3)
    private BigDecimal labst = BigDecimal.ZERO;

    @Column(name = "insme", precision = 15, scale = 3)
    private BigDecimal insme = BigDecimal.ZERO;

    @Column(name = "speme", precision = 15, scale = 3)
    private BigDecimal speme = BigDecimal.ZERO;

    @Column(name = "meins", nullable = false, length = 10)
    private String meins;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}