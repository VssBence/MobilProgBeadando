package hu.android.f1

import android.graphics.Color
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.View
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import hu.android.f1.data.AppDatabase
import hu.android.f1.data.Race
import kotlinx.android.synthetic.main.activity_stats.*

class StatsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        chartWins.setEntryLabelTextSize(12f)
        chartWins.setEntryLabelColor(Color.BLACK)
        chartWins.description.isEnabled = false
        chartWins.centerText = getString(R.string.chart_center)

        Thread {
            val races = AppDatabase.getInstance(this).raceDao().findAllByDate()
            runOnUiThread {
                updateChart(races)
            }
        }.start()
    }

    private fun updateChart(races: List<Race>) {
        val wins = HashMap<String, Int>()
        for (race in races) {
            if (race.winner.isNotEmpty()) {
                val count = wins[race.winner] ?: 0
                wins[race.winner] = count + 1
            }
        }

        if (wins.isEmpty()) {
            chartWins.visibility = View.GONE
            tvNoData.visibility = View.VISIBLE
            return
        }

        val entries = ArrayList<PieEntry>()
        for ((driver, count) in wins) {
            entries.add(PieEntry(count.toFloat(), driver))
        }

        val dataSet = PieDataSet(entries, getString(R.string.chart_label))
        dataSet.setDrawIcons(false)
        dataSet.sliceSpace = 3f
        dataSet.selectionShift = 5f

        val colors = ArrayList<Int>()
        for (c in ColorTemplate.MATERIAL_COLORS) {
            colors.add(c)
        }
        for (c in ColorTemplate.PASTEL_COLORS) {
            colors.add(c)
        }
        dataSet.colors = colors

        val data = PieData(dataSet)
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.BLACK)
        data.setValueFormatter { value, _, _, _ -> value.toInt().toString() }

        chartWins.data = data
        chartWins.highlightValues(null)
        chartWins.invalidate()
    }
}
