# Paketshop – neue Android-App

Eigenständige Neuentwicklung auf Basis der Paketshop-Anforderungen. TRAKUNA dient nur als funktionales Vorbild; Quellcode und fehlerhafte Zuordnungslogik werden nicht übernommen.

## Technische Basis

- Native Android-App mit Kotlin und Jetpack Compose
- Google Code Scanner (Google ML Kit / Google Play services), inklusive Auto-Zoom
- Scanner-UI und Kamera-Berechtigung werden von Google Play services bereitgestellt
- Lokale Paketliste mit SQLite
- Paketdienst wird bewusst nicht aus Länge oder geratenen Präfixen abgeleitet
- Geschäftskundenportale werden erst nach ausdrücklicher Paketdienst-Bestätigung geöffnet

## Aktueller Umfang (Grundaufbau)

- Barcode-Scan und manuelle Eingabe
- Unterstützte Formate: Code 128, Code 39, Code 93, QR, PDF417, Aztec, Data Matrix, ITF, EAN-13 und EAN-8
- Fail-closed Codeprüfung; unbekannte Nummern bleiben unzugeordnet
- Auswahl des Paketdienstes vor dem Speichern
- Lokale Paketliste und Weiterleitung zum hinterlegten Geschäftskundenportal
- Unit-Tests für kritische Zuordnungsgrenzen
- GitHub Actions baut und testet die Debug-App

## Noch nicht produktionsbereit

- Keine automatische Paketdienst-Erkennung: dafür fehlen belastbare, offizielle Testnummern je Paketdienst
- Keine gemeinsame Synchronisierung zwischen Mitarbeiter-Handys
- Keine Admin-/Mitarbeiter-Anmeldung und Rechteverwaltung
- Kein zentral angebundener Einzeldrucker / keine bestätigte WLAN- oder Bluetooth-Druckstrecke
- Keine bestätigte automatische Übernahme der Sendungsnummer in Partnerportale
- Keine physischen Gerätetests auf dem Pixel 10 Pro oder anderen Geräten
- Partnerportale und deren Login-/Deep-Link-Verhalten müssen im echten Paketshop geprüft werden

Ein erfolgreicher CI-Build belegt nur, dass Tests und APK-Build in der GitHub-Umgebung erfolgreich waren. Er beweist nicht die Funktion auf realen Geräten oder die Freigabe durch Paketdienste.
