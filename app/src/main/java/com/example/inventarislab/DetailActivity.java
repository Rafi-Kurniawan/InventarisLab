package com.example.inventarislab;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.inventarislab.model.Alat;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ALAT = "extra_alat";

    private Alat alat;
    private ImageView imgFoto;
    private TextView tvNama, tvDeskripsi, tvMerk, tvGaransi, tvTahun, tvJumlah, tvUmur;
    private Chip chipStatus, chipKondisi, chipLokasi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        imgFoto = findViewById(R.id.img_detail_foto);
        tvNama = findViewById(R.id.tv_detail_nama);
        tvDeskripsi = findViewById(R.id.tv_detail_deskripsi);
        tvMerk = findViewById(R.id.tv_detail_merk);
        tvGaransi = findViewById(R.id.tv_detail_garansi);
        tvTahun = findViewById(R.id.tv_detail_tahun);
        tvJumlah = findViewById(R.id.tv_detail_jumlah);
        tvUmur = findViewById(R.id.tv_detail_umur);
        chipStatus = findViewById(R.id.chip_detail_status);
        chipKondisi = findViewById(R.id.chip_detail_kondisi);
        chipLokasi = findViewById(R.id.chip_detail_lokasi);

        MaterialButton btnEdit = findViewById(R.id.btn_detail_edit);
        MaterialButton btnHapus = findViewById(R.id.btn_detail_hapus);

        if (getIntent() != null && getIntent().hasExtra(EXTRA_ALAT)) {
            alat = (Alat) getIntent().getSerializableExtra(EXTRA_ALAT);
        }

        if (alat != null) {
            displayAlatDetail();
        } else {
            Toast.makeText(this, "Data alat tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, FormActivity.class);
            intent.putExtra(FormActivity.EXTRA_ALAT, alat);
            startActivity(intent);
            finish();
        });

        btnHapus.setOnClickListener(v -> confirmDelete());
    }

    private void displayAlatDetail() {
        tvNama.setText(alat.getNamaAlat());
        tvDeskripsi.setText(alat.getDeskripsi() != null && !alat.getDeskripsi().isEmpty() ? alat.getDeskripsi() : "-");
        tvMerk.setText(alat.getMerk() != null && !alat.getMerk().isEmpty() ? alat.getMerk() : "-");
        tvGaransi.setText(alat.getGaransi() != null && !alat.getGaransi().isEmpty() ? alat.getGaransi() : "-");
        tvTahun.setText(String.valueOf(alat.getTahunBeli()));
        tvJumlah.setText(alat.getJumlahUnit() + " Unit");
        tvUmur.setText(alat.getUmurAlat() + " Tahun");

        String status = alat.getStatus();
        chipStatus.setText("● " + status);
        
        chipLokasi.setText(alat.getLokasi());
        String kondisi = alat.getKondisi();
        chipKondisi.setText("Kondisi: " + kondisi);
        
        if ("Baik".equalsIgnoreCase(kondisi)) {
            chipKondisi.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#E8F5E9")));
            chipKondisi.setTextColor(Color.parseColor("#388E3C"));
        } else if ("Rusak Ringan".equalsIgnoreCase(kondisi)) {
            chipKondisi.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
            chipKondisi.setTextColor(Color.parseColor("#F57C00"));
        } else {
            chipKondisi.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
            chipKondisi.setTextColor(Color.parseColor("#D32F2F"));
        }

        int bgColorRes;
        int textColorRes;
        switch (status) {
            case "Habis":
                bgColorRes = R.color.status_habis_bg;
                textColorRes = R.color.status_habis_text;
                break;
            case "Terbatas":
                bgColorRes = R.color.status_terbatas_bg;
                textColorRes = R.color.status_terbatas_text;
                break;
            case "Tersedia":
            default:
                bgColorRes = R.color.status_tersedia_bg;
                textColorRes = R.color.status_tersedia_text;
                break;
        }

        chipStatus.setChipBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(this, bgColorRes)));
        chipStatus.setTextColor(ContextCompat.getColor(this, textColorRes));

        Glide.with(this)
                .load(alat.getFotoUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .centerCrop()
                .into(imgFoto);
    }

    private void confirmDelete() {
        String message = String.format(getString(R.string.dialog_hapus_message), alat.getNamaAlat());
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_hapus_title)
                .setMessage(message)
                .setPositiveButton(R.string.btn_hapus, (dialog, which) -> deleteAlat())
                .setNegativeButton(R.string.dialog_batal, null)
                .show();
    }

    private void deleteAlat() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, ApiConfig.URL_DELETE,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        boolean success = jsonObject.optBoolean("success", false);
                        String message = jsonObject.optString("message", "Gagal hapus data");

                        if (success) {
                            Toast.makeText(DetailActivity.this, getString(R.string.toast_hapus_sukses), Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(DetailActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(DetailActivity.this, "Terjadi kesalahan pada server", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(DetailActivity.this, getString(R.string.toast_koneksi_gagal), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(alat.getId()));
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }
}
