# Parcelis RPS

Projekat iz predmeta Razvoj poslovnih sistema. Aplikacija za kancelariju koja klijentima traži zemljište:
analitičar otvara predmet, zadaje uslove klijenta i dodaje lokacije, a kontrolor predmet odobrava ili vraća na doradu.

Vue 3 → Spring Boot (REST, JPA) → PostgreSQL. Prijava ide preko Keycloak-a, a sve se pokreće Docker Compose-om.

## Pokretanje

Potreban je samo Docker.

```powershell
docker compose up --build
```

Aplikacija je na <http://localhost:5173>. Prvo pokretanje traje nekoliko minuta, jer se preuzimaju slike.

| Korisničko ime i lozinka | Ko je | Uloga |
|---|---|---|
| `analiticar` | Ana Petrović | analitičar, vodi oba demo predmeta |
| `analiticar2` | Jovan Nikolić | analitičar, tuđi predmet može samo da gleda |
| `kontrolor` | Marko Ilić | kontrolor |

Nalozi i podaci su izmišljeni i služe samo za rad na ovom računaru. Vraćanje na početne podatke:

```powershell
docker compose down -v
```

Testovi:

```powershell
docker run --rm -v "${PWD}/backend:/app" -w /app maven:3.9.11-eclipse-temurin-21 mvn -q test
```

## Tok predmeta

```
            pošalji na pregled              odobri
U pripremi ───────────────────► Na pregledu ───────► Odobren
    ▲                                │
    └────────────────────────────────┘
               vrati na doradu
```

- Predmet menja samo analitičar koji ga je otvorio, i samo dok je u pripremi.
- Pri slanju se površina, cena i pristup svake lokacije prepisuju u predmet. Kasnija izmena lokacije zato ne
  menja ono što kontrolor gleda i odobrava.
- Vraćanje traži komentar i briše prepisane podatke, pa analitičar opet radi sa trenutnim.

## Rečnik

Ista engleska reč stoji u tabeli, klasi, adresi i interfejsu.

| Na ekranu | U kodu | Šta je |
|---|---|---|
| Predmet | `CaseFile` | Zahtev jednog klijenta. Nije `Case` jer je `case` rezervisana reč u Javi. |
| Lokacija | `Location` | Zemljište koje može da se ponudi. |
| Lokacija u predmetu | `Candidate` | Veza predmeta i lokacije, sa prepisanim podacima. |
| Tok predmeta | `StatusChange` | Ko je i kada poslao, vratio ili odobrio predmet. |
| Ishod | `Outcome` | Zadovoljava, ne zadovoljava, nepoznato. |
| Analitičar, kontrolor | `analyst`, `reviewer` | Uloge u Keycloak-u. |

## Gde je šta

```
backend/src/main/java/rs/parcelis
  controller   REST adrese, bez logike
  service      pravila: ko sme, u kom stanju, šta se menja; ovde su transakcije
  repository   upiti ka bazi (Spring Data)
  model        entiteti, stanja i OutcomeCalculator
  dto          šta API prima i šta vraća
  security     uloge po adresama i čitanje korisnika iz tokena
backend/src/main/resources/db/migration
  V1           tabele
  V2           demo podaci
frontend/src
  views        pet ekrana
  components   delovi ekrana
  api.js       jedino mesto koje zove backend
  auth.js      prijava i token
keycloak       uloge, demo nalozi i izgled prijave
compose.yml    baza, Keycloak, backend, frontend
```

Metode se isto zovu u `api.js`, kontroleru i servisu: `caseFileApi.sendToReview` → `CaseFileController.sendToReview` →
`CaseFileService.sendToReview`.

Priprema za odbranu: [docs/odbrana.md](docs/odbrana.md).
