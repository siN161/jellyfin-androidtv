# JellyMatch-Zeile auf der Startseite

## Ziel

Die Startseite des Forks zeigt eine Zeile mit den Filmen aus der Jellyfin-Playlist
„JellyMatch". Die Playlist schreibt die Web-App JellyMatch; ihre Spezifikation liegt im
JellyMatch-Repository unter
`docs/superpowers/specs/2026-12-06-jellyfin-playlist-design.md`. Der Fork liest nur.

## Verhalten

- Die Zeile ist ein neuer Abschnittstyp und wird in den Startseiten-Einstellungen
  gewählt wie die vorhandenen. Sie ist nicht von selbst aktiv.
- Sie zeigt die Filme der Playlist in deren Reihenfolge; die neueste Wahl steht vorn,
  weil JellyMatch sie an Position 0 einfügt.
- Überschrift ist der Name der Playlist.
- Findet der angemeldete Nutzer keine Playlist mit diesem Namen, oder ist sie leer,
  entfällt die Zeile ohne Meldung.
- Die Karten verhalten sich wie in jeder anderen Filmzeile.

## Aufbau

**Neuer Code im Package `org.jellyfin.androidtv.fork`:**

- Eine Konstante für den Playlist-Namen (`JellyMatch`).
- Eine Zeilen-Klasse nach dem Muster der vorhandenen `HomeFragment*Row`: Sie sucht die
  Playlist des Nutzers über ihren Namen, baut daraus eine Item-Abfrage und reicht sie an
  die vorhandene `HomeFragmentBrowseRowDefRow` weiter. Schlägt die Suche fehl, fügt sie
  nichts hinzu.

**Eingriffe in Upstream-Dateien, so klein wie möglich:**

- `constant/HomeSectionType.kt`: ein Enum-Eintrag.
- `ui/home/HomeRowsFragment.kt`: ein Zweig in der Zuordnung von Abschnittstyp zu Zeile.
- `res/values`: der Anzeigename des Abschnitts in einer eigenen Datei mit Präfix `fork_`.

## Vor dem Umsetzungsplan zu prüfen

- Mit welchem Aufruf des Jellyfin-SDK der Fork eine Playlist über ihren Namen findet und
  ihre Einträge in Playlist-Reihenfolge erhält.
- Ob `BrowseRowDef` diese Abfrage unverändert tragen kann oder die Zeile ihre Karten
  selbst laden muss.
- Ob `when` über `HomeSectionType` an weiteren Stellen erschöpfend ist und dort einen
  Zweig braucht.

## Abnahme

- `./gradlew assembleDebug` läuft durch.
- Auf dem Fernseher: Abschnitt in den Einstellungen wählbar; Zeile zeigt die Filme der
  Playlist in richtiger Reihenfolge; bei einem Nutzer ohne Playlist fehlt die Zeile.

## Webclient

Kein Code. Die Plugins „Home Screen Sections" und „Collection Sections" werden
installiert und die Playlist als Zeile gewählt. Voraussetzung ist eine Fassung beider
Plugins für Jellyfin 12.1; das wird im Plugin-Katalog des Servers geprüft. Fehlt sie,
entfällt die Webclient-Zeile vorerst.

## Nicht Teil davon

- Schreiben in die Playlist aus der App heraus.
- Ein einstellbarer Playlist-Name.
- Abruf von Daten direkt bei JellyMatch.
