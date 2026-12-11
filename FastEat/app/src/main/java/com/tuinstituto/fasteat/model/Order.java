package com.tuinstituto.fasteat.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Order {
    private String id;
    private String usuario_id;
    private List<OrderItem> items;
    private double total;
    private String estatus;

    @ServerTimestamp
    private Timestamp timestamp;

    // Constructor vacío obligatorio para Cloud Firestore
    public Order() {
        this.items = new ArrayList<>();
    }

    public Order(String id, String usuario_id, List<OrderItem> items, double total,
                 String estatus, Timestamp timestamp) {
        this.id = id;
        this.usuario_id = usuario_id;
        this.items = items != null ? items : new ArrayList<>();
        this.total = total;
        this.estatus = estatus;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsuario_id() {
        return usuario_id;
    }

    public void setUsuario_id(String usuario_id) {
        this.usuario_id = usuario_id;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    // Resumen claro para mostrar en pantalla qué pedido es y en qué estatus va
    public String getResumenLegible() {
        String idCorto = (id != null && !id.trim().isEmpty())
                ? (id.length() > 6 ? id.substring(0, 6) : id)
                : "SIN-ID";
        int cantidadItems = (items != null) ? items.size() : 0;
        String estadoTexto = (estatus != null && !estatus.trim().isEmpty())
                ? estatus
                : "Sin estatus";

        return String.format(
                Locale.getDefault(),
                "Pedido #%s (%d %s, $%.2f) — Estatus: %s",
                idCorto,
                cantidadItems,
                cantidadItems == 1 ? "producto" : "productos",
                total,
                estadoTexto
        );
    }
}
