// app/src/main/java/com/example/visiteurapp/GraphActivity.kt
package com.example.visiteurapp

import android.os.Bundle
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.visiteurapp.network.RetrofitClient
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import kotlinx.coroutines.launch

class GraphActivity : AppCompatActivity() {

    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_graph)

        barChart = findViewById(R.id.barChart)
        pieChart = findViewById(R.id.pieChart)

        val rg = findViewById<RadioGroup>(R.id.rgTypeChart)
        rg.setOnCheckedChangeListener { _, id ->
            if (id == R.id.rbBar) {
                barChart.visibility = BarChart.VISIBLE
                pieChart.visibility = PieChart.GONE
            } else {
                barChart.visibility = BarChart.GONE
                pieChart.visibility = PieChart.VISIBLE
            }
        }

        loadCharts()
    }

    private fun loadCharts() {
        lifecycleScope.launch {
            try {
                val stats = RetrofitClient.api.getStats()
                val total = stats["total"]?.toFloat() ?: 0f
                val min   = stats["min"]?.toFloat()   ?: 0f
                val max   = stats["max"]?.toFloat()   ?: 0f

                // Bar Chart
                val entries = listOf(
                    BarEntry(0f, total),
                    BarEntry(1f, min),
                    BarEntry(2f, max)
                )
                val barDataSet = BarDataSet(entries, "Tarifs").apply {
                    colors = ColorTemplate.MATERIAL_COLORS.toList()
                    valueTextSize = 12f
                }
                barChart.data = BarData(barDataSet)
                barChart.xAxis.apply {
                    valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(
                        listOf("Total", "Min", "Max")
                    )
                    granularity = 1f
                }
                barChart.description.isEnabled = false
                barChart.animateY(800)
                barChart.invalidate()

                // Pie Chart
                val pieEntries = listOf(
                    PieEntry(total, "Total"),
                    PieEntry(min, "Min"),
                    PieEntry(max, "Max")
                )
                val pieDataSet = PieDataSet(pieEntries, "Tarifs").apply {
                    colors = ColorTemplate.MATERIAL_COLORS.toList()
                    valueTextSize = 12f
                }
                pieChart.data = PieData(pieDataSet)
                pieChart.description.isEnabled = false
                pieChart.animateY(800)
                pieChart.invalidate()

            } catch (_: Exception) {}
        }
    }
}