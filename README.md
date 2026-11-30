# Still — Bedside Display

Still ist ein ruhiges Smart Display für ein zweites Samsung-Handy am Nachttisch. Die Oberfläche bleibt eine Web-App; eine kleine Android-Begleit-App auf dem Haupt-Handy stellt die ausdrücklich freigegebenen Systemdaten im lokalen WLAN bereit.

## Aktueller Stand

- Minimalistische Nachttisch-Oberfläche mit großer Uhr und Datum
- Wetteranzeige über Open-Meteo
- Einstellbarer Wetter-Ort und Display-Dimmung
- Spotify- und Kalender-Verknüpfungen als Web-Fallback
- PWA-Manifest und Service Worker für die gehostete Web-Version
- Android-Begleitprojekt unter `android/`
- GitHub Actions Workflow zum Bauen eines Debug-APKs
- Kein Firebase und kein externer Sync-Server für die Gerätekommunikation

## Geplante Geräteverbindung

- **Haupt-Handy:** Still Connect zeigt eine lokale Adresse und einen sechsstelligen Kopplungscode. Die Begleit-App stellt die freigegebenen Daten über einen lokalen HTTP-Server im Heim-WLAN bereit.
- **Nachttisch-Handy (Galaxy S7 oder S10):** Öffnet die lokale Adresse im Browser, gibt den Code ein und zeigt das Still-Webdisplay.
- **Synchronisierung:** Der Browser fragt den lokalen Server automatisch ab. Nach erfolgreicher Kopplung wird ein zufälliges Gerätetoken lokal im Browser gespeichert.

Beide Handys müssen sich im selben WLAN befinden. Die lokale HTTP-Verbindung ist für den privaten Heimnetz-Prototyp gedacht und sollte nicht über öffentliche oder fremde Netzwerke verwendet werden. Die Daten verlassen dabei nicht das lokale Netzwerk.

## Android-Begleit-App

Das Android-Projekt ist Quellcode, noch keine veröffentlichte oder getestete APK. Der GitHub-Actions-Workflow `.github/workflows/android.yml` baut bei Änderungen unter `android/` ein Debug-APK als Workflow-Artefakt.

Die Begleit-App:
- zeigt die lokale IP-Adresse und den Kopplungscode an
- startet einen Vordergrunddienst für den lokalen Sync-Server
- stellt den nächsten vom Android-System gemeldeten Wecker über `AlarmManager.getNextAlarmClock()` bereit
- fragt nach Kalenderberechtigung und stellt heutige Termine bereit
- liefert Daten erst nach erfolgreicher Code-Kopplung und mit Geräte-Token aus

Androids öffentliche Standard-API stellt den nächsten systemweit veröffentlichten Wecker bereit, aber nicht die vollständige private Weckerliste der Samsung-Uhr-App. Der angezeigte Wecker ist deshalb ausdrücklich der nächste Systemwecker, nicht die komplette Samsung-Weckerliste.

## Einschränkungen des Prototyps

- Die lokale Synchronisierung funktioniert nur, solange der Begleitdienst auf dem Haupt-Handy läuft und beide Geräte im selben WLAN sind.
- Android kann Vordergrunddienste unter bestimmten Bedingungen beenden; Energiesparregeln des Herstellers können den Betrieb beeinflussen.
- Der lokale Server verwendet im aktuellen Prototyp HTTP im privaten WLAN. Für einen Einsatz außerhalb des Heimnetzes wäre eine zusätzliche abgesicherte Transportlösung erforderlich.
- Spotify wird derzeit über den Web-Fallback geöffnet; eine direkte Wiedergabesteuerung benötigt zusätzliche Spotify-/Android-Berechtigungen und ist noch nicht implementiert.
- Die Web-Oberfläche auf GitHub Pages kann nicht direkt auf Android-Systemdaten zugreifen. Für die lokale Kopplung muss das Nachttisch-Gerät die vom Haupt-Handy angezeigte lokale Adresse öffnen.

## Wecker – technische Grenze

Eine normale Website kann keine Wecker einer anderen Android-App auslesen. Android bietet nativen Apps eine API für den nächsten systemweit veröffentlichten Wecker (`AlarmManager.getNextAlarmClock()`), aber keine öffentliche Standard-API, die die komplette private Weckerliste der Samsung-Uhr-App ausliest.

Referenz: https://developer.android.com/reference/android/app/AlarmManager#getNextAlarmClock()

## Lokal starten

Für PWA-Funktionen über HTTPS oder localhost öffnen. Beispiel:

```bash
python3 -m http.server 8080
```

Dann http://localhost:8080 aufrufen.

## GitHub Pages

Die Website wird über GitHub Actions veröffentlicht. In **Settings → Pages** muss als Quelle **GitHub Actions** ausgewählt sein.

https://lucaszatkowski3-eng.github.io/Nachttisch/

## Datenschutz

Wetter-Abfragen gehen an Open-Meteo. Einstellungen und das Kopplungstoken werden lokal im Browser gespeichert. Wecker- und Kalenderdaten werden im aktuellen Kopplungsprototyp ausschließlich über das lokale WLAN übertragen.
