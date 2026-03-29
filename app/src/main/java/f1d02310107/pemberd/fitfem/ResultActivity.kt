package f1d02310107.pemberd.fitfem

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {

    private lateinit var tvFase: TextView
    private lateinit var tvHariKe: TextView
    private lateinit var tvKalori: TextView
    private lateinit var tvBMI: TextView
    private lateinit var tvRekomendasiMakanan: TextView
    private lateinit var tvTips: TextView
    private lateinit var tvPrediksi: TextView
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        initViews()
        displayResults()
        setupClickListener()
    }

    private fun initViews() {
        tvFase = findViewById(R.id.tvFase)
        tvHariKe = findViewById(R.id.tvHariKe)
        tvKalori = findViewById(R.id.tvKalori)
        tvBMI = findViewById(R.id.tvBMI)
        tvRekomendasiMakanan = findViewById(R.id.tvRekomendasiMakanan)
        tvTips = findViewById(R.id.tvTips)
        tvPrediksi = findViewById(R.id.tvPrediksi)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun displayResults() {
        // Mengambil data dengan KEY yang benar sesuai MainActivity.kt
        val fase = intent.getStringExtra("FASE") ?: "Tidak diketahui"
        val hariKe = intent.getIntExtra("DAYS_SINCE", 0)
        val kaloriRekomendasi = intent.getIntExtra("KALORI_REKOMENDASI", 0)
        val bmi = intent.getDoubleExtra("BMI", 0.0)
        val rekomendasiMakanan = intent.getStringExtra("REKOMENDASI_MAKANAN") ?: "-"
        val nextPeriod = intent.getStringExtra("NEXT_PERIOD") ?: "-"
        val fertileStart = intent.getStringExtra("FERTILE_START") ?: "-"
        val fertileEnd = intent.getStringExtra("FERTILE_END") ?: "-"
        val tips = intent.getStringExtra("TIPS") ?: "-"

        tvFase.text = fase
        tvHariKe.text = "Hari ke-$hariKe dari siklus 28 hari"

        tvKalori.text = "$kaloriRekomendasi kalori/hari"
        val statusBMI = when {
            bmi < 18.5 -> "Kurus"
            bmi < 25 -> "Normal"
            bmi < 30 -> "Overweight"
            else -> "Obesitas"
        }
        tvBMI.text = "BMI: ${String.format("%.1f", bmi)} ($statusBMI)"

        tvRekomendasiMakanan.text = rekomendasiMakanan
        tvPrediksi.text = "Prediksi Haid Berikutnya: $nextPeriod\nMasa Subur: $fertileStart s/d $fertileEnd"
        tvTips.text = tips
    }

    private fun setupClickListener() {
        btnBack.setOnClickListener {
            finish()
        }
    }
}
