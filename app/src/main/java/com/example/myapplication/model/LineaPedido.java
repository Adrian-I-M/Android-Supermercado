package com.example.myapplication.model;

import com.google.gson.annotations.SerializedName;

public class LineaPedido {
    private int id;

    @SerializedName("pedido_id")
    private int pedidoId;

    @SerializedName("producto_id")
    private int productoId;

    @SerializedName(value = "nombre_producto", alternate = {"nombre"})
    private String nombreProducto;

    private int cantidad;

    @SerializedName("precio_unitario")
    private double precioUnitario;

    public LineaPedido() {
    }

    public LineaPedido(int productoId, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public LineaPedido(int productoId, String nombreProducto, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPedidoId() { return pedidoId; }
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double getSubtotal() {
        return precioUnitario * cantidad;
    }
}