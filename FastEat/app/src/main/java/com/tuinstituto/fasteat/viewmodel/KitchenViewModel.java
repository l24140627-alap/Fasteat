package com.tuinstituto.fasteat.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.tuinstituto.fasteat.data.OrderRepository;
import com.tuinstituto.fasteat.model.Order;

import java.util.ArrayList;
import java.util.List;

public class KitchenViewModel extends ViewModel {
    private final OrderRepository orderRepository;
    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> kitchenMessage = new MutableLiveData<>();
    private final MutableLiveData<Order> activeOrder = new MutableLiveData<>();
    private ListenerRegistration listenerRegistration;

    public KitchenViewModel() {
        this.orderRepository = new OrderRepository();
        startListeningOrders();
    }

    public LiveData<List<Order>> getOrders() {
        return orders;
    }

    public LiveData<String> getKitchenMessage() {
        return kitchenMessage;
    }

    public LiveData<Order> getActiveOrder() {
        return activeOrder;
    }

    private void startListeningOrders() {
        listenerRegistration = orderRepository.listenOrders(new OrderRepository.OrdersListCallback() {
            @Override
            public void onOrdersUpdated(List<Order> updatedOrders) {
                orders.setValue(updatedOrders);
                if (updatedOrders != null && !updatedOrders.isEmpty()) {
                    activeOrder.setValue(updatedOrders.get(0));
                } else {
                    activeOrder.setValue(null);
                }
            }

            @Override
            public void onError(Exception e) {
                kitchenMessage.setValue("Error al cargar comandas: " + (e != null ? e.getMessage() : ""));
            }
        });
    }

    public void advanceOrderStatus(Order order) {
        if (order == null || order.getId() == null) return;

        String current = order.getEstatus() != null ? order.getEstatus() : "recibido";
        String nextStatus;
        switch (current) {
            case "recibido":
                nextStatus = "preparando";
                break;
            case "preparando":
                nextStatus = "listo";
                break;
            case "listo":
                nextStatus = "entregado";
                break;
            default:
                nextStatus = "entregado";
                break;
        }

        orderRepository.updateOrderStatus(order.getId(), nextStatus, new OrderRepository.StatusUpdateCallback() {
            @Override
            public void onStatusUpdated() {
                order.setEstatus(nextStatus);
                activeOrder.setValue(order);
                kitchenMessage.setValue("Actualizado -> " + order.getResumenLegible());
            }

            @Override
            public void onError(Exception e) {
                kitchenMessage.setValue("No se pudo actualizar: " + (e != null ? e.getMessage() : ""));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}
