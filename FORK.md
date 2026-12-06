# Jellyfin Android TV – Fork „IMDb"

Privater Fork von [jellyfin-androidtv](https://github.com/jellyfin/jellyfin-androidtv).
Er läuft als eigene App „JellySin" neben der offiziellen App.

## Was ist geändert

Alle Änderungen liegen als einzelne Commits auf dem Branch `imdb`, direkt auf einem Upstream-Release-Tag.

| Änderung | Dateien |
|---|---|
| IMDb-Logo statt Stern bei der Community-Bewertung | `app/src/main/res/drawable/fork_ic_rating_imdb.xml`, `InfoRowCommunityRating` in `app/src/main/java/org/jellyfin/androidtv/ui/browsing/composable/inforow/rating.kt` |
| Eigene App-ID `org.jellyfin.androidtv.imdb` und App-Name | `app/build.gradle.kts` |
| Automatischer Sync und Release | `.github/workflows/fork-sync.yaml` |
| Startseiten-Zeile „JellyMatch“: zeigt die Filme der Jellyfin-Playlist „JellyMatch“, die die Web-App JellyMatch schreibt. Erscheint von selbst direkt unter „Weiterschauen“, sobald der Nutzer diese Playlist hat; ohne den Abschnitt „Weiterschauen“ steht sie ganz unten | `app/src/main/java/org/jellyfin/androidtv/fork/ForkJellyMatchRow.kt`, wenige Zeilen in `ui/home/HomeRowsFragment.kt` |
| Startseite wie im Webclient: Nutzt der Server das Plugin „Home Screen Sections“, zeigt die App dessen Zeilen in dessen Reihenfolge. Ohne das Plugin bleibt die übliche Startseite | `app/src/main/java/org/jellyfin/androidtv/fork/ForkHomeSections.kt`, `fork/ForkHomeRows.kt`, wenige Zeilen in `ui/home/HomeRowsFragment.kt` |
| Design „Mauve“ als Standard-Theme (angelehnt an den Mauve-Verlauf des Web-Themes JellySkin), Karten mit weichem Schatten und mehr Abstand, weichgezeichneter Hintergrund auch vor Android 12, auf der Detailseite das Logo über dem Poster | `app/src/main/java/org/jellyfin/androidtv/fork/ForkColorScheme.kt`, `fork/ForkCard.kt`, `fork/ForkBlur.kt`, `res/values/fork_theme_mauve.xml`, `res/drawable/fork_background_mauve.xml`, einzelne Zeilen in `AppTheme.kt`, `UserPreferences.kt`, `colorScheme.kt`, `AppBackground.kt`, `CardPresenter.kt`, `ActivityThemeExtensions.kt`, `FullDetailsFragment.java`, `MyDetailsOverviewRow.kt`, `MyDetailsOverviewRowPresenter.kt`, `view_row_details.xml` |

Die Bewertung selbst kommt unverändert vom Server (Feld `CommunityRating`). Damit dort IMDb-Werte stehen,
muss auf dem Server ein passendes Plugin laufen.

Regeln für neue Änderungen:

- Ein Feature, ein Commit. So bleiben Rebases einfach.
- Eigene Ressourcen und Klassen bekommen das Präfix `fork_` oder ein eigenes Package.
- Upstream-Dateien nur an möglichst wenigen Zeilen anfassen.

## Wie wird synchronisiert

Der Workflow `Fork / Sync and release` läuft täglich und lässt sich manuell starten.

1. Er sucht das neueste stabile Upstream-Tag (`vX.Y.Z`, keine Betas).
2. Gibt es dafür noch kein Fork-Release, werden die Fork-Commits auf dieses Tag rebased.
3. Ein signiertes Release-APK wird gebaut.
4. Erst nach erfolgreichem Build wird der Branch `imdb` gepusht und ein Release `vX.Y.Z-imdb.N` veröffentlicht.

Schlägt der Rebase, der Build oder der Push fehl, bleibt `imdb` unverändert und der Workflow öffnet ein Issue.

Ein manueller Start baut immer ein neues Release mit der nächsten Nummer `N`, zum Beispiel nach einem neuen Feature:

```bash
git push origin imdb
gh workflow run fork-sync.yaml --repo siN161/jellyfin-androidtv
```

Nach einem automatischen Rebase ist der lokale Branch veraltet. Vor der nächsten Änderung:

```bash
git fetch origin
git reset --hard origin/imdb   # nur wenn lokal nichts Ungepushtes liegt
```

### Rebase-Konflikt von Hand lösen

```bash
git fetch upstream --tags
git rebase --onto <neues-tag> <altes-tag> imdb
# Konflikte lösen, dann: git rebase --continue
./gradlew assembleDebug
git push --force-with-lease origin imdb
gh workflow run fork-sync.yaml --repo siN161/jellyfin-androidtv
```

### Secrets

| Secret | Inhalt |
|---|---|
| `KEYSTORE` | Signatur-Keystore, Base64-kodiert |
| `KEYSTORE_PASSWORD` | Passwort des Keystores |
| `KEY_ALIAS` | Alias des Schlüssels |
| `KEY_PASSWORD` | Passwort des Schlüssels |
| `SYNC_TOKEN` (optional) | Persönliches Token mit den Rechten „Contents" und „Workflows" (Lesen und Schreiben) |

Alle Builds müssen mit demselben Keystore signiert sein, sonst lässt sich ein Update nicht über die
installierte App installieren. Der Keystore liegt nicht im Repo. Geht er verloren, muss die App auf dem
Fernseher einmal deinstalliert werden.

`SYNC_TOKEN` wird gebraucht, wenn ein neues Upstream-Release Dateien unter `.github/workflows` ändert:
Das eingebaute Token von GitHub Actions darf solche Änderungen nicht pushen.

## Lokal bauen und installieren

Voraussetzungen: JDK 21 (siehe `.tools-versions`) und das Android SDK, dessen Pfad als `sdk.dir` in `local.properties` steht.

```bash
./gradlew assembleDebug
adb connect <TV-IP>:5555
adb install -r app/build/outputs/apk/debug/jellyfin-androidtv-v0.0.0-dev.1-debug.apk
```

Der Debug-Build hat die App-ID `org.jellyfin.androidtv.imdb.debug` und heißt „JellySin Debug".
Er lässt sich neben dem Release-Build installieren.

Ein signierter Release-Build entsteht lokal so:

```bash
export KEYSTORE_FILE=<pfad>/release.jks KEYSTORE_PASSWORD=<…> SIGNING_KEY_ALIAS=<…> SIGNING_KEY_PASSWORD=<…>
JELLYFIN_VERSION=0.20.1-imdb.1 ./gradlew assembleRelease
# Ergebnis: app/build/outputs/apk/release/jellyfin-androidtv-v0.20.1-imdb.1-release.apk
```

## Updates auf dem Fernseher

In [Obtainium](https://github.com/ImranR98/Obtainium) die App mit der URL
`https://github.com/siN161/jellyfin-androidtv` hinzufügen. Obtainium installiert dann jedes neue Release des Forks.
