package com.example.data.obsidian

import java.text.Normalizer
import java.util.Locale

data class ObsidianSyncOptions(
    val syncFrontmatter: Boolean = true,
    val syncChecklist: Boolean = true,
    val syncIndividualHabits: Boolean = true,
    val selectedHabitIds: Set<Int> = emptySet(), // empty means all
    val totalStrengthScore: Int = 0,
    val perfectDaysStreak: Int = 0,
    val longestPerfectDaysStreak: Int = 0
)

object ObsidianTemplates {

    fun sanitizeYamlKey(name: String): String {
        var clean = name.lowercase(Locale.GERMAN)
            .replace("ä", "ae")
            .replace("ö", "oe")
            .replace("ü", "ue")
            .replace("ß", "ss")

        // Normalize accents (e.g. é -> e)
        clean = Normalizer.normalize(clean, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")

        // Replace any non-alphanumeric characters with underscore
        clean = clean.replace(Regex("[^a-z0-9_]"), "_")
        clean = clean.replace(Regex("_+"), "_").trim('_')

        val baseKey = if (clean.isBlank()) "habit" else clean
        return if (baseKey.startsWith("habit_")) baseKey else "habit_$baseKey"
    }

    const val DATAVIEW_TABLE_TEMPLATE = """```dataview
TABLE
  habits_rate AS "Quote (%)",
  habits_completed AS "Erledigt",
  habits_total_strength AS "Score",
  sleep_hours AS "Schlaf (h)",
  steps AS "Schritte"
FROM "Daily Notes"
SORT file.day DESC
LIMIT 14
```"""

    const val DATAVIEW_CHARTS_TEMPLATE = """```dataviewjs
// Diagramm: Gewohnheitsquote & Score über die letzten 14 Tage
// (Benötigt die Obsidian-Plugins 'Dataview' und 'Obsidian Charts')
const pages = dv.pages('"Daily Notes"')
  .where(p => p.habits_rate !== undefined)
  .sort(p => p.file.day, 'asc')
  .slice(-14);

const labels = pages.map(p => p.file.name).array();
const rates = pages.map(p => p.habits_rate).array();
const scores = pages.map(p => p.habits_total_strength || 0).array();

const chartData = {
  type: 'line',
  data: {
    labels: labels,
    datasets: [
      {
        label: 'Tagesquote (%)',
        data: rates,
        borderColor: '#10B981',
        backgroundColor: 'rgba(16, 185, 129, 0.2)',
        tension: 0.3,
        fill: false
      },
      {
        label: 'Total Score',
        data: scores,
        borderColor: '#8B5CF6',
        backgroundColor: 'rgba(139, 92, 246, 0.2)',
        tension: 0.3,
        fill: false
      }
    ]
  },
  options: {
    scales: {
      y: { min: 0, max: 100 }
    }
  }
};
window.renderChart(chartData, this.container);
```"""
}
