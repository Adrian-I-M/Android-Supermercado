package com.example.myapplication.model;

import java.util.List;

public class CatalogoResponse {
    private String estado;
    private String mensaje;
    private List<Producto> productos;

    public CatalogoResponse() {
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }
}