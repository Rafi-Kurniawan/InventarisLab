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
        String deskripsiStr = etDeskripsi.getText() != null ? etDeskripsi.getText().toString().trim() : "";
        String merkStr = etMerk.getText() != null ? etMerk.getText().toString().trim() : "";
        String garansiStr = etGaransi.getText() != null ? etGaransi.getText().toString().trim() : "";
        String tahunStr = etTahun.getText() != null ? etTahun.getText().toString().trim() : "";
        String jumlahStr = etJumlah.getText() != null ? etJumlah.getText().toString().trim() : "";
        String kondisiStr = actvKondisi.getText() != null ? actvKondisi.getText().toString().trim() : "Baik";
        String lokasiStr = actvLokasi.getText() != null ? actvLokasi.getText().toString().trim() : "Lab Utama";

        boolean isValid = true;
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        if (namaStr.length() < 3 || namaStr.length() > 100) {
            tilNama.setError("Nama alat wajib diisi (min. 3 karakter)");
            isValid = false;
        }

        int tahunBeli = 0;
        try {
            tahunBeli = Integer.parseInt(tahunStr);
            if (tahunBeli < 1990 || tahunBeli > currentYear) {
                tilTahun.setError("Tahun beli harus antara 1990 dan " + currentYear);
                isValid = false;
            }
        } catch (NumberFormatException e) {
            tilTahun.setError("Tahun beli harus berupa angka 4 digit");
            isValid = false;
        }

        int jumlahUnit = -1;
        try {
            jumlahUnit = Integer.parseInt(jumlahStr);
            if (jumlahUnit < 0 || jumlahUnit > 9999) {
                tilJumlah.setError("Jumlah unit harus angka 0 atau lebih");
                isValid = false;
            }
        } catch (NumberFormatException e) {
            tilJumlah.setError("Jumlah unit harus berupa angka");
            isValid = false;
        }

        if (!isEditMode && selectedBitmap == null) {
            Toast.makeText(this, "Silakan ambil atau pilih foto alat", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) return;

        // Perform Upload Request
        setLoadingState(true);

        String url = isEditMode ? ApiConfig.URL_UPDATE : ApiConfig.URL_CREATE;

        final String finalNama = namaStr;
        final String finalDeskripsi = deskripsiStr;
        final String finalMerk = merkStr;
        final String finalGaransi = garansiStr;
        final int finalTahun = tahunBeli;
        final int finalJumlah = jumlahUnit;
        final String finalKondisi = kondisiStr;
        final String finalLokasi = lokasiStr;

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                Request.Method.POST,
                url,
                response -> {
                    setLoadingState(false);
                    try {
                        String jsonString = new String(response.data);
                        JSONObject jsonObject = new JSONObject(jsonString);
                        boolean success = jsonObject.optBoolean("success", false);
                        String message = jsonObject.optString("message", "Terjadi kesalahan");

                        if (success) {
                            String toastMsg = isEditMode ? getString(R.string.toast_update_sukses) : getString(R.string.toast_simpan_sukses);
                            Toast.makeText(FormActivity.this, toastMsg, Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(FormActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(FormActivity.this, "Respons server bukan JSON valid", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    setLoadingState(false);
                    Toast.makeText(FormActivity.this, getString(R.string.toast_koneksi_gagal), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                if (isEditMode && editAlat != null) {
                    params.put("id", String.valueOf(editAlat.getId()));
                }
                params.put("nama_alat", finalNama);
                params.put("deskripsi", finalDeskripsi);
                params.put("merk", finalMerk);
                params.put("garansi", finalGaransi);
                params.put("tahun_beli", String.valueOf(finalTahun));
                params.put("jumlah_unit", String.valueOf(finalJumlah));
                params.put("kondisi", finalKondisi);
                params.put("lokasi", finalLokasi);
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                if (selectedBitmap != null) {
                    long imageName = System.currentTimeMillis();
                    params.put("foto_alat", new DataPart("foto_" + imageName + ".jpg", getFileDataFromDrawable(selectedBitmap), "image/jpeg"));
                }
                return params;
            }
        };

        multipartRequest.setRetryPolicy(new DefaultRetryPolicy(
                30000,
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(multipartRequest);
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
