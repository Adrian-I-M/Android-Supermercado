package com.example.myapplication.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.database.FreshMarketDbHelper;
import com.example.myapplication.model.CatalogoResponse;
import com.example.myapplication.model.Producto;
import com.example.myapplication.network.RetrofitClient;
import com.example.myapplication.ui.adapters.ProductoAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoFragment extends Fragment implements ProductoAdapter.OnProductoInteractionListener {

    private RecyclerView recyclerCatalogo;
    private ProgressBar progressCatalogo;
    private LinearLayout layoutEstado;
    private TextView tvMensajeEstado;
    private SearchView searchView;
    private ChipGroup chipGroupCategorias;

    private ProductoAdapter adapter;
    private FreshMarketDbHelper dbHelper;

    private final List<Producto> todosLosProductos = new ArrayList<>();
    private String categoriaSeleccionada = "Todas";
    private String textoBusqueda = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerCatalogo = view.findViewById(R.id.recycler_catalogo);
        progressCatalogo = view.findViewById(R.id.progress_catalogo);
        layoutEstado = view.findViewById(R.id.layout_estado_catalogo);
        tvMensajeEstado = view.findViewById(R.id.tv_mensaje_catalogo);
        Button btnReintentar = view.findViewById(R.id.btn_reintentar_catalogo);
        searchView = view.findViewById(R.id.search_view_productos);
        chipGroupCategorias = view.findViewById(R.id.chip_group_categorias);

        dbHelper = new FreshMarketDbHelper(requireContext());

        recyclerCatalogo.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductoAdapter(this);
        recyclerCatalogo.setAdapter(adapter);

        configurarBuscador();
        btnReintentar.setOnClickListener(v -> cargarProductosDesdeApi());

        sincronizarEstadoLocal();
        cargarProductosDesdeApi();
    }

    @Override
    public void onResume() {
        super.onResume();
        sincronizarEstadoLocal();
    }

    private void sincronizarEstadoLocal() {
        if (dbHelper == null) return;
        adapter.actualizarFavoritos(dbHelper.obtenerIdsFavoritos());
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito(dbHelper.obtenerTotalArticulosCarrito());
        }
    }

    private void configurarBuscador() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                textoBusqueda = query != null ? query.trim() : "";
                aplicarFiltros();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                textoBusqueda = newText != null ? newText.trim() : "";
                aplicarFiltros();
                return true;
            }
        });
    }

    private void cargarProductosDesdeApi() {
        progressCatalogo.setVisibility(View.VISIBLE);
        layoutEstado.setVisibility(View.GONE);
        recyclerCatalogo.setVisibility(View.GONE);

        RetrofitClient.getApiService().getProductos(null, null).enqueue(new Callback<CatalogoResponse>() {
            @Override
            public void onResponse(@NonNull Call<CatalogoResponse> call, @NonNull Response<CatalogoResponse> response) {
                if (!isAdded()) return;
                progressCatalogo.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getProductos() != null) {
                    todosLosProductos.clear();
                    todosLosProductos.addAll(response.body().getProductos());
                    generarChipsCategorias();
                    aplicarFiltros();
                } else {
                    mostrarError(getString(R.string.error_conexion));
                }
            }

            @Override
            public void onFailure(@NonNull Call<CatalogoResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                progressCatalogo.setVisibility(View.GONE);
                mostrarError(getString(R.string.error_conexion));
            }
        });
    }

    private void generarChipsCategorias() {
        chipGroupCategorias.removeAllViews();
        Set<String> categorias = new LinkedHashSet<>();
        String etiquetaTodas = getString(R.string.cat_todas);
        categorias.add(etiquetaTodas);

        for (Producto p : todosLosProductos) {
            if (p.getCategoria() != null && !p.getCategoria().trim().isEmpty()) {
                categorias.add(p.getCategoria().trim());
            }
        }

        categoriaSeleccionada = etiquetaTodas;

        for (String cat : categorias) {
            Chip chip = new Chip(requireContext());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(cat.equals(etiquetaTodas));
            chip.setOnClickListener(v -> {
                categoriaSeleccionada = cat;
                aplicarFiltros();
            });
            chipGroupCategorias.addView(chip);
        }
    }

    private void aplicarFiltros() {
        String etiquetaTodas = getString(R.string.cat_todas);
        String filtroTexto = textoBusqueda.toLowerCase(Locale.ROOT);
        List<Producto> filtrados = new ArrayList<>();

        for (Producto p : todosLosProductos) {
            boolean coincideCategoria = categoriaSeleccionada.equals(etiquetaTodas)
                    || (p.getCategoria() != null && p.getCategoria().equalsIgnoreCase(categoriaSeleccionada));
            boolean coincideNombre = filtroTexto.isEmpty()
                    || (p.getNombre() != null && p.getNombre().toLowerCase(Locale.ROOT).contains(filtroTexto));

            if (coincideCategoria && coincideNombre) {
                filtrados.add(p);
            }
        }

        adapter.actualizarLista(filtrados);

        if (filtrados.isEmpty()) {
            recyclerCatalogo.setVisibility(View.GONE);
            layoutEstado.setVisibility(View.VISIBLE);
            tvMensajeEstado.setText(R.string.sin_productos);
        } else {
            layoutEstado.setVisibility(View.GONE);
            recyclerCatalogo.setVisibility(View.VISIBLE);
        }
    }

    private void mostrarError(String mensaje) {
        recyclerCatalogo.setVisibility(View.GONE);
        layoutEstado.setVisibility(View.VISIBLE);
        tvMensajeEstado.setText(mensaje);
    }

    @Override
    public void onAnadirAlCarrito(Producto producto, int cantidad) {
        dbHelper.agregarOActualizarCarrito(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                cantidad,
                producto.getImagenUrl()
        );

        int totalItems = dbHelper.obtenerTotalArticulosCarrito();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito(totalItems);
        }

        Toast.makeText(requireContext(),
                "Añadido: " + cantidad + "x " + producto.getNombre(),
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onToggleFavorito(Producto producto, boolean esFavoritoAhora) {
        if (esFavoritoAhora) {
            dbHelper.agregarFavorito(
                    producto.getId(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    producto.getCategoria(),
                    producto.getImagenUrl()
            );
            Toast.makeText(requireContext(), R.string.anadido_favoritos, Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.eliminarFavorito(producto.getId());
            Toast.makeText(requireContext(), R.string.eliminado_favoritos, Toast.LENGTH_SHORT).show();
        }
    }
}
