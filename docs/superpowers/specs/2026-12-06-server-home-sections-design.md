# Startseite wie im Webclient

## Ziel

Der Fork zeigt auf der Startseite dieselben Zeilen in derselben Reihenfolge wie der Webclient.
Dort bestimmt das Server-Plugin „Home Screen Sections" die Startseite; der Fork fragt es ab.

## Verhalten

- Beim Aufbau der Startseite fragt der Fork die Zeilenliste des angemeldeten Nutzers ab und zeigt
  sie in der Reihenfolge des Servers. Titel und Kartenform (Plakat oder quer) kommen vom Plugin.
- Vier Arten von Zeilen behalten den Inhalt der App, nur ihre Stelle kommt vom Server:
  „My Media", „Continue Watching" und „Next Up" (sie aktualisieren sich nach der Wiedergabe) und
  „JellyMatch" (direkt aus der Playlist, weil „Collection Sections" einen veralteten Stand liefert).
- Die JellyMatch-Zeile erscheint auch, wenn der Server ihren Abschnitt nicht nennt: dann unter
  „Continue Watching", ohne diesen Abschnitt ganz unten.
- Alle anderen Zeilen werden einmal vom Plugin geladen. Eine Zeile ohne Einträge entfällt, eine
  Zeile mit Fehler ebenfalls.
- Fehlt das Plugin, ist es am Server ausgeschaltet, liefert es keine Zeilen oder antwortet es
  nicht binnen 15 Sekunden, zeigt die App die bisherige Startseite samt JellyMatch-Zeile.

## Aufbau

- `fork/ForkHomeSections.kt`: die drei Abfragen an das Plugin (`HomeScreen/Meta`,
  `HomeScreen/Sections`, `HomeScreen/Section/<Art>`). Sie gehören nicht zur Jellyfin-API und
  werden von Hand gestellt.
- `fork/ForkHomeRows.kt`: baut aus der Zeilenliste die Zeilen der Startseite.
- `ui/home/HomeRowsFragment.kt`: nimmt diese Zeilen, wenn es sie gibt, sonst den bisherigen Ablauf.

## Nicht Teil davon

- Ein Schalter in der App zum Abschalten.
- Die Abschnitte „Discover" (Jellyseerr) als eigene Darstellung; sie erscheinen nur, wenn das
  Plugin dafür gewöhnliche Einträge liefert.
