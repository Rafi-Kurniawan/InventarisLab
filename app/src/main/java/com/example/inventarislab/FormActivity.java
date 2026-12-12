package com.example.inventarislab;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.inventarislab.model.Alat;
import com.example.inventarislab.network.VolleyMultipartRequest;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class FormActivity extends AppCompatActivity {

    public static final String EXTRA_ALAT = "extra_alat";

    private ImageView imgPreview;
    private TextView tvPhotoHint;
    private TextInputLayout tilNama, tilTahun, tilJumlah, tilKondisi, tilLokasi;
    private TextInputEditText etNama, etDeskripsi, etMerk, etGaransi, etTahun, etJumlah;
    private MaterialAutoCompleteTextView actvKondisi, actvLokasi;
    private MaterialButton btnKamera, btnGaleri, btnSimpan;
    private ProgressBar progressBar;

    private Alat editAlat = null;
    private boolean isEditMode = false;

    private Uri cameraPhotoUri = null;
    private Bitmap selectedBitmap = null;

    // Launchers
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_form);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        imgPreview = findViewById(R.id.img_preview);
        tvPhotoHint = findViewById(R.id.tv_photo_hint);
        tilNama = findViewById(R.id.til_nama_alat);
        tilTahun = findViewById(R.id.til_tahun_beli);
        tilJumlah = findViewById(R.id.til_jumlah_unit);
        tilKondisi = findViewById(R.id.til_kondisi);
        tilLokasi = findViewById(R.id.til_lokasi);
        
        etNama = findViewById(R.id.et_nama_alat);
        etDeskripsi = findViewById(R.id.et_deskripsi);
        etMerk = findViewById(R.id.et_merk);
        etGaransi = findViewById(R.id.et_garansi);
        etTahun = findViewById(R.id.et_tahun_beli);
        etJumlah = findViewById(R.id.et_jumlah_unit);
        actvKondisi = findViewById(R.id.actv_kondisi);
        actvLokasi = findViewById(R.id.actv_lokasi);
        btnKamera = findViewById(R.id.btn_kamera);
        btnGaleri = findViewById(R.id.btn_galeri);
        btnSimpan = findViewById(R.id.btn_simpan);
        progressBar = findViewById(R.id.progress_bar_form);

        // Check Intent Mode (Create vs Edit)
        if (getIntent() != null && getIntent().hasExtra(EXTRA_ALAT)) {
            editAlat = (Alat) getIntent().getSerializableExtra(EXTRA_ALAT);
            if (editAlat != null) {
                isEditMode = true;
                toolbar.setTitle(R.string.title_edit_alat);
                populateFormWithData(editAlat);
            }
        }

        setupLaunchers();

        btnKamera.setOnClickListener(v -> checkCameraPermissionAndOpen());
        btnGaleri.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        btnSimpan.setOnClickListener(v -> saveAlatData());
        
        setupDropdowns();
    }
    
    private void setupDropdowns() {
        String[] arrKondisi = getResources().getStringArray(R.array.kondisi_array);
        ArrayAdapter<String> adapterKondisi = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, arrKondisi);
        actvKondisi.setAdapter(adapterKondisi);
        if(!isEditMode) actvKondisi.setText(arrKondisi[0], false);

        String[] arrLokasi = getResources().getStringArray(R.array.lokasi_array);
        ArrayAdapter<String> adapterLokasi = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, arrLokasi);
        actvLokasi.setAdapter(adapterLokasi);
        if(!isEditMode) actvLokasi.setText(arrLokasi[0], false);
    }

    private void populateFormWithData(Alat alat) {
        etNama.setText(alat.getNamaAlat());
        etDeskripsi.setText(alat.getDeskripsi());
        etMerk.setText(alat.getMerk());
        etGaransi.setText(alat.getGaransi());
        etTahun.setText(String.valueOf(alat.getTahunBeli()));
        etJumlah.setText(String.valueOf(alat.getJumlahUnit()));
        actvKondisi.setText(alat.getKondisi(), false);
        actvLokasi.setText(alat.getLokasi(), false);
        tvPhotoHint.setVisibility(View.GONE);

        Glide.with(this)
                .load(alat.getFotoUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .centerCrop()
                .into(imgPreview);
    }

    private void setupLaunchers() {
        // Camera picture result launcher
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && cameraPhotoUri != null) {
                        loadAndCompressBitmapFromUri(cameraPhotoUri);
                    } else {
                        Toast.makeText(FormActivity.this, R.string.toast_batal_foto, Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Gallery picker launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        loadAndCompressBitmapFromUri(uri);
                    } else {
                        Toast.makeText(FormActivity.this, R.string.toast_batal_foto, Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Camera permission launcher
        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openCamera();
                    } else {
                        Toast.makeText(FormActivity.this, "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        try {
            File photoFile = new File(getCacheDir(), "temp_photo_" + System.currentTimeMillis() + ".jpg");
            cameraPhotoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );
            takePictureLauncher.launch(cameraPhotoUri);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal menyiapkan tempat foto: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadAndCompressBitmapFromUri(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            Bitmap original = BitmapFactory.decodeStream(is);
            if (is != null) is.close();

            if (original != null) {
                // Resize if bitmap exceeds max dimension of 1024px
                selectedBitmap = getResizedBitmap(original, 1024);
                imgPreview.setImageBitmap(selectedBitmap);
                tvPhotoHint.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Gagal memuat gambar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

    private byte[] getFileDataFromDrawable(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

    private void saveAlatData() {
        // Reset errors
        tilNama.setError(null);
        tilTahun.setError(null);
        tilJumlah.setError(null);

        String namaStr = etNama.getText() != null ? etNama.getText().toString().trim() : "";
        String tahunStr = etTahun.getText() != null ? etTahun.getText().toString().trim() : "";
        String jumlahStr = etJumlah.getText() != null ? etJumlah.getText().toString().trim() : "";
        String kondisiStr = actvKondisi.getText() != null ? actvKondisi.getText().toString().trim() : "Baik";
        String lokasiStr = actvLokasi.getText() != null ? actvLokasi.getText().toString().trim() : "Lab Utama";

        // TODO (Orang 3): 1. Lakukan validasi semua form (tidak boleh kosong, format benar)
        // TODO (Orang 3): 2. Cek apakah ini mode Edit atau Tambah (untuk set url API_CREATE atau API_UPDATE)
        // TODO (Orang 3): 3. Buat instance VolleyMultipartRequest
        // TODO (Orang 3): 4. Kirim teks melalui getParams()
        // TODO (Orang 3): 5. Kirim foto melalui getByteData() menggunakan method getFileDataFromDrawable
        
        Toast.makeText(this, "Fitur Simpan/Upload belum diimplementasi (Tugas Orang 3)", Toast.LENGTH_SHORT).show();
    }

    private void setLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSimpan.setEnabled(false);
            btnKamera.setEnabled(false);
            btnGaleri.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            btnSimpan.setEnabled(true);
            btnKamera.setEnabled(true);
            btnGaleri.setEnabled(true);
        }
    }
}
