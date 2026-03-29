package f1d02310107.pemberd.fitfem

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var etUsia: EditText
    private lateinit var etBerat: EditText
    private lateinit var etTinggi: EditText
    private lateinit var etTglHaid: EditText
    private lateinit var etDurasiHaid: EditText
    private lateinit var rgNyeri: RadioGroup
    private lateinit var btnHitung: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListener()
    }

    private fun initViews() {
        etUsia = findViewById(R.id.etUsia)
        etBerat = findViewById(R.id.etBerat)
        etTinggi = findViewById(R.id.etTinggi)
        etTglHaid = findViewById(R.id.etTglHaid)
        etDurasiHaid = findViewById(R.id.etDurasiHaid)
        rgNyeri = findViewById(R.id.rgNyeri)
        btnHitung = findViewById(R.id.btnHitung)

        etTglHaid.setHint("DD/MM/YYYY")
    }

    private fun setupClickListener() {
        btnHitung.setOnClickListener {
            hitungDanPindah()
        }
    }

    private fun hitungDanPindah() {
        val usiaStr = etUsia.text.toString()
        val beratStr = etBerat.text.toString()
        val tinggiStr = etTinggi.text.toString()
        val tglHaidStr = etTglHaid.text.toString()
        val durasiHaidStr = etDurasiHaid.text.toString()

        if (usiaStr.isEmpty() || beratStr.isEmpty() || tinggiStr.isEmpty() ||
            tglHaidStr.isEmpty() || durasiHaidStr.isEmpty()) {
            Snackbar.make(btnHitung, "Isi semua data terlebih dahulu!", Snackbar.LENGTH_SHORT).show()
            return
        }

        val usia = usiaStr.toIntOrNull()
        val berat = beratStr.toDoubleOrNull()
        val tinggi = tinggiStr.toDoubleOrNull()
        val durasiHaid = durasiHaidStr.toIntOrNull()

        if (usia == null || usia < 10 || usia > 60) {
            Snackbar.make(btnHitung, "Usia tidak valid (10-60 tahun)", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (berat == null || berat < 20 || berat > 200) {
            Snackbar.make(btnHitung, "Berat tidak valid (20-200 kg)", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (tinggi == null || tinggi < 100 || tinggi > 250) {
            Snackbar.make(btnHitung, "Tinggi tidak valid (100-250 cm)", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (durasiHaid == null || durasiHaid < 1 || durasiHaid > 10) {
            Snackbar.make(btnHitung, "Durasi haid tidak valid (1-10 hari)", Snackbar.LENGTH_SHORT).show()
            return
        }

        val tglHaid = parseDate(tglHaidStr)
        if (tglHaid == null) {
            Snackbar.make(btnHitung, "Format tanggal salah! Gunakan DD/MM/YYYY", Snackbar.LENGTH_SHORT).show()
            return
        }

        val nyeriId = rgNyeri.checkedRadioButtonId
        val tingkatNyeri = when (nyeriId) {
            R.id.rbRingan -> "Ringan"
            R.id.rbSedang -> "Sedang"
            R.id.rbBerat -> "Berat"
            else -> "Tidak diketahui"
        }

        val tinggiMeter = tinggi / 100
        val bmi = berat / (tinggiMeter * tinggiMeter)

        val bmr = (10 * berat) + (6.25 * tinggi) - (5 * usia) - 161

        val kebutuhanKalori = bmr * 1.2

        val calendar = Calendar.getInstance()
        val today = calendar.time
        val daysSinceLastPeriod = getDaysDifference(tglHaid, today)
        val cycleLength = 28
        val fase = getFaseSiklus(daysSinceLastPeriod, cycleLength)

        val (kaloriRekomendasi, rekomendasiMakanan, tips) = getRekomendasiByFase(fase, kebutuhanKalori)

        val nextPeriod = addDays(tglHaid, cycleLength)
        val fertileStart = addDays(tglHaid, cycleLength - 14 - 5)
        val fertileEnd = addDays(tglHaid, cycleLength - 14 + 1)

        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("USIA", usia)
        intent.putExtra("BERAT", berat)
        intent.putExtra("TINGGI", tinggi)
        intent.putExtra("BMI", bmi)
        intent.putExtra("FASE", fase)
        intent.putExtra("KALORI_REKOMENDASI", kaloriRekomendasi)
        intent.putExtra("KALORI_BMR", bmr)
        intent.putExtra("REKOMENDASI_MAKANAN", rekomendasiMakanan)
        intent.putExtra("TIPS", tips)
        intent.putExtra("TGL_HAID_TERAKHIR", tglHaidStr)
        intent.putExtra("NEXT_PERIOD", formatDate(nextPeriod))
        intent.putExtra("FERTILE_START", formatDate(fertileStart))
        intent.putExtra("FERTILE_END", formatDate(fertileEnd))
        intent.putExtra("DURASI_HAID", durasiHaid)
        intent.putExtra("TINGKAT_NYERI", tingkatNyeri)
        intent.putExtra("DAYS_SINCE", daysSinceLastPeriod)

        startActivity(intent)
    }

    private fun getFaseSiklus(daysSincePeriod: Int, cycleLength: Int): String {
        return when {
            daysSincePeriod < 0 -> "Belum tercatat"
            daysSincePeriod <= 7 -> "Menstruasi"
            daysSincePeriod <= 13 -> "Folikuler"
            daysSincePeriod <= 15 -> "Ovulasi"
            daysSincePeriod <= cycleLength -> "Luteal"
            else -> "Siklus baru akan dimulai"
        }
    }

    private fun getRekomendasiByFase(fase: String, kebutuhanKalori: Double): Triple<Int, String, String> {
        return when {
            fase.contains("Menstruasi") -> Triple(
                (kebutuhanKalori + 100).toInt(),
                "Makanan kaya zat besi (bayam, daging merah, kacang-kacangan)\nPisang untuk energi\nHati ayam untuk tambah darah",
                "Perbanyak istirahat, hindari kafein, minum air hangat + jahe"
            )
            fase.contains("Folikuler") -> Triple(
                (kebutuhanKalori).toInt(),
                "Protein tinggi (telur, ikan, tahu)\nLemak sehat (alpukat, kacang)\nSayuran hijau",
                "Saatnya olahraga ringan, persiapan ovulasi!"
            )
            fase.contains("Ovulasi") -> Triple(
                (kebutuhanKalori - 50).toInt(),
                "Buah-buahan segar (stroberi, jeruk)\nIkan salmon (omega 3)\nSalad sayur",
                "Libido meningkat! Manfaatkan energi positif"
            )
            fase.contains("Luteal") -> Triple(
                (kebutuhanKalori + 150).toInt(),
                "Dark chocolate (kurangi stress)\nUbi & karbohidrat kompleks\nPisang & kacang almond (kurangi PMS)",
                "Hindari garam berlebih, perbanyak magnesium (kacang, bayam)"
            )
            else -> Triple(
                kebutuhanKalori.toInt(),
                "Makanan bergizi seimbang\nMinum air 2L/hari",
                "Jaga pola hidup sehat"
            )
        }
    }

    private fun parseDate(dateStr: String): Date? {
        return try {
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            format.parse(dateStr)
        } catch (e: Exception) {
            null
        }
    }

    private fun formatDate(date: Date): String {
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return format.format(date)
    }

    private fun addDays(date: Date, days: Int): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.add(Calendar.DAY_OF_YEAR, days)
        return cal.time
    }

    private fun getDaysDifference(startDate: Date, endDate: Date): Int {
        val diff = endDate.time - startDate.time
        return (diff / (24 * 60 * 60 * 1000)).toInt()
    }
}