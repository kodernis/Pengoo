# Pengoo

Desktopová aplikácia na učenie angličtiny pre slovensky a ukrajinsky hovoriacich používateľov.
Projekt na predmet PAZ1c (UPJŠ Košice).

**Autori:** Maksym Sahun ([maksis-sk](https://github.com/maksis-sk)), Dmytro Sydorenko ([kodernis](https://github.com/kodernis))

## Funkcie

- registrácia a prihlásenie (heslá sú uložené ako BCrypt hash)
- témy → lekcie → učebné materiály (slová a vety s prekladom, transkripciou, obrázkom a zvukom)
- test k lekcii so 4 typmi cvičení:
  - **Choice** – výber správneho prekladu (aj opačným smerom)
  - **Sentence** – doplnenie chýbajúceho slova do vety
  - **Audio** – výber správnej zvukovej nahrávky k slovu
  - **Matching** – priradenie 4 anglických slov k prekladom
- opakovanie nesprávnych odpovedí na konci testu
- výsledky: štatistika, história testov s filtrom podľa témy, progres tém a lekcií
- profil: zmena mena, e-mailu, hesla, jazyka aplikácie a témy
- jazyk aplikácie: slovenčina / ukrajinčina (pred prihlásením podľa jazyka systému)
- svetlá a tmavá téma
- admin panel (CRUD): používatelia, témy, lekcie, materiály, preklady
- klient–server: JavaFX aplikácia komunikuje s databázou cez REST server (Spring Boot), prístup je chránený prihlásením (HTTP Basic, Spring Security)

## Technológie

| Čo | Knižnica |
|---|---|
| Jazyk | Java 21 |
| GUI | [JavaFX 21](https://openjfx.io) + FXML, ikony [Ikonli](https://kordamp.org/ikonli/) |
| Databáza | [PostgreSQL 16](https://www.postgresql.org) v Dockeri |
| REST server | [Spring Boot](https://spring.io/projects/spring-boot) (Spring Web, [Spring Security](https://spring.io/projects/spring-security)) |
| REST klient | `java.net.http.HttpClient` z JDK |
| Prístup k DB | [Spring JDBC](https://docs.spring.io/spring-framework/reference/data-access/jdbc.html) (JdbcTemplate), pool [HikariCP](https://github.com/brettwooldridge/HikariCP) |
| Heslá | BCrypt zo [Spring Security Crypto](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html) |
| JSON (možnosti otázok) | [Jackson](https://github.com/FasterXML/jackson) |
| Gettery/settery | [Lombok](https://projectlombok.org) |
| Testy | [JUnit 5](https://junit.org/junit5/) + [Testcontainers](https://testcontainers.com) |
| Zvuky v demo dátach | vygenerované syntézou reči [flite](http://www.festvox.org/flite/) |

## Požiadavky

- **JDK 21** (s novšou verziou nefunguje Lombok)
- **Docker** (Docker Desktop na Windows / macOS)
- **Maven** – stačí ten zabudovaný v IntelliJ IDEA

## Spustenie

### 1. Databáza

Z priečinka projektu:

```
docker compose up -d
```

Vytvorí sa kontajner `pengoo-postgres` (databáza, používateľ aj heslo: `pengoo`, port `5432`).
Pri prvom spustení sa automaticky vykoná `init.sql` – vytvoria sa tabuľky a jazyky.

### 2. Testovacie dáta

Tri témy (Jedlo, Zvieratá, Farby), každá s jednou lekciou, slovami, vetami, prekladmi a zvukmi
(`demo_fix_sentences.sql` mení vety tak, aby do medzery v cvičení Sentence sedelo iba jedno slovo):

```
docker cp demo_data.sql pengoo-postgres:/demo_data.sql
docker exec pengoo-postgres psql -U pengoo -d pengoo -f /demo_data.sql

docker cp demo_audio.sql pengoo-postgres:/demo_audio.sql
docker exec pengoo-postgres psql -U pengoo -d pengoo -f /demo_audio.sql

docker cp demo_fix_sentences.sql pengoo-postgres:/demo_fix_sentences.sql
docker exec pengoo-postgres psql -U pengoo -d pengoo -f /demo_fix_sentences.sql
```

Skripty sa spúšťajú **raz a v tomto poradí**. Zvukové súbory sú v priečinku `media/audio`.

### 3. REST server

```
mvn spring-boot:run
```

Server beží na `http://127.0.0.1:8080` a pracuje s databázou z kroku 1.
Musí bežať celý čas, kým je spustená aplikácia. V IntelliJ sa dá spustiť aj zelenou šípkou pri `RestApplication.main()`.

### 4. Aplikácia

V **druhom** termináli (server nechaj bežať):

```
mvn javafx:run
```

V IntelliJ: dvakrát `Ctrl` → napísať príkaz → `Enter`.
Aplikácia číta a zapisuje údaje iba cez REST server, preto bez neho prihlásenie nefunguje.

### 5. Admin

Zaregistruj sa v aplikácii a potom si nastav práva administrátora:

```
docker exec pengoo-postgres psql -U pengoo -d pengoo -c "UPDATE users SET is_admin = TRUE WHERE username = 'tvoje_meno';"
```

Po novom prihlásení je v profile tlačidlo **Admin panel**.

## Testy

```
mvn clean test
```

Testy si spúšťajú vlastnú PostgreSQL v Dockeri (Testcontainers), takže Docker musí bežať.
Databáza z kroku 1 sa testami nemení.

## Štruktúra projektu

```
src/main/java/pengoo/
  Factory.java, Session.java, I18n.java
  PengooApp.java       spustenie JavaFX aplikácie (DAO typu REST)
  RestApplication.java spustenie REST servera (DAO typu POSTGRESQL)
  users/        používatelia, registrácia a prihlásenie
  languages/    jazyky
  topics/       témy
  lessons/      lekcie a progres používateľa
  materials/    učebné materiály a preklady
  exercises/    generovanie cvičení a priebeh testu
  attempts/     pokusy, otázky, odpovede a štatistika
  admin/        služba pre admin panel
  rest/         REST klient (RestOperations) a spracovanie chýb servera
  security/     Spring Security – prihlásenie a prístupové práva na serveri
  ui/           controllery obrazoviek (ui/exercises, ui/admin)
src/main/resources/
  pengoo/ui/    FXML obrazovky
  css/          štýly (svetlá a tmavá téma)
  i18n/         preklady messages_sk / messages_uk
media/          obrázky a zvuky
init.sql        schéma databázy
```

## Poznámky

- Súbory `messages_*.properties` obsahujú nelatinské znaky ako `\uXXXX`.
  V IntelliJ: *Settings → Editor → File Encodings* → *Default encoding for properties files* = **ISO-8859-1**
  a zapnúť **Transparent native-to-ascii conversion**. Potom sa v editore zobrazujú normálne písmená.
- Ak databáza vznikla zo staršej verzie `init.sql`, treba raz spustiť `migration_cascade.sql`
  (rovnako ako demo dáta cez `docker cp` a `psql -f`).
- Každá entita má dve implementácie DAO: `Postgres*Dao` (JdbcTemplate) a `Rest*Dao` (HTTP klient).
  Ktorú použiť, určuje `Factory.setDaoType(...)` – server používa POSTGRESQL, aplikácia REST.
- Ak Windows hlási časové pásmo `Europe/Kiev`, aplikácia ho sama prepne na `Europe/Kyiv`.
