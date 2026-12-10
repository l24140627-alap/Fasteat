package com.tuinstituto.fasteat.model;

public class MenuItem {
    private String id;
    private String nombre;
    private String descripcion;
    private double precio;
    private String foto_url;
    private boolean disponible;
    private String categoria;

    // Constructor vacío obligatorio para Cloud Firestore
    public MenuItem() {
    }

    // Constructor con parámetros para crear objetos fácilmente en Java
    public MenuItem(String id, String nombre, String descripcion, double precio,
                    String foto_url, boolean disponible, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.foto_url = foto_url;
        this.disponible = disponible;
        this.categoria = categoria;
    }

    public MenuItem(String number, String s, double v, boolean b, String s1) {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getFoto_url() {
        return foto_url;
    }

    public void setFoto_url(String foto_url) {
        this.foto_url = foto_url;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getImagenUrl() {
        return "";
    }
}