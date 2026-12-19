package com.example.myapplication.ui.adapters;

import android.graphics.Color;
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
import com.example.myapplication.model.Producto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface OnProductoInteractionListener {
        void onAnadirAlCarrito(Producto producto, int cantidad);
        void onToggleFavorito(Producto producto, boolean esFavoritoAhora);
    }

    private List<Producto> listaProductos = new ArrayList<>();
    private Set<Integer> idsFavoritos = new HashSet<>();
    private final Map<Integer, Integer> cantidadesSeleccionadas = new HashMap<>();
    private final OnProductoInteractionListener listener;
    private final Locale localeEs = new Locale("es", "ES");

    public ProductoAdapter(OnProductoInteractionListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Producto> nuevosProductos) {
        this.listaProductos = nuevosProductos != null ? nuevosProductos : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void actualizarFavoritos(Set<Integer> nuevosIdsFavoritos) {
        this.idsFavoritos = nuevosIdsFavoritos != null ? nuevosIdsFavoritos : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);
        int productoId = producto.getId();

        holder.tvNombre.setText(producto.getNombre());
        holder.tvCategoria.setText(producto.getCategoria());
        holder.tvPrecio.setText(String.format(localeEs, "%.2f €", producto.getPrecio()));

        // Carga asíncrona de imagen con Glide
        Glide.with(holder.itemView.getContext())
                .load(producto.getImagenUrl())
                .placeholder(R.drawable.ic_catalogo)
                .error(R.drawable.ic_catalogo)
                .into(holder.ivProducto);

        // Cantidad seleccionada para este producto (mínimo 1)
        int cantidadActual = cantidadesSeleccionadas.getOrDefault(productoId, 1);
        holder.tvCantidad.setText(String.valueOf(cantidadActual));

        // Control de stock disponible
        int stock = producto.getStock();
        if (stock > 0) {
            holder.tvStock.setText("Stock: " + stock);
            holder.tvStock.setTextColor(Color.DKGRAY);
            holder.btnAnadir.setEnabled(true);
            holder.btnMas.setEnabled(cantidadActual < stock);
            holder.btnMenos.setEnabled(cantidadActual > 1);
        } else {
            holder.tvStock.setText(R.string.sin_stock);
            holder.tvStock.setTextColor(Color.RED);
            holder.btnAnadir.setEnabled(false);
            holder.btnMas.setEnabled(false);
            holder.btnMenos.setEnabled(false);
        }

        // Estado del icono de favorito
        boolean esFavorito = idsFavoritos.contains(productoId);
        if (esFavorito) {
            holder.btnFavorito.setImageResource(R.drawable.ic_favoritos);
            holder.btnFavorito.setColorFilter(Color.parseColor("#D32F2F"));
        } else {
            holder.btnFavorito.setImageResource(R.drawable.ic_favorito_border);
            holder.btnFavorito.clearColorFilter();
        }

        holder.btnMenos.setOnClickListener(v -> {
            int actual = cantidadesSeleccionadas.getOrDefault(productoId, 1);
            if (actual > 1) {
                actual--;
                cantidadesSeleccionadas.put(productoId, actual);
                holder.tvCantidad.setText(String.valueOf(actual));
                holder.btnMenos.setEnabled(actual > 1);
                holder.btnMas.setEnabled(actual < stock);
            }
        });

        holder.btnMas.setOnClickListener(v -> {
            int actual = cantidadesSeleccionadas.getOrDefault(productoId, 1);
            if (actual < stock) {
                actual++;
                cantidadesSeleccionadas.put(productoId, actual);
                holder.tvCantidad.setText(String.valueOf(actual));
                holder.btnMenos.setEnabled(actual > 1);
                holder.btnMas.setEnabled(actual < stock);
            }
        });

        holder.btnAnadir.setOnClickListener(v -> {
            int cantidadFinal = cantidadesSeleccionadas.getOrDefault(productoId, 1);
            if (listener != null) {
                listener.onAnadirAlCarrito(producto, cantidadFinal);
            }
            // Reiniciar contador visual a 1 tras añadir
            cantidadesSeleccionadas.put(productoId, 1);
            holder.tvCantidad.setText("1");
            holder.btnMenos.setEnabled(false);
            holder.btnMas.setEnabled(stock > 1);
        });

        holder.btnFavorito.setOnClickListener(v -> {
            boolean nuevoEstado = !idsFavoritos.contains(productoId);
            if (nuevoEstado) {
                idsFavoritos.add(productoId);
            } else {
                idsFavoritos.remove(productoId);
            }
            notifyItemChanged(holder.getBindingAdapterPosition());
            if (listener != null) {
                listener.onToggleFavorito(producto, nuevoEstado);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProducto;
        ImageButton btnFavorito;
        TextView tvNombre, tvCategoria, tvPrecio, tvStock, tvCantidad;
        Button btnMenos, btnMas, btnAnadir;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto = itemView.findViewById(R.id.iv_producto);
            btnFavorito = itemView.findViewById(R.id.btn_favorito);
            tvNombre = itemView.findViewById(R.id.tv_nombre_producto);
            tvCategoria = itemView.findViewById(R.id.tv_categoria_producto);
            tvPrecio = itemView.findViewById(R.id.tv_precio_producto);
            tvStock = itemView.findViewById(R.id.tv_stock_producto);
            tvCantidad = itemView.findViewById(R.id.tv_cantidad);
            btnMenos = itemView.findViewById(R.id.btn_menos);
            btnMas = itemView.findViewById(R.id.btn_mas);
            btnAnadir = itemView.findViewById(R.id.btn_anadir);
        }
    }
}