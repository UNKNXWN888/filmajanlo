package hu.unideb.inf.filmajanlo.data.repository;

import hu.unideb.inf.filmajanlo.data.entity.Felhasznalo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FelhasznaloRepository extends JpaRepository<Felhasznalo, Long> {
    Optional<Felhasznalo> findByFelhasznalonevIgnoreCase(String felhasznalonev);
    Optional<Felhasznalo> findByEmailIgnoreCase(String email);
    boolean existsByFelhasznalonevIgnoreCase(String felhasznalonev);
    boolean existsByEmailIgnoreCase(String email);
}