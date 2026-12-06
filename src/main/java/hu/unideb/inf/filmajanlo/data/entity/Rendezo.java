package hu.unideb.inf.filmajanlo.data.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rendezo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nev;
    private String nemzetiseg;
    private String mufaj;
    private Boolean ellenorizve;
    private String letrehozta;

    @OneToMany(mappedBy = "rendezo")
    @JsonIgnore
    private List<Film> filmek;
}