package hu.unideb.inf.filmajanlo.controller;

import hu.unideb.inf.filmajanlo.data.entity.Film;
import hu.unideb.inf.filmajanlo.service.FilmService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/filmek")
@RequiredArgsConstructor
public class FilmController {

    private final FilmService filmService;

    @GetMapping
    public List<Film> getAll(
            @RequestParam(required = false) String kereses,
            @RequestParam(required = false) String mufaj,
            @RequestParam(required = false) Integer maxKorhatar) {
        return filmService.listazFilmek(kereses, mufaj, maxKorhatar);
    }

    @GetMapping("/{id}")
    public Film getById(@PathVariable Long id, Authentication auth) {
        return filmService.getFilmReszletek(id, auth.getName());
    }

    @PostMapping
    public Film create(@RequestBody Map<String, Object> body, Authentication auth) {
        return filmService.letrehozFilm(body, auth.getName());
    }

    @PutMapping("/{id}")
    public Film update(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        return filmService.modositFilm(id, body, auth.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        filmService.torolFilm(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/ellenorzes")
    public Film approve(@PathVariable Long id, Authentication auth) {
        return filmService.jovahagyFilm(id, auth.getName());
    }

    @PostMapping("/{id}/ertekeles")
    public Film rate(@PathVariable Long id, @RequestBody Map<String, Integer> body, Authentication auth) {
        int pontszam = body.getOrDefault("pontszam", 0);
        return filmService.szavaz(id, pontszam, auth.getName());
    }

    @GetMapping("/ajanlas")
    public Map<String, Object> recommend(
            @RequestParam(required = false) String mufaj,
            @RequestParam(required = false) Double minErtekeles,
            Authentication auth) {
        return filmService.ajanlas(mufaj, minErtekeles, auth.getName());
    }
}