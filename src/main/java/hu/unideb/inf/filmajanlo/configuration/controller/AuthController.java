package hu.unideb.inf.filmajanlo.controller;

import hu.unideb.inf.filmajanlo.data.entity.Felhasznalo;
import hu.unideb.inf.filmajanlo.data.repository.FelhasznaloRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final FelhasznaloRepository felhasznaloRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        Felhasznalo f = felhasznaloRepository.findByFelhasznalonevIgnoreCase(authentication.getName())
                .orElseThrow();
        int eletkor = Period.between(f.getSzuletesiDatum(), LocalDate.now()).getYears();
        log.info("Sikeres munkamenet-ellenorzes: felhasznalo={}, eletkor={}", f.getFelhasznalonev(), eletkor);

        return ResponseEntity.ok(Map.of(
                "felhasznalonev", f.getFelhasznalonev(),
                "email", f.getEmail() != null ? f.getEmail() : "",
                "eletkor", eletkor,
                "admin", f.getFelhasznalonev().equalsIgnoreCase("admin")
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String felhasznalonev = body.getOrDefault("felhasznalonev", "").trim();
        String email = body.getOrDefault("email", "").trim();
        String jelszo = body.getOrDefault("jelszo", "");
        String szulDatumStr = body.getOrDefault("szuletesiDatum", "");

        if (felhasznalonev.length() < 3 || jelszo.length() < 5 || szulDatumStr.isBlank()) {
            log.warn("Hianyos vagy ervenytelen regisztracios kiserlet: felhasznalonev={}", felhasznalonev);
            return ResponseEntity.badRequest().body(Map.of("hiba", "A felhasználónév (min. 3), jelszó (min. 5) és születési dátum kötelező!"));
        }
        if (felhasznaloRepository.existsByFelhasznalonevIgnoreCase(felhasznalonev)) {
            log.warn("Foglalt felhasznalonevvel torteno regisztracio: {}", felhasznalonev);
            return ResponseEntity.badRequest().body(Map.of("hiba", "Ez a felhasználónév már foglalt!"));
        }
        if (!email.isBlank() && felhasznaloRepository.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.badRequest().body(Map.of("hiba", "Ez az e-mail cím már regisztrálva van!"));
        }

        LocalDate szuletesiDatum = LocalDate.parse(szulDatumStr);
        Felhasznalo uj = new Felhasznalo(null, felhasznalonev, email.isBlank() ? null : email,
                passwordEncoder.encode(jelszo), szuletesiDatum);
        felhasznaloRepository.save(uj);

        log.info("Uj felhasznalo regisztralt: felhasznalonev={}, szuletesiDatum={}", felhasznalonev, szuletesiDatum);
        return ResponseEntity.ok(Map.of("uzenet", "Sikeres regisztráció! Most már bejelentkezhetsz."));
    }
}