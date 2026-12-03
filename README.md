# Paketshop – neue Android-App

Eigenständige Neuentwicklung auf Basis der Paketshop-Anforderungen. TRAKUNA dient nur als funktionales Vorbild; Quellcode und alte Erkennungslogik werden nicht übernommen.

## Technische Basis

- Native Android-App mit Kotlin und Jetpack Compose
- Google Code Scanner 16.1.0 mit Auto-Zoom; Kamera-UI und Scan werden von Google Play services bereitgestellt
- Lokale Paketliste mit SQLite
- Manuelle Codeeingabe als Rückfallebene
- Sicherer Testmodus ist standardmäßig aktiviert: Pakete werden lokal gespeichert, ohne Portalöffnung oder Sendungsaktion; die Portalübergabe ist bewusst manuell zuschaltbar
- Österreichische Post: automatische Erkennung ausschließlich anhand des veröffentlichten 22-stelligen IdentCode-Aufbaus, des Produktcodes und der gültigen 3/1-Modulo-10-Prüfziffer
- DPD/Hermes/GLS/UPS: keine automatische Zuordnung aus bloßer Länge oder geratenen Präfixen
- Nach Bestätigung wird die Sendungsnummer in die Zwischenablage kopiert und das offizielle Geschäftskundenportal geöffnet

## Unterstützte Barcodeformate

Code 128, Code 39, Code 93, QR, PDF417, Aztec, Data Matrix, ITF, EAN-13, EAN-8, Codabar, UPC-A und UPC-E.

## Paketdienst-Umfang

Nur die fünf ausdrücklich vereinbarten Anbieter sind auswählbar:
- Österreichische Post – ELLA Geschäftskundenportal
- Hermes – Geschäftskundenbereich Österreich
- DPD – DPD Business
- GLS – YourGLS Login
- UPS – Geschäftsversand-Tools

## Aktueller Umfang

- Barcode-Scan und manuelle Eingabe
- Fail-closed Codeprüfung
- Prüfziffernvalidierte Österreichische-Post-Erkennung
- Unklare Codes erfordern eine bewusste Paketdienst-Auswahl
- Lokale Paketliste und Duplikatvermeidung
- Unit-Tests für Eingabevalidierung, Post-Prüfziffer und Portal-Allowlist
- GitHub Actions führt Android Lint, Unit-Tests und Debug-APK-Build aus
- Android-Backups deaktiviert und unverschlüsselter HTTP-Verkehr untersagt

## Noch nicht produktionsbereit

- Keine automatische Zuordnung für DPD, Hermes, GLS oder UPS ohne ausreichend eindeutige offizielle Muster
- Keine gemeinsame Synchronisierung zwischen Mitarbeiter-Handys
- Keine Admin-/Mitarbeiter-Anmeldung und Rechteverwaltung
- Kein zentral angebundener Einzeldrucker / keine bestätigte WLAN- oder Bluetooth-Druckstrecke
- Keine automatische Eingabe der Sendungsnummer in fremde Portalformulare; die Nummer wird vorerst in die Zwischenablage kopiert
- Partnerportal-Login und Browser-Cookie-Verhalten müssen im echten Paketshop geprüft werden
- Keine physischen Gerätetests auf dem Pixel 10 Pro oder anderen Geräten

Ein erfolgreicher CI-Build belegt nur, dass statische Prüfungen, Unit-Tests und APK-Build in der GitHub-Umgebung erfolgreich waren. Er beweist nicht die Funktion auf realen Geräten oder die Freigabe durch Paketdienste.
