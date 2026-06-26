# Bullet Hell - arcade shoot-'em-up (OOP Projekt)

A small arcade **bullet-hell** game in Java with a **Swing** GUI, **procedurally synthesized** 8-bit audio, and a **MySQL** leaderboard over JDBC. Built for the *Programowanie Obiektowe* (Object-Oriented Programming) course project; the brief was an object-oriented game with a graphical interface and a database.

**Detailed description below in English and Polish. - Szczegółowy opis poniżej po angielsku i polsku.**

---

## English

### Gameplay
- **Main menu:** New game, Leaderboards, Controls, Exit.
- **Player** (a triangle) flies with **WSAD** and fires with **Space** (hold = continuous fire). Two enemy types descend from the top:
  - **square** - patrols left/right, fires straight down, **50 pts**;
  - **star** - flies figure-eights near the top edge, fires two bouncing diagonal bullets, **150 pts**.
- **HP:** starts at 3, max 10, +1 every 1000 pts; brief invulnerability after a hit.
- **Special (bomb):** **Enter** - clears all enemies and bullets for 10% of the score; charges every 2200 pts, single use; double-flash + sound.
- **Pause (Esc):** Resume / Exit (confirms if points were scored).
- **Game over / exit with points:** the score is saved to the leaderboard under an 8-character code; final score = points + survived seconds.
- **Leaderboard:** MySQL table, 10 per page, pagination (first/last/manual page), filter by code, global rank; after saving it opens the page with the player's entry.
- Gradually rising difficulty, enemy/bullet caps, a scrolling background, sound effects and 8-bit music.

### Assignment goals
An object-oriented game with a graphical interface and a database - playable, cleanly designed and demonstrable.

### Tech stack
- **Java 11**
- **Java Swing + AWT** - window (`JFrame`), panels (`JPanel`), 2D drawing (`Graphics2D`, `AffineTransform`), key bindings, the `javax.swing.Timer` game loop.
- **javax.sound.sampled** - procedural sound synthesis (SFX + music) as PCM, with no audio files.
- **JDBC + mysql-connector-j 9.3.0** - leaderboard in MySQL (`PreparedStatement`, `ResultSet`, automatic database/table creation); bundled into a fat jar.

### Architecture
Layered design, package `local.pk154938.game`:

```
config       → GameConstants (constants), Main (startup)
model        → Entity, Player, Bullet, Enemy (+StraightShooter/DiagonalShooter), ScoreEntry
engine       → GameEngine (simulation), GameState, InputState, TickEvents
persistence  → DbConnection, ScoreRepository (port), JdbcScoreRepository (adapter)
ui (Swing)   → App + panels (Menu/Game/Leaderboard/ScoreEntry/Controls)
audio        → Audio (SFX + music synthesis)
```

**Patterns & approaches**
- **Ports & adapters** - `model` and `engine` depend on neither Swing nor JDBC; the `ScoreRepository` interface decouples the game from the database (a `JdbcScoreRepository` adapter).
- **Polymorphism** - `Entity → Player / Bullet / Enemy`, and `Enemy → StraightShooter / DiagonalShooter` (per-type enemy behaviour).
- **Separation of simulation and rendering** - `GameEngine` advances state; the Swing layer only reads `GameState` and draws.

### Key mechanisms
- **Game loop:** a `javax.swing.Timer` on the Swing event thread (EDT) calls `onTick()` each frame - `engine.tick(input)` → read `TickEvents` → play sounds → `repaint()`. The simulation is per-tick (movement in px/tick) and the Timer fires at `FPS = 60`, so the on-screen clock counts real seconds. The calm pace comes from the **movement-speed constants** in `GameConstants` (≈70% of their original values), not from throttling the frame rate.
- **Simulation (`GameEngine.tick`):** bomb activation → player move/shoot → bullet updates → enemy movement and fire → spawns → collisions → remove the dead → loss check.
- **Collisions:** circle tests (`Entity.collidesWith`) - only player-bullet × enemy, enemy-bullet × player, enemy body × player.
- **Difficulty:** `interval = floor + (base − floor)·(1 − t/RAMP)` with ±20% jitter; ramps over time toward a floor.
- **Graphics:** drawn at a virtual 600×800 resolution scaled to the window (`AffineTransform` + letterbox); shapes are procedural.
- **Audio:** square/triangle waves and noise generated as PCM samples; music is looped 8-bit sections; if no audio device is present the game runs silently.
- **Leaderboard:** global rank computed in SQL (1 + number of "better" rows with tie-breaking); pagination and code filter.

### Build & run
IntelliJ project (no Maven/Gradle). The connector is in `lib/`; the manifest declares `Main-Class: local.pk154938.game.config.Main`.

1. Build the fat-jar artifact (IntelliJ: *Build → Build Artifacts*), or compile `src/main/java` against `lib/mysql-connector-j-9.3.0.jar` and package a jar that bundles it.
2. Run `java -jar <artifact>.jar` (or `scripts/start.bat`).
3. **MySQL is needed only for the leaderboard** - the database `arcade` and its table are created automatically (parameters via `APP_DB_*`). Without a database the game still runs in **offline mode** (it warns and disables score saving / the leaderboard). `scripts/seed_leaderboard.sql` provides sample leaderboard data.

**TODO:** migrate the manual `javac` / `lib/*.jar` build to a build tool (**Maven** or **Gradle**) for declarative dependency management and reproducible, one-command builds - this would also remove the vendored JDBC connector jar from the repo.

> Running from the packaged jar is smoother than under a debugger - the per-tick loop ties the pace to the frame rate.

### Accepted simplifications
A per-tick time step (not delta-time), so the pace depends on the frame rate; `GameState` exposes live lists for rendering (a deliberate trade-off on a single EDT thread); no resource files (shapes and audio are generated in code); no automated tests. These were within the project's accepted scope.

### AI tooling
Developed with the assistance of terminal-based AI tools (**Claude**, **Gemini**) - used for code generation, refactoring, code review, researching patterns and documentation. All design decisions and the final code are the author's.

---

## Polski

### Rozgrywka
- **Menu główne:** Nowa gra, Leaderboards, Sterowanie, Wyjście.
- **Gracz** (trójkąt) lata na **WSAD** i strzela **Spacją** (trzymanie = ogień ciągły). Z góry nadlatują dwa typy wrogów:
  - **kwadrat** - patroluje lewo-prawo, strzela prosto w dół, **50 pkt**;
  - **gwiazda** - robi „ósemki" przy górnej krawędzi, strzela dwoma odbijającymi się skośnymi pociskami, **150 pkt**.
- **HP:** start 3, maks. 10, +1 co 1000 pkt; krótka nietykalność po trafieniu.
- **Zdolność specjalna (bomba):** **Enter** - niszczy wszystkich wrogów i pociski za 10% punktów; ładuje się co 2200 pkt, jedno użycie; podwójny błysk + dźwięk.
- **Pauza (Esc):** Wznów / Wyjdź (przy zdobytych punktach pyta o potwierdzenie).
- **Koniec gry / wyjście z punktami:** zapis wyniku do leaderboarda pod 8-znakowym kodem; finalny wynik = punkty + przeżyte sekundy.
- **Leaderboard:** tabela w MySQL, 10/stronę, paginacja (pierwsza/ostatnia/ręczny numer), filtr po kodzie, ranga globalna; po zapisie otwiera stronę z wynikiem gracza.
- Stopniowo rosnąca trudność, limity wrogów/pocisków, przewijane tło, dźwięki i muzyka 8-bit.

### Założenia projektu
Obiektowa gra z graficznym interfejsem i bazą danych - działająca, czytelnie zaprojektowana i demonstrowalna.

### Technologie
- **Java 11**
- **Java Swing + AWT** - okno (`JFrame`), panele (`JPanel`), rysowanie 2D (`Graphics2D`, `AffineTransform`), key bindings, pętla na `javax.swing.Timer`.
- **javax.sound.sampled** - proceduralna synteza dźwięku (SFX + muzyka) jako PCM, bez plików audio.
- **JDBC + mysql-connector-j 9.3.0** - tablica wyników w MySQL (`PreparedStatement`, `ResultSet`, automatyczne tworzenie bazy/tabeli); wbudowany w fat jar.

### Architektura
Architektura warstwowa, pakiet `local.pk154938.game`:

```
config       → GameConstants (stałe), Main (start)
model        → Entity, Player, Bullet, Enemy (+StraightShooter/DiagonalShooter), ScoreEntry
engine       → GameEngine (symulacja), GameState, InputState, TickEvents
persistence  → DbConnection, ScoreRepository (port), JdbcScoreRepository (adapter)
ui (Swing)   → App + panele (Menu/Game/Leaderboard/ScoreEntry/Controls)
audio        → Audio (synteza SFX + muzyki)
```

**Wzorce i podejścia**
- **Porty i adaptery** - `model` i `engine` nie zależą ani od Swinga, ani od JDBC; interfejs `ScoreRepository` odłącza grę od bazy (adapter `JdbcScoreRepository`).
- **Polimorfizm** - `Entity → Player / Bullet / Enemy`, a `Enemy → StraightShooter / DiagonalShooter` (zachowanie zależne od typu wroga).
- **Rozdział symulacji i rysowania** - `GameEngine` prowadzi stan; warstwa Swing tylko czyta `GameState` i rysuje.

### Kluczowe mechanizmy
- **Pętla gry:** `javax.swing.Timer` na wątku zdarzeń Swing (EDT) woła co klatkę `onTick()` - `engine.tick(input)` → odczyt `TickEvents` → dźwięki → `repaint()`. Symulacja jest „per tick" (ruch w px/tick), a Timer tyka `FPS = 60` razy/s, więc zegar na ekranie liczy realne sekundy. Spokojne tempo bierze się ze **stałych prędkości ruchu** w `GameConstants` (≈70% wartości pierwotnych), a nie z dławienia liczby klatek.
- **Symulacja (`GameEngine.tick`):** aktywacja bomby → ruch/strzał gracza → aktualizacja pocisków → ruch i ostrzał wrogów → spawny → kolizje → usunięcie „martwych" → sprawdzenie przegranej.
- **Kolizje:** test okręgów (`Entity.collidesWith`) - istotne tylko: pocisk gracza × wróg, pocisk wroga × gracz, ciało wroga × gracz.
- **Trudność:** `interval = floor + (base − floor)·(1 − t/RAMP)` z losowością ±20%; rośnie z czasem do „podłogi".
- **Grafika:** rysowanie w wirtualnej rozdzielczości 600×800 skalowanej do okna (`AffineTransform` + letterbox); kształty rysowane proceduralnie.
- **Dźwięk:** fale (kwadrat/trójkąt) i szum generowane jako próbki PCM; muzyka to zapętlone sekcje 8-bit; przy braku urządzenia audio gra działa bez dźwięku.
- **Leaderboard:** ranga globalna liczona w SQL (1 + liczba „lepszych" wierszy z rozstrzyganiem remisów); paginacja i filtr po kodzie.

### Uruchomienie
Projekt IntelliJ (bez Mavena/Gradle). Konektor jest w `lib/`; manifest deklaruje `Main-Class: local.pk154938.game.config.Main`.

1. Zbuduj artefakt fat jar (IntelliJ: *Build → Build Artifacts*) albo skompiluj `src/main/java` z `lib/mysql-connector-j-9.3.0.jar` i spakuj jar zawierający tę zależność.
2. Uruchom `java -jar <artefakt>.jar` (lub `scripts/start.bat`).
3. **MySQL jest potrzebny tylko dla leaderboarda** - baza `arcade` i jej tabela tworzą się automatycznie (parametry przez `APP_DB_*`). Bez bazy gra i tak działa w **trybie offline** (ostrzega i wyłącza zapis/listę wyników). `scripts/seed_leaderboard.sql` dostarcza przykładowe dane leaderboarda.

**TODO:** migracja ręcznego budowania (`javac` / `lib/*.jar`) na narzędzie budujące (**Maven** lub **Gradle**) - deklaratywne zarządzanie zależnościami i powtarzalny build jednym poleceniem; pozwoliłoby to też usunąć dołączony jar konektora JDBC z repo.

> Uruchamianie ze spakowanego jara jest płynniejsze niż spod debuggera - pętla „per tick" wiąże tempo z liczbą klatek.

### Świadome uproszczenia
Krok czasowy „per tick" (zamiast delta-time), więc tempo zależy od liczby klatek; `GameState` udostępnia żywe listy do rysowania (świadomy kompromis na jednym wątku EDT); brak plików zasobów (kształty i dźwięk generowane w kodzie); brak testów automatycznych. Mieściło się to w przyjętym zakresie projektu.

### Narzędzia AI
Projekt powstawał z asystą narzędzi terminalowych AI (**Claude**, **Gemini**) - wykorzystanych do generowania kodu, refaktoryzacji, przeglądu kodu, researchu wzorców i dokumentacji. Wszystkie decyzje projektowe oraz finalny kod są autorstwa twórcy.
