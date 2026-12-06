package hu.unideb.inf.filmajanlo.configuration;

import hu.unideb.inf.filmajanlo.data.entity.Felhasznalo;
import hu.unideb.inf.filmajanlo.data.entity.Film;
import hu.unideb.inf.filmajanlo.data.entity.Rendezo;
import hu.unideb.inf.filmajanlo.data.repository.FelhasznaloRepository;
import hu.unideb.inf.filmajanlo.data.repository.FilmRepository;
import hu.unideb.inf.filmajanlo.data.repository.RendezoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final FelhasznaloRepository felhasznaloRepository;
    private final RendezoRepository rendezoRepository;
    private final FilmRepository filmRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (felhasznaloRepository.count() == 0) {
            felhasznaloRepository.save(new Felhasznalo(null, "admin", "admin@filmajanlo.hu",
                    passwordEncoder.encode("admin123"), LocalDate.of(1995, 5, 10)));
            felhasznaloRepository.save(new Felhasznalo(null, "kiskoru", "kiskoru@filmajanlo.hu",
                    passwordEncoder.encode("kiskoru123"), LocalDate.of(2010, 8, 20)));
            log.info("Alapertelmezett felhasznalok letrehozva (admin, kiskoru)");
        }

        if (rendezoRepository.count() == 0) {
            Rendezo nolan = rendezoRepository.save(new Rendezo(null, "Christopher Nolan", "Brit", "Sci-Fi, Thriller", true, "admin", null));
            Rendezo tarantino = rendezoRepository.save(new Rendezo(null, "Quentin Tarantino", "Amerikai", "Krimi, Akció", true, "admin", null));
            Rendezo villeneuve = rendezoRepository.save(new Rendezo(null, "Denis Villeneuve", "Kanadai", "Sci-Fi, Dráma", true, "admin", null));

            filmRepository.save(new Film(null, "Eredet (Inception)", "Sci-Fi, Thriller", 2010, 12, 9.2, 1, true, "admin",
                    "https://www.youtube.com/watch?v=YoHD9XEInc0",
                    "Dom Cobb profi tolvaj, aki az emberek álmaiba hatolva lopja el a legértékesebb titkokat.", nolan));

            filmRepository.save(new Film(null, "Csillagok között", "Sci-Fi, Dráma", 2014, 12, 9.5, 1, true, "admin",
                    "https://www.youtube.com/watch?v=zSWdZVtXT7E",
                    "Egy csapat kutató féreglyukon keresztül utazik az űrben az emberiség túléléséért.", nolan));

            filmRepository.save(new Film(null, "Ponyvaregény", "Krimi, Dráma", 1994, 18, 9.1, 1, true, "admin",
                    "https://www.youtube.com/watch?v=s7EdQ4FqbhY",
                    "Két bérgyilkos, egy bokszoló és egy gengszterfeleség összefonódó története Los Angelesben.", tarantino));

            filmRepository.save(new Film(null, "Dűne: Második rész", "Sci-Fi, Akció", 2024, 16, 8.9, 1, true, "admin",
                    "https://www.youtube.com/watch?v=Way9Dexny3w",
                    "Paul Atreides egyesíti erőit a fremenekkel, hogy bosszút álljon családja elpusztítóin.", villeneuve));

            log.info("Kezdo filmkatalogus adatok betoltve (3 rendezo, 4 film)");
        }
    }
}