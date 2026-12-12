package com.example.inventarislab;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.inventarislab.adapter.AlatAdapter;
import com.example.inventarislab.model.Alat;
import com.example.inventarislab.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvAlat;
    private AlatAdapter adapter;
    private List<Alat> listAlat = new ArrayList<>();

    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMessage, tvDashTotal, tvDashBaik, tvDashRusak;
    private SearchView searchView;
    private ChipGroup chipGroupFilter;
    private SessionManager session;

    private ActivityResultLauncher<Intent> formLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Verifikasi Sesi
        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle("Halo, " + session.getNama());
        }

        rvAlat = findViewById(R.id.rv_alat);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        progressBar = findViewById(R.id.progress_bar);
        layoutEmpty = findViewById(R.id.layout_empty);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        tvDashTotal = findViewById(R.id.tv_dash_total);
        tvDashBaik = findViewById(R.id.tv_dash_baik);
        tvDashRusak = findViewById(R.id.tv_dash_rusak);
        searchView = findViewById(R.id.search_view);
        chipGroupFilter = findViewById(R.id.chip_group_filter);
        FloatingActionButton fabTambah = findViewById(R.id.fab_tambah);

        rvAlat.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AlatAdapter(this, listAlat, new AlatAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Alat alat) {
                Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_ALAT, alat);
                startActivity(intent);
            }

            @Override
            public void onEditClick(Alat alat) {
                Intent intent = new Intent(MainActivity.this, FormActivity.class);
                intent.putExtra(FormActivity.EXTRA_ALAT, alat);
                formLauncher.launch(intent);
            }

            @Override
            public void onDeleteClick(Alat alat) {
                confirmDeleteAlat(alat);
            }
        });
        rvAlat.setAdapter(adapter);

        formLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadAlatData();
                    }
                }
        );

        fabTambah.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormActivity.class);
            formLauncher.launch(intent);
        });

        swipeRefresh.setOnRefreshListener(this::loadAlatData);

        setupSearchView();
        setupStatusFilter();

        loadAlatData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAlatData();
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                checkEmptyState();
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                rvAlat.postDelayed(() -> checkEmptyState(), 100);
                return false;
            }
        });
    }

    private void setupStatusFilter() {
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chip_filter_semua) {
                adapter.setStatusFilter("Semua");
            } else if (checkedId == R.id.chip_filter_tersedia) {
                adapter.setStatusFilter("Tersedia");
            } else if (checkedId == R.id.chip_filter_terbatas) {
                adapter.setStatusFilter("Terbatas");
            } else if (checkedId == R.id.chip_filter_habis) {
                adapter.setStatusFilter("Habis");
            }
            checkEmptyState();
        });
    }

    private void loadAlatData() {
        if (!swipeRefresh.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }

        StringRequest stringRequest = new StringRequest(Request.Method.GET, ApiConfig.URL_READ,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        boolean success = jsonObject.optBoolean("success", false);
                        if (success) {
                            JSONArray dataArray = jsonObject.optJSONArray("data");
                            listAlat.clear();
                            if (dataArray != null) {
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject item = dataArray.getJSONObject(i);
                                    Alat alat = new Alat(
                                            item.getInt("id"),
                                            item.getString("nama_alat"),
                                            item.optString("deskripsi", ""),
                                            item.optString("merk", ""),
                                            item.optString("garansi", ""),
                                            item.getInt("tahun_beli"),
                                            item.getInt("jumlah_unit"),
                                            item.optString("kondisi", "Baik"),
                                            item.optString("lokasi", "Lab Utama"),
                                            item.getString("foto_alat"),
                                            item.optString("foto_url", ApiConfig.URL_UPLOADS + item.getString("foto_alat"))
                                    );
                                    listAlat.add(alat);
                                }
                            }
                            adapter.updateData(listAlat);
                            updateDashboardStats();
                            checkEmptyState();
                        } else {
                            Toast.makeText(MainActivity.this, jsonObject.optString("message", "Gagal memuat data"), Toast.LENGTH_SHORT).show();
                            checkEmptyState();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(MainActivity.this, "Respons server bukan JSON valid", Toast.LENGTH_SHORT).show();
                        checkEmptyState();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(MainActivity.this, getString(R.string.toast_koneksi_gagal), Toast.LENGTH_LONG).show();
                    checkEmptyState();
                }
        );

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    private void updateDashboardStats() {
        int total = listAlat.size();
        int baik = 0;
        int rusak = 0;
        for (Alat alat : listAlat) {
            if ("Baik".equalsIgnoreCase(alat.getKondisi())) {
                baik++;
            } else {
                rusak++;
            }
        }
        tvDashTotal.setText(String.valueOf(total));
        tvDashBaik.setText(String.valueOf(baik));
        tvDashRusak.setText(String.valueOf(rusak));
    }

    private void checkEmptyState() {
        if (adapter.getItemCount() == 0) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvAlat.setVisibility(View.GONE);
            CharSequence query = searchView.getQuery();
            if (query != null && query.length() > 0) {
                tvEmptyMessage.setText("Alat '" + query + "' tidak ditemukan");
            } else {
                tvEmptyMessage.setText(R.string.empty_state_text);
            }
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvAlat.setVisibility(View.VISIBLE);
        }
    }

    private void confirmDeleteAlat(Alat alat) {
        String message = String.format(getString(R.string.dialog_hapus_message), alat.getNamaAlat());
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_hapus_title)
                .setMessage(message)
                .setPositiveButton(R.string.btn_hapus, (dialog, which) -> deleteAlat(alat.getId()))
                .setNegativeButton(R.string.dialog_batal, null)
                .show();
    }

    private void deleteAlat(int id) {
        progressBar.setVisibility(View.VISIBLE);
        StringRequest stringRequest = new StringRequest(Request.Method.POST, ApiConfig.URL_DELETE,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        boolean success = jsonObject.optBoolean("success", false);
                        String message = jsonObject.optString("message", "Gagal menghapus data");

                        if (success) {
                            Toast.makeText(MainActivity.this, getString(R.string.toast_hapus_sukses), Toast.LENGTH_SHORT).show();
                            loadAlatData();
                        } else {
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(MainActivity.this, "Terjadi kesalahan pada server", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, getString(R.string.toast_koneksi_gagal), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            session.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
