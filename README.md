# Still — Bedside Display

Still ist ein ruhiges Smart Display für ein zweites Samsung-Handy am Nachttisch. Die Web/PWA-Oberfläche ist die erste Ausbaustufe; die geräteübergreifende Android-Verbindung folgt als native Erweiterung.

## Aktueller Stand

- Minimalistische Nachttisch-Oberfläche mit großer Uhr und Datum
- Wetteranzeige über Open-Meteo
- Dunkles, augenschonendes Design
- Einstellbarer Wetter-Ort und Display-Dimmung
- Spotify und Kalender können aus der Web-Version geöffnet werden
- PWA-Manifest und Service Worker
- Kein Firebase, kein eigener Server und kein Cloudspeicher

## Geräte-Konzept

- **Haupt-Handy:** bleibt die Quelle für Wecker, Kalender und Medien.
- **Nachttisch-Handy (Galaxy S7, alternativ S10):** zeigt Still im Vollbild an.
- **Verbindung:** direkte lokale Verbindung zwischen den Geräten im selben WLAN; keine Cloud ist dafür vorgesehen.

## Wecker – technische Grenze

Die Web-Version kann keine Wecker einer anderen Android-App auslesen. Android bietet nativen Apps eine API für den nächsten systemweit veröffentlichten Wecker (AlarmManager.getNextAlarmClock()), aber keine öffentliche Standard-API, die die komplette private Weckerliste der Samsung-Uhr-App ausliest. Deshalb zeigt die Web-Vorschau bis zur nativen Verbindung einen Verbindungsplatzhalter. Wir werden keine erfundene oder manuell synchronisierte Weckerliste als echte Samsung-Integration ausgeben.

Referenz: https://developer.android.com/reference/android/app/AlarmManager#getNextAlarmClock()

## Nächste Entwicklungsschritte

1. Native Android-Begleit-App für das Haupt-Handy: nächsten Systemwecker lesen und freigegebene Daten lokal bereitstellen.
2. Still-Display-App für das Galaxy S7: Vollbildbetrieb, automatischer Start und Verbindung zum Haupt-Handy.
3. Kalenderzugriff mit expliziter Android-Berechtigung; Spotify-Steuerung abhängig von Android-Mediensteuerung und Spotify-Freigaben.
4. Verbindung und Wiederverbindung im lokalen WLAN testen.

Die Android-Integration ist noch nicht implementiert. Die Web-Oberfläche enthält bereits den vorgesehenen Bridge-Einstiegspunkt für den nativen Weckerstatus (window.StillBridge.getNextAlarm()).

## Lokal starten

Für PWA-Funktionen über HTTPS oder localhost öffnen. Beispiel:

```bash
python3 -m http.server 8080
```

Dann http://localhost:8080 aufrufen.

## GitHub Pages

Die Veröffentlichung ist über GitHub Actions vorbereitet. In **Settings → Pages** muss als Quelle **GitHub Actions** ausgewählt sein. Nach erfolgreicher Ausführung lautet die Website:

https://lucaszatkowski3-eng.github.io/Nachttisch/

## Datenschutz

Wetter-Ort bzw. Koordinaten werden zur Abfrage an Open-Meteo gesendet. Einstellungen werden lokal im Browser gespeichert. Es werden keine Wecker- oder Kalenderdaten an einen Server übertragen.
