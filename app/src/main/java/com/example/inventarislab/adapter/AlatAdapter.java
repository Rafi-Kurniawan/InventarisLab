package com.example.inventarislab.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.inventarislab.R;
import com.example.inventarislab.model.Alat;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class AlatAdapter extends RecyclerView.Adapter<AlatAdapter.AlatViewHolder> implements Filterable {

    public interface OnItemClickListener {
        void onItemClick(Alat alat);
        void onEditClick(Alat alat);
        void onDeleteClick(Alat alat);
    }

    private final Context context;
    private List<Alat> listAlatFull;
    private List<Alat> listAlatFiltered;
    private final OnItemClickListener listener;
    private String currentStatusFilter = "Semua";

    public AlatAdapter(Context context, List<Alat> listAlat, OnItemClickListener listener) {
        this.context = context;
        this.listAlatFull = new ArrayList<>(listAlat);
        this.listAlatFiltered = new ArrayList<>(listAlat);
        this.listener = listener;
    }

    public void updateData(List<Alat> newList) {
        this.listAlatFull = new ArrayList<>(newList);
        applyCurrentFilters();
    }

    public void setStatusFilter(String status) {
        this.currentStatusFilter = status;
        applyCurrentFilters();
    }

    private void applyCurrentFilters() {
        List<Alat> temp = new ArrayList<>();
        for (Alat item : listAlatFull) {
            if ("Semua".equalsIgnoreCase(currentStatusFilter) || item.getStatus().equalsIgnoreCase(currentStatusFilter)) {
                temp.add(item);
            }
        }
        this.listAlatFiltered = temp;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AlatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_alat, parent, false);
        return new AlatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlatViewHolder holder, int position) {
        Alat alat = listAlatFiltered.get(position);

        holder.tvNamaAlat.setText(alat.getNamaAlat());
        holder.tvLokasi.setText(alat.getLokasi());
        holder.tvJumlahUnit.setText("Jumlah: " + alat.getJumlahUnit() + " unit");

        // Set status chip label & colors (PRD section 7 FR-06)
        String status = alat.getStatus();
        holder.chipStatus.setText("● " + status);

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

        holder.chipStatus.setChipBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(context, bgColorRes)));
        holder.chipStatus.setTextColor(ContextCompat.getColor(context, textColorRes));
        
        // Kondisi Badge
        String kondisi = alat.getKondisi();
        holder.chipKondisi.setText(kondisi);
        if ("Baik".equalsIgnoreCase(kondisi)) {
            holder.chipKondisi.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#E8F5E9")));
            holder.chipKondisi.setTextColor(Color.parseColor("#388E3C"));
        } else if ("Rusak Ringan".equalsIgnoreCase(kondisi)) {
            holder.chipKondisi.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
            holder.chipKondisi.setTextColor(Color.parseColor("#F57C00"));
        } else {
            holder.chipKondisi.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
            holder.chipKondisi.setTextColor(Color.parseColor("#D32F2F"));
        }

        // Glide Image Loading with placeholder and error fallbacks
        Glide.with(context)
                .load(alat.getFotoUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .centerCrop()
                .into(holder.imgFotoAlat);

        // Click Listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(alat);
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(alat);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(alat);
        });
    }

    @Override
    public int getItemCount() {
        return listAlatFiltered.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String charString = constraint.toString().toLowerCase().trim();
                List<Alat> filteredList = new ArrayList<>();

                if (charString.isEmpty()) {
                    for (Alat item : listAlatFull) {
                        if ("Semua".equalsIgnoreCase(currentStatusFilter) || item.getStatus().equalsIgnoreCase(currentStatusFilter)) {
                            filteredList.add(item);
                        }
                    }
                } else {
                    for (Alat item : listAlatFull) {
                        boolean matchesQuery = item.getNamaAlat().toLowerCase().contains(charString);
                        boolean matchesStatus = "Semua".equalsIgnoreCase(currentStatusFilter) || item.getStatus().equalsIgnoreCase(currentStatusFilter);
                        if (matchesQuery && matchesStatus) {
                            filteredList.add(item);
                        }
                    }
                }

                FilterResults filterResults = new FilterResults();
                filterResults.values = filteredList;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                listAlatFiltered = (ArrayList<Alat>) results.values;
                notifyDataSetChanged();
            }
        };
    }

    public static class AlatViewHolder extends RecyclerView.ViewHolder {
        ImageView imgFotoAlat;
        TextView tvNamaAlat, tvLokasi, tvJumlahUnit;
        Chip chipStatus, chipKondisi;
        ImageButton btnEdit, btnDelete;

        public AlatViewHolder(@NonNull View itemView) {
            super(itemView);
            imgFotoAlat = itemView.findViewById(R.id.img_foto_alat);
            tvNamaAlat = itemView.findViewById(R.id.tv_nama_alat);
            tvLokasi = itemView.findViewById(R.id.tv_lokasi);
            tvJumlahUnit = itemView.findViewById(R.id.tv_jumlah_unit);
            chipStatus = itemView.findViewById(R.id.chip_status);
            chipKondisi = itemView.findViewById(R.id.chip_kondisi);
            btnEdit = itemView.findViewById(R.id.btn_edit_item);
            btnDelete = itemView.findViewById(R.id.btn_delete_item);
        }
    }
}
