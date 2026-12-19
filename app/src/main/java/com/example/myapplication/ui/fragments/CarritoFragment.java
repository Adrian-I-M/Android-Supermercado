package com.example.myapplication.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.database.FreshMarketDbHelper;
import com.example.myapplication.model.ItemCarrito;
import com.example.myapplication.ui.adapters.CarritoAdapter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CarritoFragment extends Fragment implements CarritoAdapter.OnCarritoInteractionListener {

    private static final String URL_CREAR_PEDIDO = "http://10.0.2.2/freshmarket_api/crear_pedido.php";

    private FreshMarketDbHelper dbHelper;
    private CarritoAdapter adapter;
    private RecyclerView rvCarrito;
    private TextView tvBase, tvIva, tvTotal, tvVacio;
    private Button btnConfirmarPedido;
    private ProgressBar progressBar;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Locale localeEs = new Locale("es", "ES");
    private List<ItemCarrito> itemsActuales;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carrito, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new FreshMarketDbHelper(requireContext());

        rvCarrito = view.findViewById(R.id.rv_carrito);
        tvBase = view.findViewById(R.id.tv_carrito_base);
        tvIva = view.findViewById(R.id.tv_carrito_iva);
        tvTotal = view.findViewById(R.id.tv_carrito_total);
        tvVacio = view.findViewById(R.id.tv_carrito_vacio);
        btnConfirmarPedido = view.findViewById(R.id.btn_confirmar_pedido);
        progressBar = view.findViewById(R.id.progress_carrito);

        adapter = new CarritoAdapter(this);
        rvCarrito.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCarrito.setAdapter(adapter);

        btnConfirmarPedido.setOnClickListener(v -> mostrarDialogoConfirmacion());

        refrescarCarrito();
    }

    private void refrescarCarrito() {
        itemsActuales = dbHelper.obtenerCarrito();
        adapter.actualizarLista(itemsActuales);

        double total = dbHelper.obtenerTotalPrecioCarrito();
        double base = total / 1.10;
        double iva = total - base;
        int totalArticulos = 0;
        for (ItemCarrito item : itemsActuales) {
            totalArticulos += item.getCantidad();
        }

        if (tvBase != null) tvBase.setText(String.format(localeEs, "Base: %.2f €", base));
        if (tvIva != null) tvIva.setText(String.format(localeEs, "IVA (10%%): %.2f €", iva));
        tvTotal.setText(String.format(localeEs, "Total: %.2f €", total));

        boolean estaVacio = itemsActuales.isEmpty();
        tvVacio.setVisibility(estaVacio ? View.VISIBLE : View.GONE);
        rvCarrito.setVisibility(estaVacio ? View.GONE : View.VISIBLE);
        btnConfirmarPedido.setEnabled(!estaVacio);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito(totalArticulos);
        }
    }

    @Override
    public void onCambiarCantidad(ItemCarrito item, int nuevaCantidad) {
        dbHelper.actualizarCantidadCarrito(item.getProductoId(), nuevaCantidad);
        refrescarCarrito();
    }

    @Override
    public void onEliminarItem(ItemCarrito item) {
        dbHelper.eliminarDelCarrito(item.getProductoId());
        refrescarCarrito();
    }

    private void mostrarDialogoConfirmacion() {
        if (itemsActuales == null || itemsActuales.isEmpty()) return;

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etCliente = new EditText(requireContext());
        etCliente.setHint("Nombre del cliente");
        layout.addView(etCliente);

        EditText etDireccion = new EditText(requireContext());
        etDireccion.setHint("Dirección de entrega");
        layout.addView(etDireccion);

        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmar pedido")
                .setView(layout)
                .setPositiveButton("Enviar", (dialog, which) -> {
                    String cliente = etCliente.getText().toString().trim();
                    String direccion = etDireccion.getText().toString().trim();
                    if (cliente.isEmpty() || direccion.isEmpty()) {
                        Toast.makeText(requireContext(), "Completa nombre y dirección", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    prepararYEnviarPedido(cliente, direccion);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void prepararYEnviarPedido(String cliente, String direccion) {
        double total = dbHelper.obtenerTotalPrecioCarrito();
        JSONArray lineasJson = new JSONArray();
        try {
            for (ItemCarrito item : itemsActuales) {
                JSONObject linea = new JSONObject();
                linea.put("producto_id", item.getProductoId());
                linea.put("nombre_producto", item.getNombre());
                linea.put("cantidad", item.getCantidad());
                linea.put("precio_unitario", item.getPrecio());
                lineasJson.put(linea);
            }

            JSONObject payload = new JSONObject();
            payload.put("cliente_nombre", cliente);
            payload.put("direccion", direccion);
            payload.put("total", total);
            payload.put("lineas", lineasJson);

            enviarPedido(payload.toString());
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Error preparando el pedido", Toast.LENGTH_SHORT).show();
        }
    }

    private void enviarPedido(String jsonBody) {
        setCargando(true);
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(URL_CREAR_PEDIDO);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                String respuesta = leerStream(is);
                JSONObject resp = new JSONObject(respuesta);
                boolean ok = "ok".equalsIgnoreCase(resp.optString("estado"))
                        || resp.optBoolean("ok", false)
                        || resp.has("pedido_id");

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        setCargando(false);
                        if (code >= 200 && code < 300 && ok) {
                            dbHelper.vaciarCarrito();
                            refrescarCarrito();
                            Toast.makeText(requireContext(), "Pedido guardado", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(requireContext(),
                                    resp.optString("mensaje", "Error al crear pedido"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                }
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        setCargando(false);
                        Toast.makeText(requireContext(), "Error de red: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private String leerStream(InputStream is) throws Exception {
        if (is == null) return "{}";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    private void setCargando(boolean cargando) {
        if (progressBar != null) progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnConfirmarPedido.setEnabled(!cargando && (itemsActuales == null || !itemsActuales.isEmpty()));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}