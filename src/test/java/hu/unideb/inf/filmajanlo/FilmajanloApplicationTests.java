package hu.unideb.inf.filmajanlo;

import hu.unideb.inf.filmajanlo.exception.UzletiSzabalyException;
import hu.unideb.inf.filmajanlo.service.FilmService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FilmajanloApplicationTests {

    @Autowired
    private FilmService filmService;

    @Test
    void contextLoads() {
    }

    @Test
    void br01KorhatarEllenorzesKiskoruElutasitasa() {
        var filmek = filmService.listazFilmek("Ponyvaregény", null, null);
        assertFalse(filmek.isEmpty());
        Long ponyvaregenyId = filmek.get(0).getId();

        assertThrows(UzletiSzabalyException.class, () -> {
            filmService.getFilmReszletek(ponyvaregenyId, "kiskoru");
        });
    }

    @Test
    void br01KorhatarEllenorzesFelnottEngedelyezese() {
        var filmek = filmService.listazFilmek("Ponyvaregény", null, null);
        assertFalse(filmek.isEmpty());
        Long ponyvaregenyId = filmek.get(0).getId();

        var film = filmService.getFilmReszletek(ponyvaregenyId, "admin");
        assertEquals("Ponyvaregény", film.getCim());
    }

    @Test
    void br02FilmAjanloIndoklassal() {
        var eredmeny = filmService.ajanlas("Sci-Fi", 8.0, "kiskoru");
        assertNotNull(eredmeny.get("film"));
        assertTrue(eredmeny.get("indoklas").toString().contains("Ajánlás indoka"));
    }

    @Test
    void szavazasEsSulyozottAtlagFrissitese() {
        var ujFilm = filmService.letrehozFilm(Map.of(
                "cim", "Teszt Film",
                "mufaj", "Dráma",
                "megjelenesiEv", 2024,
                "korhatar", 12,
                "ertekeles", 8.0
        ), "admin");

        var frissitett = filmService.szavaz(ujFilm.getId(), 10, "kiskoru");
        assertEquals(9.0, frissitett.getErtekeles());
        assertEquals(2, frissitett.getErtekelesDb());
    }
}