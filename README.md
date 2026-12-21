# Kriese Keycards

Fabric-Mod (Minecraft 26.3) für Kriese SMP: Keycards, Keycard-Reader und Sicherheitstüren.
Client + Server (Texturen werden über AutoModpack verteilt).

## Inhalt
- **Keycard Stufe 1–5** – jede Karte bekommt automatisch eine eigene ID
- **Keycard-Reader** – Wand-Panel, liest Karten und öffnet Sicherheitstüren im Umkreis
- **Sicherheitstür** – öffnet sich nur über einen Reader, nicht per Hand oder Redstone

## Benutzung
| Aktion | Wirkung |
|---|---|
| Rechtsklick mit Karte auf Reader | Karte prüfen → Türen im Umkreis öffnen |
| Schleichen + Rechtsklick mit Karte (Besitzer) | Karte anlernen / wieder vergessen |
| Schleichen + Rechtsklick mit leerer Hand (Besitzer) | Mindeststufe durchschalten: aus → 1 → … → 5 |
| Rechtsklick mit leerer Hand | Infos (Besitzer, Stufe, Anzahl Karten) |

Ein Reader öffnet, wenn die Karte **angelernt** ist **oder** ihre Stufe ≥ der Mindeststufe ist.
Er öffnet nur Türen, die demselben Spieler gehören.

## Schutz
- Reader und Türen kann nur der Besitzer abbauen (Admins mit OP 2+ dürfen alles)
- Explosionsfest, Wither/Drache-fest, nicht von Kolben verschiebbar
- Tür ignoriert Redstone und schließt nach 3 Sekunden automatisch
- Die Tür hält auch ohne Boden darunter (kann nicht „unterbaut“ werden)

## Rezepte
- Keycard: 2× Papier + Redstone + Kupfer (1) / Eisen (2) / Gold (3) / Diamant (4) / Netherit (5)
- Reader: 7× Eisenbarren, Redstone, Komparator (`III / IRI / ICI`)
- Sicherheitstür: 3× Eisenblock, 2× Obsidian, Redstone (`IO / IR / IO`)

## Config (`config/kriesekeycards.json`)
- `readerRange` (2) – Reichweite des Readers in Blöcken
- `autoCloseTicks` (60) – Zeit bis zum Schließen (20 Ticks = 1 s)
- `adminsBypass` (true) – Admins dürfen fremde Reader/Türen abbauen und einstellen

## Bauen
`./gradlew build` (JDK 25) – oder GitHub Actions, die JAR liegt dann als Artifact am Lauf.
