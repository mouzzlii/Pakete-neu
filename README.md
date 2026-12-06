# Pakete-neu – Legacy-/Referenzrepository

**Status: keine aktive Produktquelle.** Dieses Repository wird nicht als zweite Paketshop-App weiterentwickelt.

## Verbindliche TRAKUNA-Quellen

- **Aktive TRAKUNA-2.0-Entwicklung:** [mouzzlii/Pakete-Scanner](https://github.com/mouzzlii/Pakete-Scanner), aktuelle Draft-Kette [PR #36](https://github.com/mouzzlii/Pakete-Scanner/pull/36) → [PR #38](https://github.com/mouzzlii/Pakete-Scanner/pull/38); TEST ONLY, nicht gemergt.
- **Frühere TRAKUNA-1.x-Referenz:** [mouzzlii/Fuck](https://github.com/mouzzlii/Fuck).
- **Kanonische Integrationsarchitektur und Carrier-Verträge:** [mouzzlii/multi-carrier-gateway](https://github.com/mouzzlii/multi-carrier-gateway).

Neue Android-Funktionen, Paketshop-Abläufe, Einstellungen und Scanneränderungen gehören ausschließlich in die TRAKUNA-App. Carrier-Registry, Adapterverträge und Integrationsfreigaben werden ausschließlich im privaten Gateway gepflegt.

## Historische Entwicklungsstände

- Der Default-Branch `main` enthält nur dieses README und `PROPRIETARY-NOTICE.md`; er ist keine installierbare App.
- Die eigenständige App-Neuentwicklung aus den früheren Draft-PRs #2 und #3 wurde am 06.12.2026 nach Architektur- und Sicherheitsvergleich geschlossen, nicht gemergt.
- Die zugehörigen Feature-Branches bleiben als historische Referenz bestehen. Sie sind keine freigegebene zweite Produktlinie und sollen nicht separat weiterentwickelt oder veröffentlicht werden.
- Mögliche Verbesserungen daraus (z. B. Scanner-UX oder nicht bindende Carrier-Format-Hinweise) dürfen nur nach Codeprüfung, Kompatibilitäts- und Sicherheitstests in TRAKUNA übernommen werden.
- Die separate SQLite-Paketablage dieses Prototyps ist nicht die TRAKUNA-Datenquelle und darf wegen des abweichenden, nicht verschlüsselten Datenmodells nicht als Ersatz verwendet werden.

## Entwicklungsregeln

- Keine neuen App-Funktionen, Builds oder Releases in diesem Repository.
- Keine automatische Carrier-Zuordnung aus bloßer Nummernlänge oder unbestätigten Mustern.
- Keine Datenmigration oder Codeübernahme ohne geprüften Backup-/Restore-Pfad.
- Dieses Repository und seine Historie bleiben erhalten; keine stillschweigende Löschung.

## Rights and confidentiality

See [PROPRIETARY-NOTICE.md](PROPRIETARY-NOTICE.md) for the bilingual rights notice, third-party materials disclaimer, and rules for confidential information. Do not place unpublished invention details, customer data, passwords, API keys, or private signing keys in this repository.
