# Paketshop – neue Android-App

Eigenständige Neuentwicklung auf Basis der Paketshop-Anforderungen. TRAKUNA dient nur als funktionales Vorbild; Quellcode und alte Erkennungslogik werden nicht übernommen.

## Technische Basis

- Native Android-App mit Kotlin und Jetpack Compose
- CameraX mit eigener Live-Kameravorschau und gebündeltem ML Kit Barcode Scanning 17.3.0; Erkennung läuft lokal auf dem Gerät
- Lokale Paketliste mit SQLite
- Manuelle Codeeingabe als Rückfallebene
- Sicherer Testmodus ist standardmäßig aktiviert: Pakete werden lokal gespeichert, ohne Portalöffnung oder Sendungsaktion; die Portalübergabe ist bewusst manuell zuschaltbar
- Keine automatische Paketdienst-Zuordnung aus einem 22-stelligen numerischen Code: Hermes-Beispiele können dieselbe Struktur wie österreichische Post-IdentCodes haben
- Format-Hinweise ohne automatische Auswahl: GLS (8-stellige alphanumerische TrackID bzw. 11/12-stellige Paketnummer), DPD (dokumentierter 28-stelliger Code-128-Aufbau) und UPS (1Z + 16 alphanumerische Zeichen). Jeder Treffer bleibt bestätigungspflichtig.
- Hermes wird nicht anhand der 22-stelligen österreichischen Post-Struktur erraten: Die Formate überschneiden sich; eine belastbare österreichische Geschäftskunden-Spezifikation muss noch verifiziert werden.
- Nach Bestätigung wird die Sendungsnummer in die Zwischenablage kopiert und das offizielle Geschäftskundenportal geöffnet

## Scanner- und Farbsystem

- Eigener CameraX-Scanbildschirm mit 1280×720 Analyseauflösung, kontinuierlichem Autofokus, Tippen-zum-Fokussieren, manuellem Zoom und lokaler ML-Kit-Erkennung. Ein Code wird erst nach zwei aufeinanderfolgenden identischen Erkennungen übernommen.
- Ein Scan kann nicht versehentlich mehrfach gleichzeitig gestartet werden; Start-/Fehler-/Ergebniszustände werden klar angezeigt.
- Der beim Bestätigen aktive Testmodus wird für den gesamten Speichervorgang festgehalten; ein späteres Umschalten ändert die bereits bestätigte Aktion nicht.
- Die Bestätigungsschaltfläche benennt die konkrete Folgeaktion (lokal speichern oder Geschäftskundenportal öffnen) ausdrücklich.
- Alle bisher unterstützten Barcodeformate bleiben verfügbar, damit auch EAN-/UPC-kodierte Sendungsnummern lesbar bleiben.
- Die Oberfläche verwendet die W-Materialwelt: metallisches Waldgrün als Hauptakzent, Gold als zurückhaltender Zweitakzent und Electric Blue für ergänzende Hinweise. Die Original-W-Primärfarbe bzw. das Original-Logo werden nicht nachgebildet oder verändert.
- Statusfarben: Grün = erkannt/erfolgreich, Gold = Paketdienstbestätigung nötig, Rot = Fehler. Die Farbwerte sind eine UI-Annäherung an die Markenleitlinien, keine Festlegung der exakten Original-W-Farbwerte.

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
- Sichere manuelle Paketdienstbestätigung bei überlappenden Nummernformaten; GLS-/DPD-/UPS-Formathinweise bleiben unverbindlich
- Unklare Codes erfordern eine bewusste Paketdienst-Auswahl
- Lokale Paketliste und Duplikatvermeidung
- Unit-Tests für Eingabevalidierung, bekannte Hermes-/Post-Formatüberschneidung und Portal-Allowlist
- GitHub Actions führt Android Lint, Unit-Tests und Debug-APK-Build aus
- Android-Backups deaktiviert und unverschlüsselter HTTP-Verkehr untersagt

## Noch nicht produktionsbereit

- Keine automatische Zuordnung für DPD, Hermes, GLS oder UPS ohne ausreichend eindeutige offizielle Muster
- Keine gemeinsame Synchronisierung zwischen Mitarbeiter-Handys
- Keine Admin-/Mitarbeiter-Anmeldung und Rechteverwaltung
- Kein zentral angebundener Einzeldrucker / keine bestätigte WLAN- oder Bluetooth-Druckstrecke
- Keine automatische Eingabe der Sendungsnummer in fremde Portalformulare; die Nummer wird vorerst in die Zwischenablage kopiert
- Partnerportal-Login und Browser-Cookie-Verhalten müssen im echten Paketshop geprüft werden
- Native CameraX-/ML-Kit-Implementierung muss nach CI-Erfolg noch auf echten Geräten mit realen Paketetiketten getestet werden; optische Qualität, Druck, Reflexionen und Etikettenzustand beeinflussen die Erkennung

Ein erfolgreicher CI-Build belegt nur, dass statische Prüfungen, Unit-Tests und APK-Build in der GitHub-Umgebung erfolgreich waren. Er beweist nicht die Funktion auf realen Geräten oder die Freigabe durch Paketdienste.
