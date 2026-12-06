package hu.unideb.inf.filmajanlo.data.repository;

import hu.unideb.inf.filmajanlo.data.entity.Felhasznalo;
import hu.unideb.inf.filmajanlo.data.entity.Film;
import hu.unideb.inf.filmajanlo.data.entity.Szavazat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SzavazatRepository extends JpaRepository<Szavazat, Long> {
    boolean existsByFelhasznaloAndFilm(Felhasznalo felhasznalo, Film film);
    List<Szavazat> findByFelhasznalo(Felhasznalo felhasznalo);
    List<Szavazat> findByFilmId(Long filmId);
}