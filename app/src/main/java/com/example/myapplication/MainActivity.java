package com.example.myapplication;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.ui.fragments.CarritoFragment;
import com.example.myapplication.ui.fragments.CatalogoFragment;
import com.example.myapplication.ui.fragments.FavoritosFragment;
import com.example.myapplication.ui.fragments.PedidosFragment;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Iconos oscuros en la barra de estado para que se lean bien sobre el fondo claro
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        // Respeta la barra de estado (arriba) y laterales en los 4 Fragments sin añadir margen extra abajo
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fragment_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Cargar Catálogo como pantalla inicial al arrancar la app
        if (savedInstanceState == null) {
            cargarFragment(new CatalogoFragment());
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragmentSeleccionado = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_catalogo) {
                fragmentSeleccionado = new CatalogoFragment();
            } else if (itemId == R.id.nav_carrito) {
                fragmentSeleccionado = new CarritoFragment();
            } else if (itemId == R.id.nav_pedidos) {
                fragmentSeleccionado = new PedidosFragment();
            } else if (itemId == R.id.nav_favoritos) {
                fragmentSeleccionado = new FavoritosFragment();
            }

            if (fragmentSeleccionado != null) {
                cargarFragment(fragmentSeleccionado);
                return true;
            }
            return false;
        });
    }

    private void cargarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    // Actualiza el contador rojo sobre el icono del carrito en el menú inferior
    public void actualizarBadgeCarrito(int totalArticulos) {
        BadgeDrawable badge = bottomNavigationView.getOrCreateBadge(R.id.nav_carrito);
        if (totalArticulos > 0) {
            badge.setVisible(true);
            badge.setNumber(totalArticulos);
        } else {
            badge.setVisible(false);
        }
    }
}
