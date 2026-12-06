# JellyMatch-Zeile auf der Startseite

## Ziel

Die Startseite des Forks zeigt eine Zeile mit den Filmen aus der Jellyfin-Playlist
„JellyMatch". Die Playlist schreibt die Web-App JellyMatch; ihre Spezifikation liegt im
JellyMatch-Repository unter
`docs/superpowers/specs/2026-12-06-jellyfin-playlist-design.md`. Der Fork liest nur.

## Verhalten

- Die Zeile erscheint von selbst, sobald der angemeldete Nutzer eine Playlist „JellyMatch" hat.
  Sie ist kein wählbarer Startseiten-Abschnitt: Diese Einstellungen liegen auf dem Server und
  werden mit Clients geteilt, die einen Fork-Wert nicht kennen und ihn überschreiben.
- Sie steht direkt unter „Weiterschauen". Ist dieser Abschnitt nicht aktiv, steht sie ganz unten.
- Sie zeigt die Filme der Playlist in deren Reihenfolge; die neueste Wahl steht vorn, weil
  JellyMatch sie an Position 0 einfügt.
- Hat der Nutzer keine solche Playlist, oder ist sie leer, entfällt die Zeile ohne Meldung.
- Die Karten verhalten sich wie in jeder anderen Filmzeile.

## Aufbau

- `fork/ForkJellyMatchRow.kt`: sucht die Playlist über ihren Namen und reicht eine Item-Abfrage
  mit der Playlist als `parentId` an die vorhandene `HomeFragmentBrowseRowDefRow`. Am Server
  geprüft: Diese Abfrage behält die Reihenfolge der Playlist.
- `ui/home/HomeRowsFragment.kt`: lädt die Zeile vor dem Aufbau der Abschnitte und fügt sie nach
  „Weiterschauen" ein.

## Ursprünglich offene Punkte

- Mit welchem Aufruf des Jellyfin-SDK der Fork eine Playlist über ihren Namen findet und
  ihre Einträge in Playlist-Reihenfolge erhält.
- Ob `BrowseRowDef` diese Abfrage unverändert tragen kann oder die Zeile ihre Karten
  selbst laden muss.
- Ob `when` über `HomeSectionType` an weiteren Stellen erschöpfend ist und dort einen
  Zweig braucht.

## Abnahme

- `./gradlew assembleDebug` läuft durch.
- Auf dem Fernseher: Die Zeile steht unter „Weiterschauen" und zeigt die Filme der Playlist in
  richtiger Reihenfolge; bei einem Nutzer ohne Playlist fehlt sie.

## Webclient

Kein Code. Die Plugins „Home Screen Sections" und „Collection Sections" werden
installiert und die Playlist als Zeile gewählt. Voraussetzung ist eine Fassung beider
Plugins für Jellyfin 12.1; das wird im Plugin-Katalog des Servers geprüft. Fehlt sie,
entfällt die Webclient-Zeile vorerst.

## Nicht Teil davon

- Schreiben in die Playlist aus der App heraus.
- Ein einstellbarer Playlist-Name.
- Abruf von Daten direkt bei JellyMatch.
