package com.alphard.libraryapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val dbHelper = LibraryDbHelper(this)
        val tvLaporan = findViewById<TextView>(R.id.tvLaporan)
        val btnProses = findViewById<Button>(R.id.btnProses)

        // Inisialisasi data awal (Buku & Anggota)
        val db = dbHelper.writableDatabase
        db.execSQL("INSERT OR IGNORE INTO buku (id, judul, pengarang, stok) VALUES (1, 'Kotlin Expert', 'Alphard B.', 5)")
        db.execSQL("INSERT OR IGNORE INTO anggota (id, nama, email) VALUES (1, 'Budi Speed', 'clarissaspeed@gmail.com')")

        btnProses.setOnClickListener {
            // Menjalankan proses transaksi
            val sukses = dbHelper.prosesPeminjaman(1, 1)

            // Mengambil data laporan menggunakan JOIN
            if (sukses) {
                val cursor = dbHelper.getLaporanPeminjamanAktif()
                val sb = StringBuilder()

                cursor.use { cur ->
                    while (cur.moveToNext()) {
                        val judul = cur.getString(cur.getColumnIndexOrThrow("judul"))
                        val peminjam = cur.getString(cur.getColumnIndexOrThrow("nama"))
                        val tgl = cur.getString(cur.getColumnIndexOrThrow("tgl_pinjam"))

                        sb.append("📖 Judul: $judul\n")
                        sb.append("👤 Peminjam: $peminjam\n")
                        sb.append("📅 Tgl Pinjam: $tgl\n")
                        sb.append("----------------------------\n")
                    }
                }

                tvLaporan.text = if (sb.isEmpty()) "Tidak ada peminjaman aktif." else sb.toString()
            }
        }
    }
}