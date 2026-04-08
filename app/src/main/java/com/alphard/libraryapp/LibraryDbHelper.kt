package com.alphard.libraryapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LibraryDbHelper(context: Context) :
    SQLiteOpenHelper(context, "library.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        // Tabel buku
        db.execSQL("""
            CREATE TABLE buku (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                judul TEXT NOT NULL,
                pengarang TEXT NOT NULL,
                isbn TEXT UNIQUE,
                tahun INTEGER,
                stok INTEGER DEFAULT 1
            )
        """.trimIndent())

        // Tabel anggota
        db.execSQL("""
            CREATE TABLE anggota (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                no_hp TEXT,
                tgl_daftar TEXT DEFAULT (date('now'))
            )
        """.trimIndent())

        // Tabel peminjaman
        db.execSQL("""
            CREATE TABLE peminjaman (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                buku_id INTEGER NOT NULL,
                anggota_id INTEGER NOT NULL,
                tgl_pinjam TEXT DEFAULT (date('now')),
                tgl_kembali TEXT,
                status TEXT DEFAULT 'dipinjam',
                FOREIGN KEY (buku_id) REFERENCES buku(id),
                FOREIGN KEY (anggota_id) REFERENCES anggota(id)
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS peminjaman")
        db.execSQL("DROP TABLE IF EXISTS buku")
        db.execSQL("DROP TABLE IF EXISTS anggota")
        onCreate(db)
    }

    // Transaksi atomik
    fun prosesPeminjaman(bukuId: Int, anggotaId: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction() // Mulai transaksi [cite: 601]

        return try {
            val values = ContentValues().apply {
                put("buku_id", bukuId)
                put("anggota_id", anggotaId)
            }
            val peminjamanId = db.insert("peminjaman", null, values)
            if (peminjamanId == -1L) throw Exception("Gagal insert peminjaman")

            db.execSQL(
                "UPDATE buku SET stok = stok - 1 WHERE id = ? AND stok > 0",
                arrayOf(bukuId)
            )

            db.setTransactionSuccessful()
            true
        } catch (e: Exception) {
            false
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getLaporanPeminjamanAktif(): Cursor {
        val query = """
            SELECT p.id, b.judul, b.pengarang, a.nama, a.email,
                   p.tgl_pinjam,
                   julianday('now') - julianday(p.tgl_pinjam) AS hari_pinjam
            FROM peminjaman p
            INNER JOIN buku b ON p.buku_id = b.id
            INNER JOIN anggota a ON p.anggota_id = a.id
            WHERE p.status = 'dipinjam'
            ORDER BY p.tgl_pinjam ASC
        """.trimIndent()
        return readableDatabase.rawQuery(query, null)
    }
}