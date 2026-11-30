# Still — dein Tagesdashboard

Ein ruhiges, responsives Tagesdashboard für Browser und später Android.

## Aktueller Stand

- Uhrzeit und Datum in lokaler Gerätezeit
- Wetterdaten über die kostenlose Open-Meteo-API
- Aufgabenliste mit lokalem Speichern
- Anpassbare Dashboard-Kacheln für Spotify und Kalender
- Spotify per App-/Web-Link öffnen
- Kalendertermine lokal als `.ics` erstellen und an eine Kalender-App übergeben
- Automatischer Hell-/Dunkelmodus mit frei einstellbaren Uhrzeiten
- Standortfreigabe optional; alternativ Ort manuell eingeben
- PWA-Manifest und Service Worker für Installation und Offline-App-Shell
- Keine Anmeldung, kein Backend und kein Cloudspeicher

## Lokal starten

Einfach `index.html` über einen lokalen Webserver öffnen. Für PWA-Installation und Service Worker muss die Seite über HTTPS oder localhost laufen.

Beispiel mit Python:

```bash
python3 -m http.server 8080
```

Dann `http://localhost:8080` öffnen.

## GitHub Pages

Die automatische Veröffentlichung ist bereits vorbereitet. Einmalig im Repository unter **Settings → Pages** bei **Build and deployment** als Source **GitHub Actions** auswählen. Danach veröffentlicht der Workflow bei jedem Push auf `main` automatisch die Website. Die Adresse lautet anschließend `https://lucaszatkowski3-eng.github.io/Nachttisch/`.

## Daten & Datenschutz

Aufgaben und Einstellungen werden ausschließlich im Browser auf dem jeweiligen Gerät in `localStorage` gespeichert. Es gibt keine Synchronisierung zwischen Geräten. Beim Löschen der Browserdaten können diese Informationen verloren gehen.

Für die Wetteranzeige werden Ort bzw. Koordinaten an Open-Meteo gesendet. Es werden keine Aufgaben oder Dashboard-Einstellungen übertragen. Die Wetterfunktion benötigt Internet; Uhr, Aufgaben und gespeicherte Einstellungen funktionieren auch offline.

## Verbindungen: Web-Vorschau und Android-Ausbau

Die Kacheln unter „Deine Verbindungen“ lassen sich in den Einstellungen einzeln ein- und ausblenden. Die Auswahl wird lokal gespeichert.

In der Browser-Version kann Still Spotify über einen App-/Web-Link öffnen. Für den Kalender erzeugt Still eine `.ics`-Datei, die mit einer installierten Kalender-App geöffnet bzw. importiert werden kann. Die Browser-Version kann aus Sicherheitsgründen nicht einfach die privaten Kalenderdaten anderer Apps auslesen oder Spotify vollständig im Hintergrund fernsteuern.

## Android-Ausbau

Die Web-App bleibt die Vorschau und wird später mit Capacitor in eine Android-App eingebettet. Für echte Geräteintegration ergänzen wir native Android-Adapter:

- **Kalender:** Android-Kalender-Provider mit expliziter Laufzeitberechtigung. Termine nur nach Zustimmung lesen oder erstellen.
- **Spotify:** Spotify-App-Link als Basis; für Wiedergabesteuerung und Titelinformationen ist eine offizielle Spotify-Integration mit Nutzerautorisierung und den jeweils geltenden Spotify-Vorgaben nötig.
- **Samsung/Android:** Android-Intents und passende System-APIs statt eines eigenen Servers. Samsung-spezifische Daten werden nur eingebunden, wenn eine unterstützte Schnittstelle vorhanden ist.
- **Dynamisches Dashboard:** Die native App meldet verfügbare und freigegebene Funktionen an Still. Nur passende Kacheln werden angeboten; jede Verbindung kann separat deaktiviert werden.

Es gibt weiterhin kein eigenes Backend und keinen Cloudspeicher. Native Integrationen benötigen gegebenenfalls Berechtigungen und können je nach installierter App, Android-Version und Hersteller variieren. Für den nativen Build werden Android Studio und das Android SDK benötigt.

## Anpassungen

- Nachtmodus: Einstellungen oben rechts
- Wetterort: Einstellungen → Wetter-Standort
- Bewegungen reduzieren: Einstellungen → Bewegungen reduzieren
