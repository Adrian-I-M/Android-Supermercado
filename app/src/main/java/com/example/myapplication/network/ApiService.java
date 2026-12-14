package com.example.myapplication.network;

import com.example.myapplication.model.CatalogoResponse;
import com.example.myapplication.model.Pedido;
import com.google.gson.JsonObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    // Obtiene el catálogo completo o filtrado (si categoria o query son null, Retrofit los omite)
    @GET("productos.php")
    Call<CatalogoResponse> getProductos(
            @Query("categoria") String categoria,
            @Query("q") String query
    );

    // Envía el pedido confirmado en formato JSON al servidor
    @POST("crear_pedido.php")
    Call<JsonObject> crearPedido(@Body Pedido pedido);

    // Obtiene el historial de pedidos ordenados por fecha (si cliente es null, devuelve todos)
    @GET("historial_pedidos.php")
    Call<List<Pedido>> getHistorialPedidos(@Query("cliente") String cliente);
}