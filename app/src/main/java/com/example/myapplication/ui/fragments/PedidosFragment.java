package com.example.myapplication.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.LineaPedido;
import com.example.myapplication.model.Pedido;
import com.example.myapplication.ui.adapters.PedidoAdapter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PedidosFragment extends Fragment implements PedidoAdapter.OnPedidoClickListener {

    private static final String URL_HISTORIAL_PEDIDOS = "http://10.0.2.2/freshmarket_api/historial_pedidos.php";

    private RecyclerView rvPedidos;
    private TextView tvVacio;
    private ProgressBar progressBar;
    private PedidoAdapter adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Locale localeEs = Locale.forLanguageTag("es-ES");

    public PedidosFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvPedidos = view.findViewById(R.id.rv_pedidos);
        tvVacio = view.findViewById(R.id.tv_pedidos_vacio);
        progressBar = view.findViewById(R.id.progress_pedidos);

        adapter = new PedidoAdapter(this);
        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPedidos.setAdapter(adapter);

        cargarHistorialPedidos();
    }

    private void cargarHistorialPedidos() {
        setCargando(true);

        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(URL_HISTORIAL_PEDIDOS);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/json");

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                String cuerpo = leerStream(is);

                List<Pedido> pedidos = parsearPedidos(cuerpo);

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        setCargando(false);
                        if (code >= 200 && code < 300) {
                            adapter.actualizarLista(pedidos);
                            boolean vacio = pedidos.isEmpty();
                            tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
                            rvPedidos.setVisibility(vacio ? View.GONE : View.VISIBLE);
                        } else {
                            mostrarVacioConError("No se pudo cargar el historial");
                        }
                    });
                }
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        setCargando(false);
                        mostrarVacioConError("Error de red: " + e.getMessage());
                    });
                }
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    private List<Pedido> parsearPedidos(String jsonStr) throws Exception {
        List<Pedido> resultado = new ArrayList<>();
        JSONArray arrayPedidos;

        String trimmed = jsonStr != null ? jsonStr.trim() : "";
        if (trimmed.startsWith("{")) {
            JSONObject raiz = new JSONObject(trimmed);
            arrayPedidos = raiz.optJSONArray("pedidos");
            if (arrayPedidos == null) {
                arrayPedidos = new JSONArray();
            }
        } else if (trimmed.startsWith("[")) {
            arrayPedidos = new JSONArray(trimmed);
        } else {
            return resultado;
        }

        for (int i = 0; i < arrayPedidos.length(); i++) {
            JSONObject obj = arrayPedidos.getJSONObject(i);

            Pedido pedido = new Pedido();
            pedido.setId(obj.optInt("id", 0));
            pedido.setClienteNombre(obj.optString("cliente_nombre", ""));
            pedido.setDireccion(obj.optString("direccion", ""));
            pedido.setTotal(obj.optDouble("total", 0.0));
            pedido.setFechaPedido(obj.optString("fecha_pedido", obj.optString("fecha", "")));

            List<LineaPedido> lineas = new ArrayList<>();
            JSONArray arrayLineas = obj.optJSONArray("lineas");
            if (arrayLineas != null) {
                for (int j = 0; j < arrayLineas.length(); j++) {
                    JSONObject lObj = arrayLineas.getJSONObject(j);
                    LineaPedido linea = new LineaPedido();
                    linea.setId(lObj.optInt("id", 0));
                    linea.setPedidoId(lObj.optInt("pedido_id", pedido.getId()));
                    linea.setProductoId(lObj.optInt("producto_id", 0));
                    linea.setNombreProducto(lObj.optString("nombre_producto", lObj.optString("nombre", "Producto")));
                    linea.setCantidad(lObj.optInt("cantidad", 1));
                    linea.setPrecioUnitario(lObj.optDouble("precio_unitario", lObj.optDouble("precio", 0.0)));
                    lineas.add(linea);
                }
            }
            pedido.setLineas(lineas);
            resultado.add(pedido);
        }
        return resultado;
    }

    @Override
    public void onPedidoClick(Pedido pedido) {
        if (pedido == null || !isAdded()) return;

        StringBuilder detalle = new StringBuilder();
        if (pedido.getDireccion() != null && !pedido.getDireccion().isEmpty()) {
            detalle.append("Dirección: ").append(pedido.getDireccion()).append("\n\n");
        }

        List<LineaPedido> lineas = pedido.getLineas();
        if (lineas == null || lineas.isEmpty()) {
            detalle.append("Sin desglose de líneas.");
        } else {
            for (LineaPedido l : lineas) {
                double subtotal = l.getPrecioUnitario() * l.getCantidad();
                detalle.append("• ")
                        .append(l.getNombreProducto() != null ? l.getNombreProducto() : "Producto")
                        .append(" x").append(l.getCantidad())
                        .append(" — ")
                        .append(String.format(localeEs, "%.2f €", subtotal))
                        .append("\n");
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(String.format(localeEs, "Pedido #%d", pedido.getId()))
                .setMessage(detalle.toString().trim())
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void mostrarVacioConError(String mensaje) {
        adapter.actualizarLista(new ArrayList<>());
        rvPedidos.setVisibility(View.GONE);
        tvVacio.setVisibility(View.VISIBLE);
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    private void setCargando(boolean cargando) {
        if (progressBar != null) {
            progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        }
    }

    private String leerStream(InputStream is) throws Exception {
        if (is == null) return "{}";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}