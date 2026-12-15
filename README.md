# CRUD Menu Kopi Kenangan (Java Thread + Database)

## Identitas Mahasiswa

| Informasi | Keterangan |
| --- | --- |
| NAMA | Heni Patun Pidani |
| NIM | F1D02510009 |
| Mata Kuliah | Pemrograman Berorientasi Objek (PBO) |

Latihan materi Thread dan Database pada Java. Program berupa aplikasi GUI (Swing) untuk
menambah, melihat, mengubah, dan menghapus data tabel `menu` pada database `kopikenangan`.

## File
| File | Keterangan |
|---|---|
| `src/Koneksi.java` | koneksi ke database |
| `src/MenuDAO.java` | CRUD dengan PreparedStatement, ResultSet, dan transaction |
| `src/MenuApp.java` | GUI + thread + invokeLater |
| `database/kopikenangan.sql` | struktur tabel `menu` dan `pemasok` |

## Cara Menjalankan
1. Nyalakan Apache dan MySQL di XAMPP.
2. Di phpMyAdmin buat database `kopikenangan`, lalu import `database/kopikenangan.sql`.
3. Download MySQL Connector/J (`.jar`), copy ke folder `lib`, lalu di VS Code tambahkan lewat
   JAVA PROJECTS > Referenced Libraries.
4. Jalankan `MenuApp.java`.

## Penjelasan Thread
Query database bisa lama, kalau dijalankan di thread utama (EDT) tampilan akan macet.
Karena itu alurnya:
1. Klik tombol -> semua tombol di-disable dan label menjadi **"Saving..."**
2. Proses database dijalankan di `new Thread(...)`
3. Setelah selesai, `SwingUtilities.invokeLater(...)` dipakai untuk mengubah tampilan
4. Tombol di-enable lagi dan tabel diperbarui

(`Thread.sleep(1500)` hanya agar tulisan "Saving..." terlihat saat screenshot.)

## Screenshot

##TAMPILAN AWAL

![Tampilan awal](Screenshot%202026-12-16%20005212.png)

##TAMPILAN SAAT MENYIMPAN DATA

![Saat Saving](Screenshot%202026-12-16%20005310.png)

##TAMPILAN SETELAH BERHASIL

![Setelah simpan](Screenshot%202026-12-16%20005326.png)

##TAMPILAN DI DATABASE

![Tampilan Setelah simpan di Database](Screenshot%202026-12-16%20005402.png)
