package com.example.myapplication.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Pedido {
    private int id;

    @SerializedName("cliente_nombre")
    private String clienteNombre;

    private String direccion;
    private double total;

    @SerializedName("fecha_pedido")
    private String fechaPedido;

    private List<LineaPedido> lineas;

    public Pedido() {
    }

    public Pedido(String clienteNombre, String direccion, double total, List<LineaPedido> lineas) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        this.lineas = lineas;
    }

    public Pedido(int id, String clienteNombre, String direccion, double total, String fechaPedido, List<LineaPedido> lineas) {
        this.id = id;
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        this.fechaPedido = fechaPedido;
        this.lineas = lineas;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(String fechaPedido) { this.fechaPedido = fechaPedido; }

    public List<LineaPedido> getLineas() { return lineas; }
    public void setLineas(List<LineaPedido> lineas) { this.lineas = lineas; }
}