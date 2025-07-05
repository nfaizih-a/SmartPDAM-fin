package com.lastdance.smartpdam.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.google.firebase.firestore.FirebaseFirestore
import com.lastdance.smartpdam.R
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet



class VisualisasiActivity : AppCompatActivity() {
    //private lateinit var lineChart: LineChart
    private lateinit var barChart: BarChart
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_visualisasi)

        barChart = findViewById(R.id.barChart)

        val perumahanId = intent.getStringExtra("namaPerumahan") ?: return
        val rumahId = intent.getStringExtra("nomorRumah") ?: return

        val today = "07_25" // Ganti dengan logika tanggal dinamis jika perlu

        FirebaseFirestore.getInstance()
            .collection("perumahan")
            .document(perumahanId)
            .collection("rumah")
            .document(rumahId)
            .collection("konsumsi")
            .document(today)
            .get()
            .addOnSuccessListener {  doc ->
                if (doc.exists()) {
                    val entries = ArrayList<BarEntry>()
                    for (i in 1..31) {
                        val value = doc.getLong(i.toString())?.toFloat() ?: 0f
                        entries.add(BarEntry(i.toFloat(), value))
                    }

                    val dataSet = BarDataSet(entries, "Konsumsi Air Harian")
                    dataSet.color = resources.getColor(R.color.blue_text, theme)
                    dataSet.valueTextSize = 10f

                    barChart.data = BarData(dataSet)
                    barChart.description.isEnabled = false
                    barChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
                    barChart.axisRight.isEnabled = false
                    barChart.setFitBars(true)
                    barChart.invalidate()
                    barChart.animateXY(500, 500)
                    barChart.animateY(1000, Easing.EaseInOutQuad)
                } else {
                    Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memuat data", Toast.LENGTH_SHORT).show()
            }
    }
}