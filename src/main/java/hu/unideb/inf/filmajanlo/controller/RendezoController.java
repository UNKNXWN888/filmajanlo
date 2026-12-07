package hu.unideb.inf.filmajanlo.controller;

import hu.unideb.inf.filmajanlo.data.entity.Film;
import hu.unideb.inf.filmajanlo.data.entity.Rendezo;
import hu.unideb.inf.filmajanlo.data.repository.FilmRepository;
import hu.unideb.inf.filmajanlo.data.repository.RendezoRepository;
import hu.unideb.inf.filmajanlo.exception.UzletiSzabalyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rendezok")
@RequiredArgsConstructor
@Slf4j
public class RendezoController {

    private final RendezoRepository rendezoRepository;
    private final FilmRepository filmRepository;

    @GetMapping
    public List<Rendezo> getAll() {
        return rendezoRepository.findAll();
    }

    @PostMapping
    public Rendezo create(@RequestBody Rendezo rendezo, Authentication auth) {
        if (rendezo.getNev() == null || rendezo.getNev().isBlank()) {
            throw new UzletiSzabalyException(HttpStatus.BAD_REQUEST, "A rendező neve kötelező!");
        }
        rendezo.setId(null);
        rendezo.setLetrehozta(auth.getName());
        rendezo.setEllenorizve(auth.getName().equalsIgnoreCase("admin"));
        Rendezo mentett = rendezoRepository.save(rendezo);
        log.info("Uj rendezo letrehozva: id={}, nev='{}', letrehozta={}", mentett.getId(), mentett.getNev(), auth.getName());
        return mentett;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        if (!auth.getName().equalsIgnoreCase("admin")) {
            log.warn("Jogosulatlan rendezo torlesi kiserlet: id={}, felhasznalo={}", id, auth.getName());
            throw new UzletiSzabalyException(HttpStatus.FORBIDDEN, "Rendezőt csak admin törölhet!");
        }
        Rendezo r = rendezoRepository.findById(id)
                .orElseThrow(() -> new UzletiSzabalyException(HttpStatus.NOT_FOUND, "A rendező nem található."));
        List<Film> filmek = filmRepository.findByRendezoId(id);
        filmek.forEach(f -> f.setRendezo(null));
        filmRepository.saveAll(filmek);
        rendezoRepository.delete(r);
        log.info("Rendezo torolve: id={}, nev='{}'", id, r.getNev());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statisztika")
    public List<?> statisztika() {
        return rendezoRepository.findAll().stream().map(r -> {
            List<Film> filmek = filmRepository.findByRendezoId(r.getId());
            double atlag = filmek.stream()
                    .filter(f -> f.getErtekeles() != null)
                    .mapToDouble(Film::getErtekeles)
                    .average()
                    .orElse(0.0);
            return Map.<String, Object>of(
                    "nev", r.getNev(),
                    "mufaj", r.getMufaj() != null ? r.getMufaj() : "-",
                    "filmekDb", filmek.size(),
                    "atlag", Math.round(atlag * 10.0) / 10.0
            );
        }).toList();
    }
}