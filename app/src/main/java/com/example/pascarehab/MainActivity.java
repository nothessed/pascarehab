package com.example.pascarehab;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import androidx.appcompat.app.AlertDialog;


public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    DatabaseHelper myDB;
    ArrayList<LatihanModel> listLatihan;
    LatihanAdapter customAdapter;

    ProgressBar progressBar;
    TextView tvProgress;

    // Variabel Tombol Filter
    Button btnSemua, btnAtas, btnBawah;


    Button btnSOS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Kenalkan Komponen
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvProgress = findViewById(R.id.tvProgress);

        btnSemua = findViewById(R.id.btnFilterSemua);
        btnAtas = findViewById(R.id.btnFilterAtas);
        btnBawah = findViewById(R.id.btnFilterBawah);

        btnSOS = findViewById(R.id.btnSOS);

        // 2. Setup Database
        myDB = new DatabaseHelper(this);
        listLatihan = new ArrayList<>();

        // 3. Setup RecyclerView
        customAdapter = new LatihanAdapter(this, listLatihan);
        recyclerView.setAdapter(customAdapter);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        // 4. Tampilkan SEMUA data saat pertama buka
        tampilkanData("Semua");
        updateProgressHarian();

        // --- LOGIKA KLIK TOMBOL FILTER ---

        btnSemua.setOnClickListener(v -> {
            tampilkanData("Semua");
            aturWarnaTombol(btnSemua, btnAtas, btnBawah);
        });

        btnAtas.setOnClickListener(v -> {
            tampilkanData("Tubuh Atas");
            aturWarnaTombol(btnAtas, btnSemua, btnBawah);
        });

        btnBawah.setOnClickListener(v -> {
            tampilkanData("Tubuh Bawah");
            aturWarnaTombol(btnBawah, btnSemua, btnAtas);
        });

        btnSOS.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
            String emergencyNumber = prefs.getString("emergency_number", null);

            if (emergencyNumber == null) {
                mintaNomorDarurat();
            } else {
                panggilNomor(emergencyNumber);
            }
        });
    }

    // --- FUNGSI UPDATE DATA BERDASARKAN KATEGORI ---
    void tampilkanData(String kategoriPilihan) {
        // 1. Bersihkan layar dulu
        listLatihan.clear();

        Cursor cursor;

        // 2. Cek user pilih apa
        if (kategoriPilihan.equals("Semua")) {
            // Ambil SEMUA data
            cursor = myDB.getReadableDatabase().rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_LATIHAN, null);
        } else {
            // Ambil data SESUAI KATEGORI SAJA
            cursor = myDB.getReadableDatabase().rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_LATIHAN + " WHERE " + DatabaseHelper.COL_KATEGORI + " = ?", new String[]{kategoriPilihan});
        }

        // 3. Masukkan hasil ke list
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "Data Kosong", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                String judul = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_JUDUL)); //fufu nigaa
                String kategori = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_KATEGORI));
                String videoId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_VIDEO_ID));

                // AMBIL STATUS DARI DATABASE
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STATUS));

                // Masukkan status ke dalam Model
                listLatihan.add(new LatihanModel(judul, kategori, videoId, status));
            }
        }
        cursor.close();

        // info Adapter ada dataSet new
        customAdapter.notifyDataSetChanged();
    }

    // Fungsi tambahan biar tombol yang aktif warnanya Hijau
    void aturWarnaTombol(Button aktif, Button mati1, Button mati2) {
        aktif.setBackgroundColor(Color.parseColor("#00E676")); // Hijau
        aktif.setTextColor(Color.BLACK);

        mati1.setBackgroundColor(Color.parseColor("#2C2C2C")); // Abu Gelap
        mati1.setTextColor(Color.WHITE);

        mati2.setBackgroundColor(Color.parseColor("#2C2C2C")); // Abu Gelap
        mati2.setTextColor(Color.WHITE);
    }

    public void updateProgressHarian() {
        int[] hasil = myDB.getHitungProgress();
        // Cek jika array hasil tidak kosong untuk menghindari error
        if (hasil != null && hasil.length >= 2) {
            progressBar.setMax(hasil[1]);
            progressBar.setProgress(hasil[0]);
            tvProgress.setText("Progress Mingguan: " + hasil[0] + " dari " + hasil[1] + " video");
        }
    }

    private void mintaNomorDarurat() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set Nomor Darurat");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Masukkan nomor darurat (contoh: 08123456789)");
        input.setPadding(50, 40, 50, 40);

        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String nomor = input.getText().toString().trim();

            if (!nomor.isEmpty()) {
                SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("emergency_number", nomor);
                editor.apply();

                Toast.makeText(this, "Nomor darurat disimpan!", Toast.LENGTH_SHORT).show();

                panggilNomor(nomor);
            } else {
                Toast.makeText(this, "Nomor tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void panggilNomor(String nomor) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + nomor));
        startActivity(intent);
    }
}