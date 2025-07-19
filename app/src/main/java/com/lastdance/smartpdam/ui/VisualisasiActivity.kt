package com.lastdance.smartpdam.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.lastdance.smartpdam.R

class VisualisasiActivity : AppCompatActivity() {

    private lateinit var barChart: BarChart
    private lateinit var monthSpinner: Spinner
    private var monthList: MutableList<String> = mutableListOf() // Menyimpan daftar bulan yang diambil dari Firestore
    private var dataListener: ListenerRegistration? = null
    private lateinit var penggunaanAirText: TextView
    private lateinit var tagihanAirText: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_visualisasi)

        barChart = findViewById(R.id.barChart)
        monthSpinner = findViewById(R.id.spinner_bulan)
        penggunaanAirText = findViewById(R.id.penggunaan_air)
        tagihanAirText = findViewById(R.id.tagihan_air)

        // Ambil bulan yang ada di Firestore
        fetchMonthsFromFirestore()

        // Set listener untuk Spinner
        monthSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parentView: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedMonth = monthList[position]
                loadDataForMonth(selectedMonth)
            }

            override fun onNothingSelected(parentView: AdapterView<*>) {
                // Do nothing
            }
        }
    }

    private fun fetchMonthsFromFirestore() {
        val perumahanId = intent.getStringExtra("namaPerumahan") ?: return
        val rumahId = intent.getStringExtra("nomorRumah") ?: return

        FirebaseFirestore.getInstance()
            .collection("perumahan")
            .document(perumahanId)
            .collection("rumah")
            .document(rumahId)
            .collection("konsumsi")
            .get()
            .addOnSuccessListener { documents ->
                // Iterasi dokumen dan ambil nama bulan dari dokumen
                for (document in documents) {
                    monthList.add(document.id) // Ambil ID dokumen (misalnya "07_25" atau "08_25")
                }

                // Setelah data diambil, perbarui Spinner dengan daftar bulan yang ada
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, monthList)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                monthSpinner.adapter = adapter

                // Memuat data untuk bulan pertama di daftar
                if (monthList.isNotEmpty()) {
                    loadDataForMonth(monthList[0])
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data bulan", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadDataForMonth(month: String) {
        val perumahanId = intent.getStringExtra("namaPerumahan") ?: return
        val rumahId = intent.getStringExtra("nomorRumah") ?: return

        // Remove previous listener jika ada (penting supaya tidak double listener!)
        dataListener?.remove()

        dataListener = FirebaseFirestore.getInstance()
            .collection("perumahan")
            .document(perumahanId)
            .collection("rumah")
            .document(rumahId)
            .collection("konsumsi")
            .document(month)
            .addSnapshotListener { doc, e ->
                if (e != null) {
                    Toast.makeText(this, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                if (doc != null && doc.exists()) {
                    val entries = ArrayList<BarEntry>()
                    var totalAir = 0f
                    for (i in 1..31) {
                        val value = doc.getLong(i.toString())?.toFloat() ?: 0f
                        entries.add(BarEntry(i.toFloat(), value))
                        totalAir += value
                    }

                    penggunaanAirText.text = "Total penggunaan air : ${totalAir.toInt()} Liter"

                    // Hitung tagihan air (harga per liter Rp 6,75)
                    val tagihan = totalAir * 6.75
                    tagihanAirText.text = "Estimasi tagihan air : Rp. ${String.format("%,.2f", tagihan)},-"

                    val dataSet = BarDataSet(entries, "Konsumsi Air Harian (Liter)")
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
                    penggunaanAirText.text = "Total penggunaan air : 0 Liter"
                    tagihanAirText.text = "Estimasi tagihan air : Rp 0,00"
                    Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
            }
    }
    override fun onDestroy() {
        super.onDestroy()
        dataListener?.remove()
    }
}