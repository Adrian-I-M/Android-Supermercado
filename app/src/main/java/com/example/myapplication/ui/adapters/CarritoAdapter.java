package com.example.myapplication.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    public interface OnCarritoInteractionListener {
        void onCambiarCantidad(ItemCarrito item, int nuevaCantidad);
        void onEliminarItem(ItemCarrito item);
    }

    private List<ItemCarrito> listaCarrito = new ArrayList<>();
    private final OnCarritoInteractionListener listener;
    private final Locale localeEs = new Locale("es", "ES");

    public CarritoAdapter(OnCarritoInteractionListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<ItemCarrito> nuevaLista) {
        this.listaCarrito = nuevaLista != null ? nuevaLista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carrito, parent, false);
        return new CarritoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito item = listaCarrito.get(position);

        holder.tvNombre.setText(item.getNombre());
        holder.tvPrecioUnitario.setText(String.format(localeEs, "%.2f € / ud.", item.getPrecio()));
        holder.tvSubtotal.setText(String.format(localeEs, "Subtotal: %.2f €", item.getSubtotal()));
        holder.tvCantidad.setText(String.valueOf(item.getCantidad()));

        // Si prefieres bloquear en 1, descomenta: holder.btnMenos.setEnabled(item.getCantidad() > 1);
        holder.btnMenos.setEnabled(true);

        Glide.with(holder.itemView.getContext())
                .load(item.getImagenUrl())
                .placeholder(R.drawable.ic_catalogo)
                .error(R.drawable.ic_catalogo)
                .into(holder.ivProducto);

        holder.btnMenos.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;
            ItemCarrito actual = listaCarrito.get(pos);
            int nuevaCantidad = actual.getCantidad() - 1;
            if (nuevaCantidad <= 0) {
                listener.onEliminarItem(actual);
            } else {
                listener.onCambiarCantidad(actual, nuevaCantidad);
            }
        });

        holder.btnMas.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;
            ItemCarrito actual = listaCarrito.get(pos);
            listener.onCambiarCantidad(actual, actual.getCantidad() + 1);
        });

        holder.btnEliminar.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;
            ItemCarrito actual = listaCarrito.get(pos);
            listener.onEliminarItem(actual);
        });
    }

    @Override
    public int getItemCount() {
        return listaCarrito.size();
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProducto;
        TextView tvNombre, tvPrecioUnitario, tvSubtotal, tvCantidad;
        Button btnMenos, btnMas;
        ImageButton btnEliminar;

        CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto = itemView.findViewById(R.id.iv_carrito_producto);
            tvNombre = itemView.findViewById(R.id.tv_carrito_nombre);
            tvPrecioUnitario = itemView.findViewById(R.id.tv_carrito_precio_unitario);
            tvSubtotal = itemView.findViewById(R.id.tv_carrito_subtotal);
            tvCantidad = itemView.findViewById(R.id.tv_carrito_cantidad);
            btnMenos = itemView.findViewById(R.id.btn_carrito_menos);
            btnMas = itemView.findViewById(R.id.btn_carrito_mas);
            btnEliminar = itemView.findViewById(R.id.btn_carrito_eliminar);
        }
    }
}