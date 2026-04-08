package com.alphard.libraryapp

data class Buku(val id: Int, val judul: String, val pengarang: String, val stok: Int)
data class Anggota(val id: Int, val nama: String, val email: String)
data class Peminjaman(
    val id: Int,
    val judulBuku: String,
    val namaAnggota: String,
    val tglPinjam: String,
    val hariPinjam: Int
)