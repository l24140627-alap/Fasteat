package com.tuinstituto.fasteat.data;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.tuinstituto.fasteat.model.Order;

import java.util.ArrayList;
import java.util.List;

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
        DocumentReference newOrderRef = db.collection(COLLECTION_ORDERS).document();
        order.setId(newOrderRef.getId());
        order.setEstatus("recibido");

        newOrderRef.set(order)
                .addOnSuccessListener(unused -> callback.onSuccess(order.getId()))
                .addOnFailureListener(callback::onError);
    }

    public ListenerRegistration listenOrders(OrdersListCallback callback) {
        return db.collection(COLLECTION_ORDERS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        callback.onError(error);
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
                    callback.onOrdersUpdated(orders);
                });
    }

    public void updateOrderStatus(String orderId, String newStatus, StatusUpdateCallback callback) {
        db.collection(COLLECTION_ORDERS)
                .document(orderId)
                .update("estatus", newStatus)
                .addOnSuccessListener(unused -> callback.onStatusUpdated())
                .addOnFailureListener(callback::onError);
    }
}