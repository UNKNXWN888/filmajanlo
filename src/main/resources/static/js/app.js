let authHeader = sessionStorage.getItem("authHeader") || "";
let currentUser = null;
let isRegisterMode = false;

const authSection = document.getElementById("auth-section");
const appSection = document.getElementById("app-section");
const alertBox = document.getElementById("global-alert");

function showAlert(message, isError = false) {
    alertBox.textContent = message;
    alertBox.className = isError ? "alert alert-error" : "alert alert-success";
    alertBox.classList.remove("hidden");
    setTimeout(() => alertBox.classList.add("hidden"), 6000);
}

async function apiFetch(url, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(authHeader ? { "Authorization": authHeader } : {}),
        ...(options.headers || {})
    };
    return fetch(url, { ...options, headers });
}

document.getElementById("auth-toggle-btn").addEventListener("click", () => {
    isRegisterMode = !isRegisterMode;
    document.getElementById("auth-error").textContent = "";
    document.getElementById("auth-success").textContent = "";
    document.getElementById("register-fields").classList.toggle("hidden", !isRegisterMode);
    document.getElementById("birthdate").required = isRegisterMode;
    document.getElementById("auth-title").textContent = isRegisterMode ? "Regisztráció" : "Filmajánló";
    document.getElementById("auth-submit-btn").textContent = isRegisterMode ? "Fiók létrehozása" : "Bejelentkezés";
    document.getElementById("auth-switch-text").textContent = isRegisterMode ? "Van már fiókod?" : "Nincs még fiókod?";
    document.getElementById("auth-toggle-btn").textContent = isRegisterMode ? "Bejelentkezés" : "Regisztráció";
});

document.getElementById("auth-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const errEl = document.getElementById("auth-error");
    const okEl = document.getElementById("auth-success");
    errEl.textContent = "";
    okEl.textContent = "";

    const felhasznalonev = document.getElementById("username").value.trim();
    const jelszo = document.getElementById("password").value;

    if (isRegisterMode) {
        const email = document.getElementById("email").value.trim();
        const szuletesiDatum = document.getElementById("birthdate").value;
        const res = await fetch("/api/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ felhasznalonev, email, jelszo, szuletesiDatum })
        });
        const data = await res.json();
        if (!res.ok) {
            errEl.textContent = data.hiba || "Sikertelen regisztráció.";
            return;
        }
        okEl.textContent = data.uzenet;
        document.getElementById("auth-toggle-btn").click();
        return;
    }

    authHeader = "Basic " + btoa(felhasznalonev + ":" + jelszo);
    const res = await apiFetch("/api/auth/me");
    if (!res.ok) {
        authHeader = "";
        errEl.textContent = "Hibás felhasználónév vagy jelszó!";
        return;
    }
    sessionStorage.setItem("authHeader", authHeader);
    await initApp();
});

document.getElementById("logout-btn").addEventListener("click", () => {
    authHeader = "";
    currentUser = null;
    sessionStorage.removeItem("authHeader");
    appSection.classList.add("hidden");
    authSection.classList.remove("hidden");
});

async function initApp() {
    if (!authHeader) return;
    const res = await apiFetch("/api/auth/me");
    if (!res.ok) {
        sessionStorage.removeItem("authHeader");
        authHeader = "";
        return;
    }
    currentUser = await res.json();
    document.getElementById("user-badge").textContent =
        `${currentUser.felhasznalonev} (${currentUser.eletkor} éves${currentUser.admin ? " – ADMIN" : ""})`;
    authSection.classList.add("hidden");
    appSection.classList.remove("hidden");
    await loadMovies();
    await loadStats();
}

async function loadMovies() {
    const kereses = document.getElementById("filter-search").value;
    const mufaj = document.getElementById("filter-genre").value;
    const maxKorhatar = document.getElementById("filter-age").value;

    const params = new URLSearchParams();
    if (kereses) params.append("kereses", kereses);
    if (mufaj) params.append("mufaj", mufaj);
    if (maxKorhatar) params.append("maxKorhatar", maxKorhatar);

    const res = await apiFetch(`/api/filmek?${params.toString()}`);
    const movies = await res.json();
    const tbody = document.getElementById("movies-tbody");
    tbody.innerHTML = "";

    movies.forEach(m => {
        const ageClass = m.korhatar >= 18 ? "badge-age badge-18" : "badge-age";
        const statusHtml = m.ellenorizve
            ? '<span class="badge-ok">Ellenőrzött</span>'
            : '<span class="badge-wait">Jóváhagyásra vár</span>';

        let adminBtns = "";
        if (currentUser && currentUser.admin) {
            if (!m.ellenorizve) {
                adminBtns += `<button class="btn btn-small btn-approve" onclick="approveMovie(${m.id})">Jóváhagy</button>`;
            }
            adminBtns += `<button class="btn btn-small btn-danger" onclick="deleteMovie(${m.id})">Töröl</button>`;
        }

        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td><strong>${m.cim}</strong> (${m.megjelenesiEv || "-"})</td>
            <td>${m.rendezo ? m.rendezo.nev : "-"}</td>
            <td>${m.mufaj || "-"}</td>
            <td><span class="${ageClass}">${m.korhatar}+</span></td>
            <td>${m.ertekeles}/10 (${m.ertekelesDb || 0})</td>
            <td>${statusHtml}</td>
            <td>
                <button class="btn btn-small btn-secondary" onclick="openDetails(${m.id})">Adatlap</button>
                ${adminBtns}
            </td>
        `;
        tbody.appendChild(tr);
    });
}

async function openDetails(id) {
    const res = await apiFetch(`/api/filmek/${id}`);
    const data = await res.json();
    if (!res.ok) {
        showAlert(data.hiba || "Hozzáférés megtagadva!", true);
        return;
    }
    const detailDiv = document.getElementById("movie-detail");
    detailDiv.innerHTML = `
        <h3>${data.cim} (${data.megjelenesiEv || "-"})</h3>
        <p class="muted">Rendező: ${data.rendezo ? data.rendezo.nev : "-"} | Műfaj: ${data.mufaj} | Korhatár: ${data.korhatar}+</p>
        <p style="margin-bottom: 0.75rem;">${data.leiras || "Nincs leírás."}</p>
        ${data.trailerLink ? `<p><a href="${data.trailerLink}" target="_blank" style="color:#fb7185;">Előzetes megnyitása</a></p>` : ""}
        <div class="rate-row">
            <select id="rate-value">
                <option value="10">10 / 10</option>
                <option value="9">9 / 10</option>
                <option value="8" selected>8 / 10</option>
                <option value="7">7 / 10</option>
                <option value="6">6 / 10</option>
                <option value="5">5 / 10</option>
            </select>
            <button class="btn btn-primary" onclick="rateMovie(${data.id})">Értékelés küldése</button>
        </div>
    `;
}

async function rateMovie(id) {
    const pontszam = parseInt(document.getElementById("rate-value").value, 10);
    const res = await apiFetch(`/api/filmek/${id}/ertekeles`, {
        method: "POST",
        body: JSON.stringify({ pontszam })
    });
    const data = await res.json();
    if (!res.ok) {
        showAlert(data.hiba || "Hiba az értékelésnél.", true);
        return;
    }
    showAlert("Értékelés sikeresen rögzítve!");
    await loadMovies();
    await loadStats();
}

async function approveMovie(id) {
    const res = await apiFetch(`/api/filmek/${id}/ellenorzes`, { method: "PUT" });
    if (res.ok) {
        showAlert("Film jóváhagyva!");
        await loadMovies();
    }
}

async function deleteMovie(id) {
    if (!confirm("Biztosan törlöd a filmet?")) return;
    const res = await apiFetch(`/api/filmek/${id}`, { method: "DELETE" });
    if (res.ok) {
        showAlert("Film törölve.");
        await loadMovies();
        await loadStats();
    }
}

document.getElementById("movie-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const body = {
        cim: document.getElementById("movie-title").value,
        ujRendezoNev: document.getElementById("movie-director").value,
        mufaj: document.getElementById("movie-genre").value,
        megjelenesiEv: document.getElementById("movie-year").value,
        korhatar: document.getElementById("movie-age").value,
        trailerLink: document.getElementById("movie-trailer").value,
        leiras: document.getElementById("movie-desc").value
    };
    const res = await apiFetch("/api/filmek", {
        method: "POST",
        body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) {
        showAlert(data.hiba || "Hiba a mentéskor.", true);
        return;
    }
    e.target.reset();
    showAlert("Új film sikeresen mentve!");
    await loadMovies();
    await loadStats();
});

document.getElementById("rec-btn").addEventListener("click", async () => {
    const mufaj = document.getElementById("rec-genre").value;
    const minErtekeles = document.getElementById("rec-rating").value;
    const params = new URLSearchParams();
    if (mufaj) params.append("mufaj", mufaj);
    if (minErtekeles) params.append("minErtekeles", minErtekeles);

    const res = await apiFetch(`/api/filmek/ajanlas?${params.toString()}`);
    const data = await res.json();
    const box = document.getElementById("rec-result");
    box.classList.remove("hidden");

    if (!res.ok) {
        box.innerHTML = `<span class="msg-error">${data.hiba}</span>`;
        return;
    }
    box.innerHTML = `<strong>Ajánlott film: ${data.film.cim}</strong> (${data.film.megjelenesiEv || "-"})<br><small>${data.indoklas}</small>`;
});

async function loadStats() {
    const res = await apiFetch("/api/rendezok/statisztika");
    const stats = await res.json();
    const tbody = document.getElementById("stats-tbody");
    tbody.innerHTML = "";
    stats.forEach(s => {
        const tr = document.createElement("tr");
        tr.innerHTML = `<td>${s.nev}</td><td>${s.filmekDb} db</td><td>${s.atlag}/10</td>`;
        tbody.appendChild(tr);
    });
}

document.getElementById("filter-search").addEventListener("input", loadMovies);
document.getElementById("filter-genre").addEventListener("change", loadMovies);
document.getElementById("filter-age").addEventListener("change", loadMovies);

initApp();