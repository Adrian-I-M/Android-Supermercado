package com.example.myapplication.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.example.myapplication.model.Producto;
import com.example.myapplication.ui.adapters.ProductoAdapter;

import java.util.List;

public class FavoritosFragment extends Fragment implements ProductoAdapter.OnProductoInteractionListener {

    private RecyclerView recyclerFavoritos;
    private TextView tvFavoritosVacio;
    private ProductoAdapter adapter;
    private FreshMarketDbHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favoritos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerFavoritos = view.findViewById(R.id.recycler_favoritos);
        tvFavoritosVacio = view.findViewById(R.id.tv_favoritos_vacio);

        dbHelper = new FreshMarketDbHelper(requireContext());

        recyclerFavoritos.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductoAdapter(this);
        recyclerFavoritos.setAdapter(adapter);

        cargarFavoritos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarFavoritos();
    }

    private void cargarFavoritos() {
        if (dbHelper == null || adapter == null) return;

        List<Producto> favoritos = dbHelper.obtenerFavoritos();
        adapter.actualizarFavoritos(dbHelper.obtenerIdsFavoritos());
        adapter.actualizarLista(favoritos);

        if (favoritos.isEmpty()) {
            recyclerFavoritos.setVisibility(View.GONE);
            tvFavoritosVacio.setVisibility(View.VISIBLE);
        } else {
            tvFavoritosVacio.setVisibility(View.GONE);
            recyclerFavoritos.setVisibility(View.VISIBLE);
        }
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
        cargarFavoritos();
    }
}
