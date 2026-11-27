# Visualsy (Fabric, Minecraft 1.21.4)

Mod kliencki: animowane logo, panel FPS/XYZ/biom/kierunek i keystrokes (WASD + spacja).

## Funkcje
- Własne menu (Prawy Shift): lista modułów z włącznikami, rozmiar każdego modułu, wygląd (kolor akcentu, tęcza, przezroczystość, zaokrąglenie).
- **Edytor HUD** (przycisk „Edytuj HUD”): przeciągasz moduły myszką (przyciąganie do krawędzi i środka), scroll = rozmiar, PPM = ukryj, ukryte moduły wracają klikając w dolny pasek.
- Moduły: Logo, FPS, Ping, Koordynaty, Prędkość, Biom, Zegar, Klawisze + CPS, Pancerz.
- Ustawienia zapisują się w `config/visualsy.json`.

## Klawisze (zmienisz w Ustawienia > Sterowanie > Visualsy)
- Prawy Shift - menu Visualsy (ponowne wciśnięcie zamyka)
- H - włącz/wyłącz cały HUD

## Budowanie na GitHubie (bez instalowania czegokolwiek)
1. Zaloz konto na github.com i kliknij **New repository** (np. `visualsy`).
2. Wrzuc **zawartosc** tego folderu do repo (przycisk *Add file > Upload files*; wazne, zeby folder `.github` tez trafil do repo - przy wgrywaniu przez przegladarke przeciagnij caly folder, albo uzyj GitHub Desktop / gita).
3. Wejdz w zakladke **Actions** - build ruszy sam po kazdym pushu (albo kliknij *Build Visualsy > Run workflow*).
4. Po zielonym ptaszku otworz przebieg i na dole w **Artifacts** pobierz `visualsy-jar`.
5. Plik `.jar` wrzuc do `.minecraft/mods` razem z Fabric Loader i Fabric API.

### Wydanie (Release)
Dodaj tag, np. `v0.1.0` (Releases > Create a new release > nowy tag). Jar sam sie podepnie do wydania.

## Lokalnie
Wymagany JDK 21 i Gradle 8.12+: `gradle build` -> `build/libs/`.

Uwaga: wersje w `gradle.properties` (yarn, loader, Fabric API) trzeba czasem zaktualizowac pod aktualne wydania.
