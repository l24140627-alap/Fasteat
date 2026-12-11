package com.tuinstituto.fasteat.data;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.tuinstituto.fasteat.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderRepository {
    private static final String COLLECTION_ORDERS = "ordenes";
    private final FirebaseFirestore db;

    public OrderRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    public interface OrderCallback {
        void onSuccess(String orderId);
        void onError(Exception e);
    }

    public interface OrdersListCallback {
        void onOrdersUpdated(List<Order> orders);
        void onError(Exception e);
    }

    public interface StatusUpdateCallback {
        void onStatusUpdated();
        void onError(Exception e);
    }

    public void createOrder(Order order, OrderCallback callback) {
        if (order == null) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("El pedido no puede ser nulo"));
            }
            return;
        }

        DocumentReference newOrderRef = db.collection(COLLECTION_ORDERS).document();
        order.setId(newOrderRef.getId());
        if (order.getEstatus() == null || order.getEstatus().trim().isEmpty()) {
            order.setEstatus("recibido");
        }

        newOrderRef.set(order)
                .addOnSuccessListener(unused -> {
                    if (callback != null) {
                        callback.onSuccess(order.getId());
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
    }

    public ListenerRegistration listenOrders(OrdersListCallback callback) {
        return db.collection(COLLECTION_ORDERS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        if (callback != null) {
                            callback.onError(error);
                        }
                        return;
                    }
                    List<Order> orders = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Order order = doc.toObject(Order.class);
                            if (order != null) {
                                if (order.getId() == null || order.getId().isEmpty()) {
                                    order.setId(doc.getId());
                                }
                                orders.add(order);
                            }
                        }
                    }
                    if (callback != null) {
                        callback.onOrdersUpdated(orders);
                    }
                });
    }

    public void updateOrderStatus(String orderId, String newStatus, StatusUpdateCallback callback) {
        if (orderId == null || orderId.trim().isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("El ID del pedido no es válido"));
            }
            return;
        }

        String statusLimpio = (newStatus != null && !newStatus.trim().isEmpty())
                ? newStatus.trim()
                : "en_preparacion";

        db.collection(COLLECTION_ORDERS)
                .document(orderId)
                .update("estatus", statusLimpio)
                .addOnSuccessListener(unused -> {
                    if (callback != null) {
                        callback.onStatusUpdated();
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
    }

    public static String getNextStatus(String currentStatus) {
        String normalizado = currentStatus != null
                ? currentStatus.trim().toLowerCase(Locale.ROOT)
                : "";

        switch (normalizado) {
            case "recibido":
            case "pendiente":
                return "en_preparacion";
            case "en_preparacion":
            case "en preparacion":
                return "listo";
            case "listo":
                return "entregado";
            default:
                return "en_preparacion";
        }
    }
}
