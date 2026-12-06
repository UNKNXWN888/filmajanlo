package hu.unideb.inf.filmajanlo.data.repository;

import hu.unideb.inf.filmajanlo.data.entity.Film;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FilmRepository extends JpaRepository<Film, Long> {
    List<Film> findByRendezoId(Long rendezoId);
    boolean existsByCimIgnoreCaseAndRendezoId(String cim, Long rendezoId);
}