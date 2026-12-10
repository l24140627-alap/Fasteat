package com.tuinstituto.fasteat.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tuinstituto.fasteat.R;
import com.tuinstituto.fasteat.model.MenuItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    public interface OnAddClickListener {
        void onAddClick(MenuItem item);
    }

    private final List<MenuItem> items = new ArrayList<>();
    private final OnAddClickListener listener;

    public MenuAdapter(OnAddClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<MenuItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItem item = items.get(position);
        if (item == null) return;

        // Ajusta estos getters si en tu MenuItem.java tienen otro nombre:
        String nombre = item.getNombre() != null ? item.getNombre() : "Platillo sin nombre";
        double precio = item.getPrecio();
        boolean disponible = item.isDisponible();
        String imagenUrl = item.getImagenUrl();

        holder.tvNombrePlatillo.setText(nombre);
        holder.tvPrecioPlatillo.setText(String.format(Locale.getDefault(), "$%.2f", precio));
        holder.tvDisponibilidad.setText(disponible ? "Disponible" : "Agotado");
        holder.btnAgregar.setEnabled(disponible);

        int drawableRes = android.R.drawable.ic_menu_gallery;
        String idPlatillo = item.getId(); // Si tu MenuItem usa otro getter, cámbialo aquí

        if ("1".equals(idPlatillo)) {
            drawableRes = R.drawable.tacos;
        } else if ("2".equals(idPlatillo)) {
            drawableRes = R.drawable.ques;
        } else if ("3".equals(idPlatillo)) {
            drawableRes = R.drawable.torta;
        } else if ("4".equals(idPlatillo)) {
            drawableRes = R.drawable.agua;
        } else if ("5".equals(idPlatillo)) {
            drawableRes = R.drawable.cafe;
        }

        Glide.with(holder.itemView.getContext())
                .load(drawableRes)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.ivPlatillo);
        holder.btnAgregar.setOnClickListener(v -> {
            if (listener != null && disponible) {
                listener.onAddClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPlatillo;
        TextView tvNombrePlatillo;
        TextView tvPrecioPlatillo;
        TextView tvDisponibilidad;
        Button btnAgregar;

        MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPlatillo = itemView.findViewById(R.id.ivPlatillo);
            tvNombrePlatillo = itemView.findViewById(R.id.tvNombrePlatillo);
            tvPrecioPlatillo = itemView.findViewById(R.id.tvPrecioPlatillo);
            tvDisponibilidad = itemView.findViewById(R.id.tvDisponibilidad);
            btnAgregar = itemView.findViewById(R.id.btnAgregar);
        }
    }
}