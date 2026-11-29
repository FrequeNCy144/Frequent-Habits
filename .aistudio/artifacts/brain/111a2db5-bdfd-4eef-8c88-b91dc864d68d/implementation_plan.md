# Minimalistischer Implementierungsplan: Schlanke Obsidian-Integration & Tagesfortschritt

Dieser Plan fokussiert sich auf eine **schlanke, aufgeräumte Notiz ohne Datenüberladung**: Die Frontmatter-Properties bleiben extrem kompakt und sauber (genau passend für Chart Builder und Dataview), während der Tagesfortschritt in der App und im Widget erreichte Wochenziele voll anrechnet.

---

## 1. Schlankes Frontmatter (Minimal & Chart-Ready)

Statt dutzender Untereigenschaften bekommt jede ausgewählte Gewohnheit **genau eine einzige, saubere Zeile**:

```yaml
---
# Externe Health-Daten (bleiben 100% erhalten)
sleep_hours: 7.5
steps: 10420
resting_heart_rate: 62

# Frequent Habits Gesamtzahlen (für Liniendiagramme & Dataview)
habits_rate: 80
habits_completed: 4
habits_total: 5
habits_total_strength: 76

# Ausgewählte Einzelgewohnheiten (nur 1 Wert pro Habit: true/false oder Zahl)
habit_joggen: true
habit_meditation: true
habit_wasser: 2500
habit_lesen: 30
habit_rauchen_vermieden: true
---
```

### Wie werden die Werte befüllt?
- **Einfache & periodische Gewohnheiten (Wochen-/Monatsziele)**:
  - `true` = Ziel für heute erledigt ODER Wochenziel bereits erreicht.
  - `false` = noch nicht erledigt.
  - *Vorteil*: Chart Builder und Dataview können direkt boolesche Werte (`true`/`false`) oder Zahlen grafisch darstellen, ohne verschachtelte Logik!
- **Numerische Gewohnheiten**:
  - Schreibt direkt die geloggte Zahl (z. B. `2500` für 2500 ml Wasser oder `30` für 30 Minuten).
- **Negative Gewohnheiten**:
  - `true` = erfolgreich vermieden.
  - `false` = nicht vermieden.

---

## 2. Kompakte Markdown-Checkliste im Text

Auch im Textbereich bleibt alles minimalistisch und aufgeräumt:

```markdown
## 🎯 Gewohnheiten
<!-- frequent-habits-start -->
> [!check] Rückblick: 4 von 5 erledigt (80%)
- [x] Meditation
- [x] Wasser (2500 / 2500 ml)
- [ ] Joggen (Wochenziel erreicht)
- [x] Nicht geraucht
- [ ] Dehnen
<!-- frequent-habits-end -->
```

- Wenn Joggen heute nicht gelaufen wurde, bleibt die Checkbox `- [ ]` leer, aber der kurze Zusatz `(Wochenziel erreicht)` zeigt sofort, dass alles im grünen Bereich ist.

---

## 3. App & Widget: 100% Tagesfortschritt bei erfüllten Wochenzielen

- **In der App (`HabitUiEngine.calculateTodayProgress`)**:
  - Periodische Gewohnheiten (`TIMES_WEEKLY`, `TIMES_MONTHLY`), deren Ziel für die aktuelle Woche/den Monat bereits erreicht ist (`isWeeklyTargetReached == true`), zählen im Tagesfortschrittsbalken und beim Streak (Perfect Days) als **erfüllt**.
  - Der Fortschrittsbalken springt auf **100%**, sobald alle offenen Tagesaufgaben erledigt sind.
- **Auf dem Widget (`HabitWidgetProvider`)**:
  - Übernimmt exakt dieselbe Berechnung: Erreichte Wochenziele fließen als erfüllt in den Widget-Fortschrittsbalken ein.

---

## 4. Einstellungen & Konfiguration (`ObsidianSettingsCard.kt`)

1. **Inhalt der Notiz**:
   - Schalter: YAML-Frontmatter für Dataview/Charts [An/Aus]
   - Schalter: Markdown-Checkliste im Text [An/Aus]
   - Schalter: Einzelne Habit-Properties im Frontmatter [An/Aus]
2. **Habit-Auswahl**:
   - Dialog, um festzulegen, welche Habits überhaupt nach Obsidian übertragen werden (z. B. nur Sport & Gesundheit, um das Frontmatter so klein wie möglich zu halten).
3. **Abend-Sync Zeit**:
   - Auswählbare Uhrzeit (Standard: 22:30 Uhr).
4. **Fertige Vorlagen**:
   - Kompakte Dataview-Tabelle & Chart.js-Snippet zum Kopieren.

---

## 5. FOSS & Qualität
- 100% Offline-First via Android Storage Access Framework (SAF).
- Keine externen Tracking- oder Cloud-Bibliotheken (100% F-Droid).
- Dateien strikt <= 600 Zeilen.
- Vielsprachigkeit (DE, EN, KA, ZH).
- Kein Release-APK-Build.
