package com.example.pascarehab;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor; // <--- PENTING: Import ini ditambahkan
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // nama databasenya
    private static final String DATABASE_NAME = "RehabStroke.db";

    private static final int DATABASE_VERSION = 5;

    // --- TABEL LATIHAN ---
    public static final String TABLE_LATIHAN = "Daftar_Latihan";
    public static final String COL_ID_LATIHAN = "id_latihan";
    public static final String COL_JUDUL = "judul_latihan";
    public static final String COL_KATEGORI = "kategori";
    public static final String COL_DURASI = "durasi_menit";
    public static final String COL_VIDEO_ID = "video_id";
    public static final String COL_DESKRIPSI = "deskripsi_singkat";
    // 1. KOLOM BARU: Status (0=Belum, 1=Sudah)
    public static final String COL_STATUS = "sudah_dibuka";

    // Query Buat Tabel Latihan (DITAMBAH KOLOM STATUS)
    private static final String CREATE_TABLE_LATIHAN = "CREATE TABLE " + TABLE_LATIHAN + " (" +
            COL_ID_LATIHAN + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_JUDUL + " TEXT, " +
            COL_KATEGORI + " TEXT, " +
            COL_DURASI + " INTEGER, " +
            COL_VIDEO_ID + " TEXT, " +
            COL_DESKRIPSI + " TEXT, " +
            COL_STATUS + " INTEGER DEFAULT 0);"; // Default 0 (Belum dibuka)

    // --- TABEL RIWAYAT ---
    public static final String TABLE_RIWAYAT = "Riwayat_Latihan";
    private static final String CREATE_TABLE_RIWAYAT = "CREATE TABLE " + TABLE_RIWAYAT + " (" +
            "id_riwayat INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "id_latihan INTEGER, " +
            "tanggal_latihan DATETIME DEFAULT CURRENT_TIMESTAMP, " +
            "status_selesai TEXT, " +
            "catatan TEXT);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Buat Tabel Latihan
        db.execSQL(CREATE_TABLE_LATIHAN);
        // 2. Buat Tabel Riwayat
        db.execSQL(CREATE_TABLE_RIWAYAT);
        // 3. Isi data dummy
        isiDataAwal(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Hapus tabel lama jika versi berubah
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LATIHAN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RIWAYAT);
        // Buat ulang
        onCreate(db);
    }

    // --- FUNGSI BARU 1: Tandai video sudah dibuka ---
    public void tandaiSudahDibuka(String videoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, 1); // Set jadi 1 (Sudah)

        // Update baris yang video_id nya cocok
        db.update(TABLE_LATIHAN, values, COL_VIDEO_ID + " = ?", new String[]{videoId});
    }

    // --- FUNGSI BARU 2: Hitung Progress (kembalikan int array) ---
    // Hasil[0] = Jumlah Selesai, Hasil[1] = Total Video
    public int[] getHitungProgress() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Hitung Total Video
        Cursor cursorTotal = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_LATIHAN, null);
        cursorTotal.moveToFirst();
        int total = cursorTotal.getInt(0);
        cursorTotal.close();

        // Hitung Video yang sudah dibuka (status = 1)
        Cursor cursorSelesai = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_LATIHAN + " WHERE " + COL_STATUS + " = 1", null);
        cursorSelesai.moveToFirst();
        int selesai = cursorSelesai.getInt(0);
        cursorSelesai.close();

        return new int[]{selesai, total};
    }

    // Fungsi untuk mengisi data awal
    private void isiDataAwal(SQLiteDatabase db) {
        ContentValues values = new ContentValues();

        // 1. TANGAN -> TUBUH ATAS
        values.put(COL_JUDUL, "Latihan Menggenggam Bola");
        values.put(COL_KATEGORI, "Tubuh Atas");
        values.put(COL_DURASI, 15);
        values.put(COL_VIDEO_ID, "fJ9rUzIMcZQ");
        values.put(COL_DESKRIPSI, "Remas bola karet lunak.");
        db.insert(TABLE_LATIHAN, null, values);

        // 2. KAKI -> TUBUH BAWAH
        values.clear();
        values.put(COL_JUDUL, "Latihan Angkat Kaki");
        values.put(COL_KATEGORI, "Tubuh Bawah");
        values.put(COL_DURASI, 20);
        values.put(COL_VIDEO_ID, "k3Vfj-e1Ma4");
        values.put(COL_DESKRIPSI, "Angkat kaki setinggi lutut.");
        db.insert(TABLE_LATIHAN, null, values);

        // 3. WICARA -> TUBUH ATAS (Karena di kepala/mulut)
        values.clear();
        values.put(COL_JUDUL, "Latihan Vokal A-I-U-E-O");
        values.put(COL_KATEGORI, "Tubuh Atas");
        values.put(COL_DURASI, 10);
        values.put(COL_VIDEO_ID, "dQw4w9WgXcQ");
        values.put(COL_DESKRIPSI, "Ucapkan huruf vokal.");
        db.insert(TABLE_LATIHAN, null, values);

        // 4. PERNAFASAN -> TUBUH ATAS
        values.clear();
        values.put(COL_JUDUL, "Senam Otot Pernafasan");
        values.put(COL_KATEGORI, "Tubuh Atas");
        values.put(COL_DURASI, 10);
        values.put(COL_VIDEO_ID, "8Wow0tjOvxg");
        values.put(COL_DESKRIPSI, "Latihan nafas dalam.");
        db.insert(TABLE_LATIHAN, null, values);

        // 5. TANGAN -> TUBUH ATAS
        values.clear();
        values.put(COL_JUDUL, "Senam Otot Tangan");
        values.put(COL_KATEGORI, "Tubuh Atas");
        values.put(COL_DURASI, 10);
        values.put(COL_VIDEO_ID, "6fmRly1LL8w");
        values.put(COL_DESKRIPSI, "Agar tangan kembali normal.");
        db.insert(TABLE_LATIHAN, null, values);

        // 6. WAJAH -> TUBUH ATAS
        values.clear();
        values.put(COL_JUDUL, "Senam Otot Wajah");
        values.put(COL_KATEGORI, "Tubuh Atas");
        values.put(COL_DURASI, 10);
        values.put(COL_VIDEO_ID, "ZIPCptw_Otg");
        values.put(COL_DESKRIPSI, "Senam wajah.");
        db.insert(TABLE_LATIHAN, null, values);
    }
}