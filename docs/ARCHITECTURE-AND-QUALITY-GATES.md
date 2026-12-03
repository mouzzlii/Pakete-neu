# Architektur und Qualitätsgates

## Grundprinzipien

1. **Keine geratenen Carrier-Regeln.** Automatische Zuordnung ist gesperrt, bis je Paketdienst verifizierte Sendungsnummern und Negativfälle dokumentiert sind. Eine 22-stellige Nummer mit Post-ähnlichem Aufbau reicht nicht: Die offizielle Hermes-Sendungsverfolgung zeigt ebenfalls 22-stellige Nummern mit Präfix 10416. Daher bleibt auch ein rechnerisch passender Post-IdentCode zunächst unzugeordnet.
2. **Fail closed.** Unlesbare, zu lange, mehrdeutige oder bekannte Referenz-Payloads werden nicht weitergeleitet.
3. **Scan und Carrier-Zuordnung sind getrennte Schritte.** Ein Barcodeformat identifiziert nicht automatisch den Paketdienst.
4. **Geschäftskundenportal statt Privat-Tracking.** Portalnavigation erfolgt erst nach expliziter Carrier-Bestätigung.
5. **Lokale Speicherung ist kein Mehrbenutzerbetrieb.** Gemeinsame Paketliste, Rollen und Druckwarteschlange benötigen eine abgesicherte zentrale Synchronisierung.
6. **Keine Zugangsdaten im Klartext.** Partner-Logins werden erst nach Prüfung offizieller SSO-/API- und Sicherheitsmöglichkeiten integriert.

## Qualitätsgates vor einem Test-APK

- Gradle Build erfolgreich
- Unit-Tests erfolgreich
- Scanner-Modul verfügbar / Installationspfad geprüft
- Testmatrix für Code 128, Code 39, QR, PDF417, Aztec, Data Matrix, ITF und EAN
- Negativtests für GS1-Referenzen, leere Werte, beschädigte und überlange Payloads
- Physischer Test auf mehreren Android-Geräten und bei unterschiedlichen Lichtverhältnissen
- Kein automatisches Öffnen eines Paketdienstportals bei unbestätigter Zuordnung

## Belegte Formatüberschneidung

- Österreichische Post dokumentiert einen 22-stelligen IdentCode mit Partnerkennung 10 und 3/1-Modulo-10-Prüfziffer: https://assets.post.at/-/media/Dokumente/De/Geschaeftlich/Versenden/Paket/Belabelungs-und-Avisodatenfibel-V6-2.pdf
- Hermes veröffentlicht selbst eine Sendung mit 22-stelliger Nummer `1041616123737650294004`: https://www.myhermes.at/sendungsverfolgung/trackingnummer/59307198801591
- Da beide Strukturen überlappen, ist die Nummernstruktur allein kein eindeutiger Carrier-Nachweis. Die App verlangt deshalb die manuelle Auswahl.

## Produktionsfreigabe

Erst nach echten Paketshop-Tests, Sicherheitsprüfung, Rollen-/Synchronisierungstests, Druckertests und Bestätigung der Partnerportal-Abläufe.
