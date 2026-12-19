package com.example.myapplication.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.LineaPedido;
import com.example.myapplication.model.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    public interface OnPedidoClickListener {
        void onPedidoClick(Pedido pedido);
    }

    private List<Pedido> listaPedidos = new ArrayList<>();
    private final OnPedidoClickListener listener;
    private final Locale localeEs = new Locale("es", "ES");

    public PedidoAdapter(OnPedidoClickListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Pedido> nuevaLista) {
        this.listaPedidos = nuevaLista != null ? nuevaLista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido, parent, false);
        return new PedidoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido pedido = listaPedidos.get(position);

        holder.tvId.setText(String.format(localeEs, "Pedido #%d", pedido.getId()));
        holder.tvFecha.setText(pedido.getFechaPedido() != null ? pedido.getFechaPedido() : "");
        holder.tvEstado.setText(pedido.getClienteNombre() != null ? pedido.getClienteNombre() : "");
        holder.tvTotal.setText(String.format(localeEs, "%.2f €", pedido.getTotal()));

        int numArticulos = 0;
        List<LineaPedido> lineas = pedido.getLineas();
        if (lineas != null) {
            for (LineaPedido linea : lineas) {
                numArticulos += linea.getCantidad();
            }
        }
        holder.tvResumen.setText(String.format(localeEs, "%d artículo(s)", numArticulos));

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onPedidoClick(listaPedidos.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaPedidos.size();
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvFecha, tvEstado, tvTotal, tvResumen;

        PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_pedido_id);
            tvFecha = itemView.findViewById(R.id.tv_pedido_fecha);
            tvEstado = itemView.findViewById(R.id.tv_pedido_estado);
            tvTotal = itemView.findViewById(R.id.tv_pedido_total);
            tvResumen = itemView.findViewById(R.id.tv_pedido_resumen);
        }
    }
}