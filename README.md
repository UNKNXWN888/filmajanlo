# Filmajánló – Katalógus és Ajánlórendszer

Rétegzett Spring Boot webalkalmazás személyre szabott filmajánlóval, szerveroldali korhatár-ellenőrzéssel, felhasználói értékelési rendszerrel és fájl alapú alkalmazásnaplózással.

## Főbb funkciók és üzleti szabályok

* **Hitelesítés és szerepkörök (`REQ-FA-02`):** Regisztráció születési dátummal és HTTP Basic hitelesítés BCrypt jelszótitkosítással. Az `admin` jóváhagyhatja és törölheti a feltöltéseket, a regisztrált felhasználók új filmeket vehetnek fel és módosíthatják a saját bejegyzéseiket.
* **Katalógus és értékelés (`REQ-FA-01`, `REQ-FA-03`):** Filmek és rendezők listázása, szűrése cím, műfaj és korhatár szerint, felhasználónként egyszeri értékelés (1–10 skálán) súlyozott átlagszámítással, valamint rendezői átlagstatisztikák.
* **18+ korhatár-ellenőrzés (`REQ-FA-04` / `BR-01`):** A `FilmService` a felhasználó születési dátuma alapján ellenőrzi az életkort; 18 év alatti felhasználó esetén a 18+ tartalmak elérését `HTTP 403 Forbidden` válasszal blokkolja és naplózza.
* **Személyre szabott filmajánló (`REQ-FA-05` / `BR-02`):** Életkorhoz igazított ajánlás műfaj és minimum értékelés szűrővel, szöveges indoklással.
* **Naplózás és dokumentáció (`REQ-FA-08`):** Eseménynaplózás a `logs/app.log` fájlba (`INFO` és `WARN` szintek), követelményspecifikáció (`docs/specifikacio.md`) és architekturális döntési napló (`docs/adr.md`).

## Technológiák

* **Backend:** Java 21, Spring Boot 3.5.6, Spring Web, Spring Security, Spring Data JPA, Lombok
* **Adatbázis:** H2 In-Memory Database
* **Frontend:** HTML5, CSS3, Vanilla JavaScript (Fetch API)
* **Tesztelés:** JUnit 5, Spring Boot Test

## Indítás és tesztfiókok

1. Indítsd el a `FilmajanloApplication` osztályt (vagy futtasd a `./mvnw spring-boot:run` parancsot).
2. Nyisd meg a böngészőben a `http://localhost:9090` címet.

* **Admin fiók (felnőtt):** `admin` / `admin123`
* **Kiskorú tesztfiók (16 éves, BR-01 teszteléshez):** `kiskoru` / `kiskoru123` 