# Követelményspecifikáció – Filmajánló webalkalmazás

## 1. Érintettek és rendszerhatár
- **Néző (Felhasználó):** Filmek keresése/szűrése, saját értékelés rögzítése, személyre szabott ajánlás kérése.
- **Adminisztrátor:** Filmek és rendezők karbantartása, új feltöltések ellenőrzése.
- **Üzemeltető / Fejlesztő:** Alkalmazásnaplók (`logs/app.log`), jogosultsági események és hibák nyomon követése.
- **Rendszerhatár:** A rendszeren belül működik a webes felület, a REST API, az üzleti szabály-ellenőrzés, a H2 adatbázis és a fájl alapú naplózó. Külső elem a felhasználó böngészője.

## 2. Üzleti szabályok
- **BR-01 (Korhatár-szabály):** A `18+` korhatár-besorolású filmek részletes adatlapja és értékelése kizárólag bejelentkezett, 18. életévét betöltött felhasználó számára engedélyezett. Az ellenőrzést a szerveroldali Service réteg végzi minden kérésnél.
- **BR-02 (Ajánlási szabály):** Az ajánlómodul szűri a korhatárnak megfelelő filmeket, majd műfaj és minimum értékelés alapján ajánl, szöveges indoklással együtt.

## 3. Követelménylista és MoSCoW rangsorolás (MVP)
| Azonosító | Típus | Követelmény | Prioritás |
| :--- | :--- | :--- | :--- |
| REQ-FA-01 | Funkcionális | A felhasználó cím, műfaj és korhatár szerint listázhatja a filmeket és rendezőket. | Must have |
| REQ-FA-02 | Funkcionális | A felhasználó regisztrálhat (születési dátummal) és bejelentkezhet. | Must have |
| REQ-FA-03 | Funkcionális | A bejelentkezett felhasználó 1–10 skálán értékelheti a filmeket (filmenként egyszer), és szerkesztheti saját feltöltéseit. | Must have |
| REQ-FA-04 | Üzleti szabály | A backend elutasítja a `18+` filmek adatlapjának lekérését és értékelését 18 év alatti felhasználó esetén (BR-01). | Must have |
| REQ-FA-05 | Funkcionális | A rendszer műfaj és minimum értékelés alapján véletlen filmet ajánl szöveges indoklással (BR-02). | Must have |
| REQ-FA-06 | Funkcionális | Az adminisztrátor ellenőrzöttnek jelölheti a filmeket és módosíthat/törölhet bármely rekordot. | Should have |
| REQ-FA-07 | Minőségi | 1 000 film és 20 párhuzamos lekérdezés mellett a válaszidők 95%-a 500 ms alatt marad. | Must have |
| REQ-FA-08 | Megkötés | A rendszer strukturáltan naplózza (`INFO`, `WARN`, `ERROR`) az üzleti eseményeket és elutasításokat jelszavak rögzítése nélkül. | Must have |

## 4. Elfogadási feltételek (Given–When–Then)
- **TC-04a (Sikeres 18+ hozzáférés):** Adott egy 21 éves bejelentkezett felhasználó és egy `18+` film. Amikor lekéri a film részleteit, akkor a backend `200 OK` válasszal visszaadja az adatokat és `INFO` szinten naplózza.
- **TC-04b (Elutasított 18+ hozzáférés):** Adott egy 17 éves bejelentkezett felhasználó. Amikor közvetlen API-hívással kéri le vagy értékeli a `18+` filmet, akkor a backend `403 Forbidden` válasszal elutasítja és `WARN` szinten naplózza a kísérletet.

## 5. Nyomon követhetőségi mátrix
| Követelmény | Implementáció (Osztály / Metódus) | Teszteset |
| :--- | :--- | :--- |
| REQ-FA-01 | `FilmController`, `FilmService` | `TC-01` |
| REQ-FA-02 | `AuthController`, `SecurityConfig` | `TC-02` |
| REQ-FA-03 | `FilmService.szavaz()` | `TC-03` |
| REQ-FA-04 | `FilmService.ellenorizKorhatar()` | `TC-04a`, `TC-04b` |
| REQ-FA-05 | `FilmService.ajanlas()` | `TC-05` |
| REQ-FA-08 | `application.properties`, `@Slf4j` | `TC-08` |