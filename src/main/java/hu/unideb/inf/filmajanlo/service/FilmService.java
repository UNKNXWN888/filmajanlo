package hu.unideb.inf.filmajanlo.service;

import hu.unideb.inf.filmajanlo.data.entity.Felhasznalo;
import hu.unideb.inf.filmajanlo.data.entity.Film;
import hu.unideb.inf.filmajanlo.data.entity.Rendezo;
import hu.unideb.inf.filmajanlo.data.entity.Szavazat;
import hu.unideb.inf.filmajanlo.data.repository.FelhasznaloRepository;
import hu.unideb.inf.filmajanlo.data.repository.FilmRepository;
import hu.unideb.inf.filmajanlo.data.repository.RendezoRepository;
import hu.unideb.inf.filmajanlo.data.repository.SzavazatRepository;
import hu.unideb.inf.filmajanlo.exception.UzletiSzabalyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class FilmService {

    private final FilmRepository filmRepository;
    private final RendezoRepository rendezoRepository;
    private final FelhasznaloRepository felhasznaloRepository;
    private final SzavazatRepository szavazatRepository;
    private final Random random = new Random();

    public List<Film> listazFilmek(String kereses, String mufaj, Integer maxKorhatar) {
        log.info("Filmek listazasa szurokkel: kereses='{}', mufaj='{}', maxKorhatar={}", kereses, mufaj, maxKorhatar);
        return filmRepository.findAll().stream()
                .filter(f -> kereses == null || kereses.isBlank()
                        || f.getCim().toLowerCase().contains(kereses.trim().toLowerCase()))
                .filter(f -> mufaj == null || mufaj.isBlank() || mufaj.equalsIgnoreCase("Mindegy")
                        || (f.getMufaj() != null && f.getMufaj().toLowerCase().contains(mufaj.trim().toLowerCase())))
                .filter(f -> maxKorhatar == null || f.getKorhatar() == null || f.getKorhatar() <= maxKorhatar)
                .toList();
    }

    public Film getFilmReszletek(Long id, String felhasznalonev) {
        Film film = filmRepository.findById(id)
                .orElseThrow(() -> new UzletiSzabalyException(HttpStatus.NOT_FOUND, "A keresett film nem található."));

        ellenorizKorhatar(film, felhasznalonev);
        log.info("Film adatlap megnyitva: filmId={}, cim='{}', felhasznalo={}", id, film.getCim(), felhasznalonev);
        return film;
    }

    public void ellenorizKorhatar(Film film, String felhasznalonev) {
        if (film.getKorhatar() != null && film.getKorhatar() >= 18) {
            Felhasznalo felhasznalo = felhasznaloRepository.findByFelhasznalonevIgnoreCase(felhasznalonev)
                    .orElseThrow(() -> new UzletiSzabalyException(HttpStatus.UNAUTHORIZED, "Bejelentkezés szükséges!"));

            int eletkor = Period.between(felhasznalo.getSzuletesiDatum(), LocalDate.now()).getYears();
            if (eletkor < 18) {
                log.warn("BR-01 KORHATAR ELUTASITAS: felhasznalo='{}' (eletkor={}) megprobalta elerni a 18+ filmet: '{}' (id={})",
                        felhasznalonev, eletkor, film.getCim(), film.getId());
                throw new UzletiSzabalyException(HttpStatus.FORBIDDEN,
                        "Hozzáférés megtagadva (BR-01): A '" + film.getCim() + "' 18+ korhatáros film csak 18 éven felülieknek érhető el!");
            }
        }
    }

    public Film letrehozFilm(Map<String, Object> body, String felhasznalonev) {
        String cim = body.get("cim") != null ? body.get("cim").toString().trim() : "";
        if (cim.isEmpty()) {
            throw new UzletiSzabalyException(HttpStatus.BAD_REQUEST, "A film címe kötelező!");
        }

        Rendezo rendezo = feloldRendezo(body, felhasznalonev);
        if (rendezo != null && filmRepository.existsByCimIgnoreCaseAndRendezoId(cim, rendezo.getId())) {
            log.warn("Duplikalt film felveteli kiserlet: cim='{}', felhasznalo={}", cim, felhasznalonev);
            throw new UzletiSzabalyException(HttpStatus.BAD_REQUEST, "Ez a film már szerepel ennél a rendezőnél!");
        }

        Film film = new Film();
        film.setCim(cim);
        film.setMufaj(body.get("mufaj") != null && !body.get("mufaj").toString().isBlank()
                ? body.get("mufaj").toString().trim() : "-");
        if (body.get("megjelenesiEv") != null && !body.get("megjelenesiEv").toString().isBlank()) {
            film.setMegjelenesiEv(Integer.parseInt(body.get("megjelenesiEv").toString()));
        }
        film.setKorhatar(body.get("korhatar") != null && !body.get("korhatar").toString().isBlank()
                ? Integer.parseInt(body.get("korhatar").toString()) : 12);
        double kezdoErtekeles = body.get("ertekeles") != null && !body.get("ertekeles").toString().isBlank()
                ? Double.parseDouble(body.get("ertekeles").toString()) : 8.0;
        film.setErtekeles(kezdoErtekeles);
        film.setErtekelesDb(1);
        film.setEllenorizve(felhasznalonev.equalsIgnoreCase("admin"));
        film.setLetrehozta(felhasznalonev);
        film.setTrailerLink(body.get("trailerLink") != null ? body.get("trailerLink").toString().trim() : "");
        film.setLeiras(body.get("leiras") != null ? body.get("leiras").toString().trim() : "");
        film.setRendezo(rendezo);

        Film mentett = filmRepository.save(film);
        log.info("Uj film letrehozva: id={}, cim='{}', korhatar={}, letrehozta={}",
                mentett.getId(), mentett.getCim(), mentett.getKorhatar(), felhasznalonev);
        return mentett;
    }

    public Film modositFilm(Long id, Map<String, Object> body, String felhasznalonev) {
        Film film = filmRepository.findById(id)
                .orElseThrow(() -> new UzletiSzabalyException(HttpStatus.NOT_FOUND, "A film nem található."));

        boolean isAdmin = felhasznalonev.equalsIgnoreCase("admin");
        boolean isSajat = film.getLetrehozta() != null && film.getLetrehozta().equalsIgnoreCase(felhasznalonev);
        if (!isAdmin && !isSajat) {
            log.warn("Jogosulatlan filmmodositasi kiserlet: filmId={}, felhasznalo={}", id, felhasznalonev);
            throw new UzletiSzabalyException(HttpStatus.FORBIDDEN, "Csak a saját feltöltéseidet vagy adminként módosíthatsz!");
        }

        if (body.get("cim") != null && !body.get("cim").toString().isBlank()) {
            film.setCim(body.get("cim").toString().trim());
        }
        if (body.get("mufaj") != null) {
            film.setMufaj(body.get("mufaj").toString().trim());
        }
        if (body.get("megjelenesiEv") != null && !body.get("megjelenesiEv").toString().isBlank()) {
            film.setMegjelenesiEv(Integer.parseInt(body.get("megjelenesiEv").toString()));
        }
        if (body.get("korhatar") != null && !body.get("korhatar").toString().isBlank()) {
            film.setKorhatar(Integer.parseInt(body.get("korhatar").toString()));
        }
        if (body.get("trailerLink") != null) {
            film.setTrailerLink(body.get("trailerLink").toString().trim());
        }
        if (body.get("leiras") != null) {
            film.setLeiras(body.get("leiras").toString().trim());
        }
        Rendezo rendezo = feloldRendezo(body, felhasznalonev);
        if (rendezo != null) {
            film.setRendezo(rendezo);
        }

        Film frissitett = filmRepository.save(film);
        log.info("Film modositva: id={}, cim='{}', modositotta={}", id, frissitett.getCim(), felhasznalonev);
        return frissitett;
    }

    public void torolFilm(Long id, String felhasznalonev) {
        if (!felhasznalonev.equalsIgnoreCase("admin")) {
            log.warn("Nem admin torlesi kiserlet: filmId={}, felhasznalo={}", id, felhasznalonev);
            throw new UzletiSzabalyException(HttpStatus.FORBIDDEN, "Filmet csak adminisztrátor törölhet!");
        }
        Film film = filmRepository.findById(id)
                .orElseThrow(() -> new UzletiSzabalyException(HttpStatus.NOT_FOUND, "A film nem található."));

        szavazatRepository.deleteAll(szavazatRepository.findByFilmId(id));
        filmRepository.delete(film);
        log.info("Film torolve admin altal: id={}, cim='{}'", id, film.getCim());
    }

    public Film jovahagyFilm(Long id, String felhasznalonev) {
        if (!felhasznalonev.equalsIgnoreCase("admin")) {
            throw new UzletiSzabalyException(HttpStatus.FORBIDDEN, "Csak admin hagyhat jóvá filmet!");
        }
        Film film = filmRepository.findById(id)
                .orElseThrow(() -> new UzletiSzabalyException(HttpStatus.NOT_FOUND, "A film nem található."));
        film.setEllenorizve(true);
        log.info("Film jovahagyva admin altal: id={}, cim='{}'", id, film.getCim());
        return filmRepository.save(film);
    }

    public Film szavaz(Long filmId, int pontszam, String felhasznalonev) {
        if (pontszam < 1 || pontszam > 10) {
            throw new UzletiSzabalyException(HttpStatus.BAD_REQUEST, "Az értékelésnek 1 és 10 közé kell esnie!");
        }
        Film film = filmRepository.findById(filmId)
                .orElseThrow(() -> new UzletiSzabalyException(HttpStatus.NOT_FOUND, "A film nem található."));

        ellenorizKorhatar(film, felhasznalonev);

        Felhasznalo felhasznalo = felhasznaloRepository.findByFelhasznalonevIgnoreCase(felhasznalonev).orElseThrow();
        if (szavazatRepository.existsByFelhasznaloAndFilm(felhasznalo, film)) {
            log.warn("Duplikalt szavazasi kiserlet: felhasznalo={}, filmId={}", felhasznalonev, filmId);
            throw new UzletiSzabalyException(HttpStatus.BAD_REQUEST, "Erre a filmre már szavaztál!");
        }

        szavazatRepository.save(new Szavazat(null, pontszam, felhasznalo, film));

        int regiDb = film.getErtekelesDb() != null ? film.getErtekelesDb() : 0;
        double regiAtlag = film.getErtekeles() != null ? film.getErtekeles() : 0.0;
        double ujAtlag = Math.round(((regiAtlag * regiDb + pontszam) / (regiDb + 1)) * 10.0) / 10.0;

        film.setErtekeles(ujAtlag);
        film.setErtekelesDb(regiDb + 1);
        Film mentett = filmRepository.save(film);

        log.info("Uj ertekeles rogzitve: filmId={}, pontszam={}, ujAtlag={}, felhasznalo={}",
                filmId, pontszam, ujAtlag, felhasznalonev);
        return mentett;
    }

    public Map<String, Object> ajanlas(String mufaj, Double minErtekeles, String felhasznalonev) {
        Felhasznalo felhasznalo = felhasznaloRepository.findByFelhasznalonevIgnoreCase(felhasznalonev).orElseThrow();
        int eletkor = Period.between(felhasznalo.getSzuletesiDatum(), LocalDate.now()).getYears();

        List<Film> jeloltek = filmRepository.findAll().stream()
                .filter(f -> f.getKorhatar() == null || f.getKorhatar() <= eletkor)
                .filter(f -> mufaj == null || mufaj.isBlank() || mufaj.equalsIgnoreCase("Mindegy")
                        || (f.getMufaj() != null && f.getMufaj().toLowerCase().contains(mufaj.trim().toLowerCase())))
                .filter(f -> minErtekeles == null
                        || (f.getErtekeles() != null && f.getErtekeles() >= minErtekeles))
                .toList();

        if (jeloltek.isEmpty()) {
            log.info("Filmajanlas sikertelen (nincs talalat): felhasznalo={}, eletkor={}, mufaj='{}', minErtekeles={}",
                    felhasznalonev, eletkor, mufaj, minErtekeles);
            throw new UzletiSzabalyException(HttpStatus.NOT_FOUND, "Nincs a feltételeknek és életkorodnak megfelelő film!");
        }

        Film valasztott = jeloltek.get(random.nextInt(jeloltek.size()));
        String indoklas = String.format("Ajánlás indoka: '%s' műfaj egyezik, értékelése %.1f/10, és megfelel a korhatár-besorolásnak (%d+).",
                valasztott.getMufaj(), valasztott.getErtekeles(), valasztott.getKorhatar());

        log.info("Sikeres filmajanlas: felhasznalo={}, ajanlottFilm='{}' (id={}), szurtTalalatokDb={}",
                felhasznalonev, valasztott.getCim(), valasztott.getId(), jeloltek.size());

        return Map.of(
                "film", valasztott,
                "indoklas", indoklas
        );
    }

    private Rendezo feloldRendezo(Map<String, Object> body, String felhasznalonev) {
        if (body.get("rendezoId") != null && !body.get("rendezoId").toString().isBlank()) {
            Long rId = Long.parseLong(body.get("rendezoId").toString());
            return rendezoRepository.findById(rId).orElse(null);
        }
        if (body.get("ujRendezoNev") != null && !body.get("ujRendezoNev").toString().isBlank()) {
            String nev = body.get("ujRendezoNev").toString().trim();
            return rendezoRepository.findByNevIgnoreCase(nev)
                    .orElseGet(() -> rendezoRepository.save(
                            new Rendezo(null, nev, "-", "-", false, felhasznalonev, null)));
        }
        return null;
    }
}