package com.example.pascarehab;

public class LatihanModel {
    private String judul;
    private String kategori;
    private String videoId;
    private int status; // 0 = Belum, 1 = Selesai

    public LatihanModel(String judul, String kategori, String videoId, int status) {
        this.judul = judul;
        this.kategori = kategori;
        this.videoId = videoId;
        this.status = status;
    }

    public String getJudul() {
        return judul;
    }

    public String getKategori() {
        return kategori;
    }

    public String getVideoId() {
        return videoId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}