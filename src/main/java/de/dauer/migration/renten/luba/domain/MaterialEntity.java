package de.dauer.migration.renten.luba.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "sap_materials")
public class MaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "material_id")
    private Long materialId;

    @Column(name = "matnr", nullable = false, unique = true, length = 40)
    private String matnr;

    @Column(name = "maktx", nullable = false)
    private String maktx;

    @Column(name = "mtart", nullable = false, length = 20)
    private String mtart;

    @Column(name = "matkl", length = 20)
    private String matkl;

    @Column(name = "meins", nullable = false, length = 10)
    private String meins;

    @Column(name = "brgew", precision = 15, scale = 3)
    private BigDecimal brgew;

    @Column(name = "ntgew", precision = 15, scale = 3)
    private BigDecimal ntgew;

    @Column(name = "gewei", length = 10)
    private String gewei;

    @Column(name = "ersda")
    private LocalDate ersda;

    @Column(name = "laeda")
    private LocalDate laeda;

    @Column(name = "lvorm")
    private Boolean lvorm = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(
            mappedBy = "material",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MaterialStockEntity> stocks = new ArrayList<>();

    public void addStock(MaterialStockEntity stock) {
        stocks.add(stock);
        stock.setMaterial(this);
    }

    public void removeStock(MaterialStockEntity stock) {
        stocks.remove(stock);
        stock.setMaterial(null);
    }
}

