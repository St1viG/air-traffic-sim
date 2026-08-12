# Postavka projektnog zadatka

**za školsku 2024/2025. godinu**

> Univerzitet u Beogradu
> Elektrotehnički fakultet
> Katedra za Računarsku tehniku i informatiku
>
> *13S112OO2 / 13E112OO2 — Objektno orijentisano programiranje 2*

> [!NOTE]
> Ovo je latinična transliteracija originalne ćirilične postavke.
> Izvorni dokument: [`OOP2_2025_projekat.pdf`](./OOP2_2025_projekat.pdf)

---

## Cilj projekta

Cilj projekta je izrada aplikacije za simulaciju avionskog saobraćaja korišćenjem programskog jezika *Java* i grafičkog korisničkog interfejsa (*GUI*), uz primenu principa objektno orijentisanog programiranja. Poseban akcenat stavlja se na pravilan dizajn softverske arhitekture, modularnost i jasnu podelu odgovornosti između *modela*, *logike* i *prikaza*. Kroz razvoj aplikacije korisnik demonstrira razumevanje ključnih OOP koncepata, kao i sposobnost organizovanja kompleksnog sistema na način koji je jasan, održiv i proširiv.

Kod mora biti uredan, čitljiv, dosledan i propraćen komentarima. Pored logičke tačnosti, pažnja se posvećuje i interakciji sa korisnikom, koji kroz jednostavan i intuitivan interfejs upravlja aplikacijom i prima jasne povratne informacije u slučaju grešaka ili neispravnog unosa.

Projekat je podeljen u tri razvojne faze: *A*, *B* i *C*, pri čemu svaka sledeća nadograđuje funkcionalnosti prethodne.

---

## Faza A – Unos i prikaz podataka

U ovoj fazi implementira se osnovna funkcionalnost aplikacije, gde korisnik unosi podatke o aerodromima i letovima putem grafičkog interfejsa. Za svaki aerodrom unosi se naziv, jedinstveni troslovni kod (samo velika slova) i njegove koordinate u dvodimenzionalnom prostoru, gde je koordinatni sistem Dekartov, a opseg vrednosti za obe ose (x i y) je od -90 do 90.

Za svaki let se unosi informacija o početnom i krajnjem aerodromu, kao i vreme poletanja (izraženo u satima i minutima) i trajanje leta u minutima. Po unosu podaci se tabelarno prikazuju unutar aplikacije.

Omogućeno je i čuvanje i učitavanje podataka u/iz fajla u CSV formatu, pri čemu aplikacija mora obrađivati potencijalne greške prilikom otvaranja, čitanja ili parsiranja fajla. Ukoliko dođe do greške (npr. fajl ne postoji, ima pogrešan format ili se ne može pročitati), korisniku mora biti prikazana jasna poruka koja opisuje problem i daje korisne smernice za njegovo rešavanje (npr. „Fajl ne sadrži očekivane kolone. Proverite format ili unesite novi fajl."). Slično važi i za validaciju unosa podataka: ako korisnik unese neispravne koordinate, duplikat koda aerodroma ili pogrešan format vremena, sistem mora pružiti preciznu i korisnu povratnu informaciju, a ne samo generičku grešku.

Ova faza postavlja osnovni model podataka koji će se kasnije koristiti i vizuelno prikazivati u narednim fazama.

Takođe, u ovoj fazi je neophodno obezbediti i da se program automatski završava nakon isteka 60 sekundi od poslednje akcije korisnika. U poslednjih 5 sekundi pre zatvaranja prozora pojavljuje se dijalog u kome se korisnik obaveštava koliko mu je sekundi ostalo i daje mu se mogućnost da potvrdi da želi da nastavi da radi u programu.

---

## Faza B – Vizuelizacija mape aerodroma

Ova faza proširuje sistem omogućavanjem prikaza vizuelne mape aerodroma. Svaki aerodrom se na ekranu prikazuje kao sivi kvadrat, pozicioniran prema njegovim koordinatama na mapi. Pored svakog kvadrata ispisuje se i trocifreni kod aerodroma radi lakše identifikacije.

Korisnik može kliknuti mišem na određeni aerodrom, čime se on selektuje i počinje da treperi crvenom bojom, kako bi se vizuelno izdvojio od ostalih. Ovo zahteva praćenje događaja miša i osvežavanje prikaza selektovanog aerodroma u definisanim vremenskim intervalima. Ponovnim klikom na trenutno označeni aerodrom poništava se njegova selekcija. Računanje vremena od poslednje akcije korisnika se pauzira dok je neki aerodrom označen.

Sistem omogućava filtriranje prikazanih aerodroma. Svaki aerodrom se nalazi u listi (npr. sa strane prozora), gde su prikazani osnovni podaci o njemu (naziv, kod, koordinate), uz *Checkbox* koji određuje da li je aerodrom trenutno prikazan na mapi. Ovaj sistem omogućava korisniku potpunu kontrolu nad tim koji objekti su prisutni u vizuelnom prikazu, što može biti korisno u slučaju većeg broja aerodroma.

I u ovoj fazi, sve eventualne greške u interakciji moraju biti uhvaćene i prikazane korisniku u vidu informativnih poruka koje pomažu razumevanju problema.

---

## Faza C – Simulacija letenja

Ova faza uvodi dinamičku simulaciju letova između aerodroma. Simulacija počinje od vremena 00:00 i odvija se tako da jedna sekunda realnog vremena odgovara deset minuta simuliranog vremena.

Za svaki aerodrom važi pravilo da na svakih deset minuta može poleteti najviše jedan avion. Ukoliko više letova planira poletanje u isto vreme sa istog aerodroma, oni ne mogu poleteti istovremeno – ostali moraju čekati redom dok se ne oslobodi naredni desetominutni termin. Time se uvodi redosled čekanja i dodatna realističnost u simulaciju.

Avioni se na mapi prikazuju kao plavi krugovi, koji se kreću pravolinijski između početnog i krajnjeg aerodroma. Pretpostavlja se da se svi avioni kreću konstantnom brzinom, te se pozicija svakog aviona na mapi ažurira na svakih 200 milisekundi u skladu sa proteklim vremenom simulacije. Simulacija se može pokrenuti, privremeno zaustaviti (pauzirati), kao i resetovati na početno stanje.

U toku simulacije, svi potencijalni problemi moraju biti obuhvaćeni mehanizmima za hvatanje grešaka, uz informativne poruke koje korisniku jasno objašnjavaju uzrok problema i sugerišu kako da ga reši. Računanje vremena od poslednje akcije korisnika se pauzira za vreme simulacije.

Ova faza zahteva korišćenje tajmera, niti i pažljivo upravljanje vremenom i resursima. Prikaz animacije mora biti tečan i precizno sinhronizovan.

---

## Tehnički akcenat

Kroz sve tri faze, od suštinskog značaja je poštovanje principa objektno orijentisanog dizajna. Kod mora biti organizovan po slojevima: deo za model podataka, logiku sistema, grafički prikaz, i pomoćne funkcije kao što su rad sa fajlovima, konverzije i tajmeri. Svi delovi sistema moraju biti međusobno jasno razgraničeni, sa minimalnim međuzavisnostima.

Poseban naglasak stavlja se na obradu grešaka: sve greške, bilo prilikom unosa podataka, rada sa fajlovima ili tokom simulacije, moraju biti obuhvaćene kroz kontrolu izuzetaka i prikazane korisniku u jasnoj, preciznoj i korisnoj formi. Cilj je da korisnik uvek razume šta je pošlo naopako i kako može da nastavi rad bez potrebe za restartovanjem programa.

---

## Bodovanje

Projekat se ocenjuje po fazama, pri čemu se za implementaciju funkcionalnosti faze *A* može dobiti do **30 poena**, faze *B* do **50 poena**, a faze *C* do **65 poena**, što znači da je za maksimalan broj poena neophodno uspešno implementirati sve zahteve iz sve tri faze. Poeni se ne sabiraju, već se računa **najviši postignuti nivo**. Poene za određeni nivo nije moguće dobiti ukoliko prethodni nivo nije u potpunosti ispravno realizovan. Primera radi, nije moguće implementirati samo aerodrome na nivou *A*, bez letova i ostalih funkcionalnosti, i zatim prikaz mape aerodroma u nivou *B*. U ovom slučaju bi se ignorisali implementirani delovi nivoa *B*, jer nivo *A* nije završen.

| Faza | Opis | Maks. poena |
| :---: | --- | :---: |
| **A** | Unos i prikaz podataka | 30 |
| **B** | Vizuelizacija mape aerodroma | 50 |
| **C** | Simulacija letenja | 65 |

> [!WARNING]
> Poeni se **ne sabiraju** — računa se najviši u potpunosti završen nivo.
