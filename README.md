# Still — dein Tagesdashboard

Ein ruhiges, responsives Tagesdashboard für Browser und später Android.

## Aktueller Stand

- Uhrzeit und Datum in lokaler Gerätezeit
- Wetterdaten über die kostenlose Open-Meteo-API
- Aufgabenliste mit lokalem Speichern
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

## Android später

Die Web-App ist bewusst ohne Framework und Backend aufgebaut. Für eine Android-APK kann sie später mit Capacitor in ein Android-Projekt eingebettet werden. Die Daten bleiben lokal in der WebView; für einen nativen Build werden Android Studio und das Android SDK benötigt.

## Anpassungen

- Nachtmodus: Einstellungen oben rechts
- Wetterort: Einstellungen → Wetter-Standort
- Bewegungen reduzieren: Einstellungen → Bewegungen reduzieren
