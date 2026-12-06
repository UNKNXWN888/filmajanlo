package hu.unideb.inf.filmajanlo.data.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Film {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cim;
    private String mufaj;
    private Integer megjelenesiEv;
    private Integer korhatar;
    private Double ertekeles;
    private Integer ertekelesDb;
    private Boolean ellenorizve;
    private String letrehozta;
    private String trailerLink;

    @Column(length = 10000)
    private String leiras;

    @ManyToOne
    @JoinColumn(name = "rendezo_id")
    private Rendezo rendezo;
}