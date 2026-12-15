# Priprema za odbranu

## Uvod, pola minuta

Klijent traži halu: najmanje 5.000 m², najviše 300.000 EUR i prilaz za kamione. Analitičar to zapiše kao predmet i
doda lokacije koje kancelarija ima, a aplikacija za svaku kaže da li zadovoljava. Pre nego što se klijentu pošalje,
kontrolor pregleda i odobri, ili vrati sa komentarom. Odobren predmet se štampa kao izveštaj.

## Prikaz uživo, pet minuta

Pre odbrane: `docker compose down -v`, pa `docker compose up --build -d`.

1. Prijava kao `analiticar`. **Lokacije**: karta i spisak, to je ponuda kancelarije.
2. **Predmeti → Skladišna hala**. Gore su uslovi klijenta, ispod četiri lokacije: dve zadovoljavaju, jednoj se ne
   zna pristup, a jedna je 40.000 EUR preko granice. Ishod se ne čuva, računa se pri svakom čitanju.
3. **Pošalji na pregled.** Dugmad za izmenu nestaju.
4. **Lokacije → Severna industrijska zona**, cena sa 285.000 na 310.000. U predmetu i dalje piše 285.000.
5. Odjava, prijava kao `kontrolor`. **Vrati na doradu** bez komentara: server odbija. Sa komentarom prolazi, i sada
   Severna zona ne zadovoljava, jer se opet čita trenutna cena.
6. Predmet **Distributivni centar**: **Odobri**, pa **Štampaj izveštaj**.
7. Prijava kao `analiticar2`, adresa `/predmeti/1/izmena`, **Sačuvaj**: „Predmet vodi drugi analitičar.” Skriveno
   dugme nije zaštita, odlučuje server.

Ako ostane vremena, u alatima pregledača (F12 → Network) pokazati zahtev sa zaglavljem `Authorization: Bearer …` i
odgovor u JSON-u: to je ceo put od klika do baze iz sledećeg odeljka.

## Jedan klik kroz sve slojeve

Dugme „Pošalji na pregled”:

1. `CaseFileDetails.vue` zove `caseFileApi.sendToReview(id)`.
2. `api.js` uzima token od `auth.js` i šalje `POST /api/case-files/1/send-to-review` sa zaglavljem
   `Authorization: Bearer …`.
3. nginx sve što počinje sa `/api/` prosleđuje backendu.
4. `SecurityConfig` proverava potpis tokena i ulogu `analyst`. Bez tokena je odgovor 401, sa pogrešnom ulogom 403.
5. `CaseFileController.sendToReview` čita korisnika iz tokena i zove servis.
6. `CaseFileService.sendToReview` proverava da je predmet njegov, u pripremi i da ima bar jednu lokaciju. Zatim
   prepisuje podatke o lokacijama i menja stanje. Sve je jedna transakcija: ili prođe celo, ili ništa.
7. Hibernate šalje `UPDATE` i `INSERT`.
8. Predmet se pretvara u `CaseFileResponse`, a ishodi se tada računaju. Vue dobija ceo predmet i osvežava stranu.

## Pitanja po temama ispita

**1. Arhitektura.** Monolit: jedan backend sa slojevima. Dovoljan je za jedan tim i jednu bazu, a transakcija preko
više tabela je jednostavna. Interfejs se crta u pregledaču (client side rendering). MVC: model su entiteti, kontroleri
primaju zahteve, a umesto pogleda vraća se JSON koji prikazuje Vue.

**2. API.** Adresa je imenica, a HTTP metoda radnja: `GET /api/locations`, `PUT /api/locations/1`. Promene stanja su
`POST` na podadresu, na primer `/approve`, jer nisu obična izmena polja i imaju svoja pravila. Ovde je REST sa JSON-om; SOAP bi tražio XML poruke i WSDL
opis servisa, što za pregledač i Vue nema smisla.

**3. Mikroservisi.** Nema ih. Prvi kandidat za izdvajanje je već izdvojen: prijava je u Keycloak-u. Sledeći bi bio
katalog lokacija, ali bi tada prepisivanje podataka išlo preko mreže umesto u jednoj transakciji.

**4. Monitoring, gateway.** Monitoringa nema, samo log kontejnera (`docker compose logs backend`). nginx je ulaz za
interfejs i API, što je mali deo uloge API gateway-a.

**5. Spring Boot.** Starteri podešavaju Tomcat, JPA i Flyway prema `application.properties`. Dependency injection: servis
repozitorijume označi sa `@Autowired`, a Spring ih pravi i dodeljuje. Zato nigde nema `new CaseFileService(…)`.

**6. REST i HTTP.** Kodovi u aplikaciji: 200, 201 posle dodavanja, 204 posle brisanja, 400 za loš unos, 401 bez
prijave, 403 bez prava, 404 ako ne postoji, 409 za pogrešno stanje. Unos proveravaju anotacije u
`dtos` (`@NotBlank`, `@Positive`) uz `@Valid`, a greške u JSON pretvara `ErrorHandler`.
Parametri: `id` i `locationId` stižu u putanji (`@PathVariable`), a podaci forme u telu (`@RequestBody`). Parametre u
upitu (`?tekst=…`, `@RequestParam`) aplikacija ne koristi, jer nema pretrage.

**7. JWT i Spring Security.** Token ima zaglavlje, podatke i potpis. Keycloak ga potpisuje privatnim ključem, a backend
potpis proverava javnim, pa ne mora da pita Keycloak pri svakom zahtevu. Token traje nekoliko minuta;
`updateToken(30)` ga obnavlja refresh tokenom kad ističe. Uloge su u `realm_access.roles`. PKCE štiti prijavu, jer
aplikacija u pregledaču ne može da čuva tajnu.

**8. Docker.** Četiri kontejnera: `database`, `keycloak`, `backend`, `frontend`. Nalaze se po imenu servisa, pa backend
bazu zove `database:5432`. Dockerfile ima dve faze: prva gradi, a u drugu ide samo rezultat. Podaci su u volumenu i
ostaju posle `docker compose down`. Kontejner deli jezgro sa domaćinom, a virtuelna mašina ima svoje.

**9. SPA.** Učita se jednom, a posle se menjaju samo podaci. Mana je što server ne zna za putanje kao `/predmeti/1`,
pa nginx za njih vraća `index.html`.

**10. Vue.** `data` čuva stanje, `computed` se sam preračuna, `mounted` učitava podatke, a `methods` su radnje. Komponenta podatke dobija kroz
`props`, a događaj javlja sa `emit`: `ReviewForm` ne zove server, nego javlja `approve`. Posebnog skladišta stanja
(Pinia) nema, jer svaki ekran učitava svoje podatke. Šablon (`<template>`) Vue prevodi u funkciju koja pravi
virtuelni DOM; kad se `data` promeni, poredi novi i stari i u pravi DOM upisuje samo razliku. Izgled je Bootstrap,
samo klase (`table`, `btn`, `form-control`), bez sopstvenog CSS-a.

## Zašto je tako urađeno

- **Zašto se podaci prepisuju?** Da kontrolor odobri isto ono što je pregledao. Bez toga bi izmena cene tiho promenila
  i odobren izveštaj.
- **Zašto se ishod ne čuva u bazi?** Računa se iz podataka koji su već tu, pa ne može da zastari.
- **Zašto postoji „Nepoznato”?** Ako se cena ne zna, odgovor „zadovoljava” bi bio izmišljen. Nepoznat podatak nikad ne
  prolazi.
- **Zašto je provera vlasništva u servisu?** `SecurityConfig` zna samo ulogu i adresu. Čiji je predmet vidi se tek kad
  se učita iz baze.
- **Zašto DTO, a ne entitet?** API ne zavisi od tabela, a korisnik ne može da pošalje polje koje ne sme da menja, kao
  što je stanje.
- **Zašto korisnika nema u bazi?** Nalozi i lozinke su posao Keycloak-a. Predmet čuva samo korisničko ime i ime.

## Testovi

- `OutcomeCalculatorTest`: granice uslova, nepoznat podatak, jedan neispunjen uslov obara celu lokaciju.
- `CandidateTest`: posle slanja izmena lokacije ne utiče na predmet, a posle vraćanja utiče.

## Ograničenja

- Naziv lokacije se ne prepisuje, pa se preimenovanje vidi i u odobrenom predmetu.
- Nema straničenja ni pretrage; spiskovi su namenjeni desetinama redova.
- Nema zaštite od istovremene izmene: ako dvoje otvore istu formu, važi ono što je sačuvano poslednje.
- Karta traži internet, jer su podloge sa OpenStreetMap-a.
- Baza i Keycloak rade sa razvojnim lozinkama i bez HTTPS-a, pa ovo nije podešavanje za javni server.
- Testova za kontrolere i bazu nema; proveravaju se prolaskom kroz aplikaciju.
- Ime je sa sajta parcelis.rs, mog zasebnog projekta. Kod ove aplikacije je napisan posebno.
