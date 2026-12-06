package hu.unideb.inf.filmajanlo.data.repository;

import hu.unideb.inf.filmajanlo.data.entity.Rendezo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RendezoRepository extends JpaRepository<Rendezo, Long> {
    Optional<Rendezo> findByNevIgnoreCase(String nev);
}