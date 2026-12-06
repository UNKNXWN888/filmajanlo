# Architekturális Döntési Rekordok (ADR)

## ADR-001: Rétegzett moduláris monolit architektúra alkalmazása
- **Helyzet:** Rövid fejlesztési időkeret mellett biztosítani kell az üzleti szabályok (BR-01 korhatár-ellenőrzés) elkülönítését és tesztelhetőségét.
- **Lehetőségek:** (A) Közvetlen Controller–Repository hívások, (B) Rétegzett `Controller → Service → Repository` felépítés külön `GlobalExceptionHandler` kivételkezeléssel.
- **Döntés:** A (B) opció mellett döntöttünk Java 21 + Spring Boot 3.5.6 + H2 alapokon.
- **Következmények:** (+) Az üzleti logika és a jogosultság-ellenőrzés egységtesztelhető és nem kerülhető meg közvetlen API-hívással. (–) Több osztály és kivételtípus karbantartása szükséges.

## ADR-002: Strukturált fájl alapú alkalmazásnaplózás (SLF4J + Logback)
- **Helyzet:** A rendszer működése és a biztonsági/üzleti szabályok érvényesítése utólagosan is ellenőrizhető és auditálható kell legyen.
- **Döntés:** Minden üzleti műveletet (regisztráció, belépés, szavazás, ajánlás) `INFO`, a szabályszegéseket (18+ korhatár-átlépés, duplikált szavazat) `WARN`, a váratlan hibákat `ERROR` szinten írjuk a `logs/app.log` fájlba érzékeny adatok (jelszavak) kizárásával.