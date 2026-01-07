package com.example.pascarehab;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color; // Import untuk warna
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView; // Import CardView
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;

public class LatihanAdapter extends RecyclerView.Adapter<LatihanAdapter.MyViewHolder> {

    private Context context;
    private ArrayList<LatihanModel> listLatihan;

    public LatihanAdapter(Context context, ArrayList<LatihanModel> listLatihan) {
        this.context = context;
        this.listLatihan = listLatihan;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_latihan, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        LatihanModel latihan = listLatihan.get(position);

        holder.tvJudul.setText(latihan.getJudul());

        // --- LOGIKA GANTI WARNA BACKGROUND ---
        if (latihan.getStatus() == 1) {
            // Jika SUDAH ditonton -> Warna Hijau Gelap (biar tulisan putih tetap terbaca)
            holder.cardView.setCardBackgroundColor(Color.parseColor("#1B5E20"));
        } else {
            // Jika BELUM ditonton -> Warna Abu Gelap (Original)
            holder.cardView.setCardBackgroundColor(Color.parseColor("#2C2C2C"));
        }

        String videoId = latihan.getVideoId();
        String thumbnailUrl = "https://img.youtube.com/vi/" + videoId + "/mqdefault.jpg";

        Glide.with(context)
                .load(thumbnailUrl)
                .placeholder(android.R.color.darker_gray)
                .into(holder.imgThumbnail);

        holder.itemView.setOnClickListener(v -> {
            // 1. Update Database
            DatabaseHelper db = new DatabaseHelper(context);
            db.tandaiSudahDibuka(videoId);
            db.close();

            // 2. Update Progress Bar di MainActivity
            if (context instanceof MainActivity) {
                ((MainActivity) context).updateProgressHarian();
            }

            // 3. UBAH WARNA LANGSUNG (Efek Instan)
            holder.cardView.setCardBackgroundColor(Color.parseColor("#1B5E20"));
            latihan.setStatus(1); // Update model di memori agar kalau discroll tidak balik abu-abu

            // 4. Buka YouTube
            Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + videoId));
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.youtube.com/watch?v=" + videoId));
            try {
                context.startActivity(appIntent);
            } catch (Exception e) {
                context.startActivity(webIntent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listLatihan.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvJudul;
        ImageView imgThumbnail;
        CardView cardView; // Tambahkan variabel CardView

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJudul = itemView.findViewById(R.id.tvJudul);
            imgThumbnail = itemView.findViewById(R.id.imgThumbnail);
            // Hubungkan dengan ID yang baru kita buat di Langkah 1
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}