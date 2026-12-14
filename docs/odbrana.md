# Priprema za odbranu

## Uvod, pola minuta

Kancelarija traži zemljište za klijente. Analitičar zapiše šta klijent traži i predloži lokacije, a aplikacija za
svaku pokaže da li zadovoljava uslove. Kontrolor pregleda i odobri, ili vrati sa komentarom. Odobren predmet se
štampa kao izveštaj.

## Prikaz uživo, pet minuta

Pre odbrane: `docker compose down -v`, pa `docker compose up --build -d`.

1. Prijava kao `analiticar`, predmet **Skladišna hala**. Četiri lokacije: dve zadovoljavaju, jednoj se ne zna
   pristup, jedna je 40.000 EUR preko granice.
2. **Pošalji na pregled.** Dugmad za izmenu nestaju.
3. **Lokacije → Severna industrijska zona**, cena sa 285.000 na 310.000. U predmetu i dalje piše 285.000.
4. Odjava, prijava kao `kontrolor`. **Vrati na doradu** bez komentara: server odbija. Sa komentarom prolazi, i sada
   Severna zona ne zadovoljava, jer se opet čita trenutna cena.
5. Predmet **Distributivni centar**: **Odobri**, pa **Štampaj izveštaj**.
6. Prijava kao `analiticar2`, adresa `/predmeti/1/izmena`, **Sačuvaj**: „Predmet vodi drugi analitičar.” Skriveno
   dugme nije zaštita, odlučuje server.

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
7. Hibernate šalje `UPDATE` i `INSERT`, a uz predmet proverava verziju.
8. Predmet se pretvara u `CaseFileResponse`, a ishodi se tada računaju. Vue dobija ceo predmet i osvežava stranu.

## Pitanja po temama ispita

**1. Arhitektura.** Monolit: jedan backend sa slojevima. Dovoljan je za jedan tim i jednu bazu, a transakcija preko
više tabela je jednostavna. Interfejs se crta u pregledaču (client side rendering). MVC: model su entiteti, kontroleri
primaju zahteve, a umesto pogleda vraća se JSON koji prikazuje Vue.

**2. API.** Adresa je imenica, a HTTP metoda radnja: `GET /api/locations`, `PUT /api/locations/1`. Promene stanja su
`POST` na podadresu, na primer `/approve`, jer nisu obična izmena polja i imaju svoja pravila.

**3. Mikroservisi.** Nema ih. Prvi kandidat za izdvajanje je već izdvojen: prijava je u Keycloak-u. Sledeći bi bio
katalog lokacija, ali bi tada prepisivanje podataka išlo preko mreže umesto u jednoj transakciji.

**4. Monitoring, gateway.** Monitoringa nema, samo log kontejnera (`docker compose logs backend`). nginx je ulaz za
interfejs i API, što je mali deo uloge API gateway-a.

**5. Spring Boot.** Starteri podešavaju Tomcat, JPA i Flyway prema `application.yml`. Dependency injection: servis u
konstruktoru traži repozitorijume, a Spring ih pravi i prosleđuje. Zato nigde nema `new CaseFileService(…)`.

**6. REST i HTTP.** Kodovi u aplikaciji: 200, 201 posle dodavanja, 204 posle brisanja, 400 za loš unos, 401 bez
prijave, 403 bez prava, 404 ako ne postoji, 409 za pogrešno stanje ili istovremenu izmenu. Unos proveravaju anotacije u
`dto` (`@NotBlank`, `@Positive`) uz `@Valid`, a greške u JSON pretvara `ErrorHandler`.

**7. JWT i Spring Security.** Token ima zaglavlje, podatke i potpis. Keycloak ga potpisuje privatnim ključem, a backend
potpis proverava javnim, pa ne mora da pita Keycloak pri svakom zahtevu. Token traje nekoliko minuta;
`updateToken(30)` ga obnavlja refresh tokenom kad ističe. Uloge su u `realm_access.roles`. PKCE štiti prijavu, jer
aplikacija u pregledaču ne može da čuva tajnu.

**8. Docker.** Četiri kontejnera: `database`, `keycloak`, `backend`, `frontend`. Nalaze se po imenu servisa, pa backend
bazu zove `database:5432`. Dockerfile ima dve faze: prva gradi, a u drugu ide samo rezultat. Podaci su u volumenu i
ostaju posle `docker compose down`. Kontejner deli jezgro sa domaćinom, a virtuelna mašina ima svoje.

**9. SPA.** Učita se jednom, a posle se menjaju samo podaci. Mana je što server ne zna za putanje kao `/predmeti/1`,
pa nginx za njih vraća `index.html`.

**10. Vue.** `ref` čuva stanje, `computed` se sam preračuna, `onMounted` učitava podatke. Komponenta podatke dobija kroz
`props`, a događaj javlja sa `emit`: `ReviewForm` ne zove server, nego javlja `approve`. Posebnog skladišta stanja
(Pinia) nema, jer svaki ekran učitava svoje podatke.

## Zašto je tako urađeno

- **Zašto se podaci prepisuju?** Da kontrolor odobri isto ono što je pregledao. Bez toga bi izmena cene tiho promenila
  i odobren izveštaj.
- **Zašto se ishod ne čuva u bazi?** Računa se iz podataka koji su već tu, pa ne može da zastari.
- **Zašto postoji „Nepoznato”?** Ako se cena ne zna, odgovor „zadovoljava” bi bio izmišljen. Nepoznat podatak nikad ne
  prolazi.
- **Šta rešava `@Version`?** Dvoje otvori istu lokaciju i oboje sačuvaju. Bez verzije bi drugi pregazio prvog; ovako
  dobija 409 i poruku da osveži stranu.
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
- Interfejs je za računar, od 1024 px naviše.
- Karta traži internet, jer su podloge sa OpenStreetMap-a.
- Baza i Keycloak rade sa razvojnim lozinkama i bez HTTPS-a, pa ovo nije podešavanje za javni server.
- Testova za kontrolere i bazu nema; proveravaju se prolaskom kroz aplikaciju.
- Ime i izgled su sa sajta parcelis.rs, mog zasebnog projekta. Kod ove aplikacije je napisan posebno.
