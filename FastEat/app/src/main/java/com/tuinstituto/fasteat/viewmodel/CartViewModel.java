package com.tuinstituto.fasteat.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.tuinstituto.fasteat.data.OrderRepository;
import com.tuinstituto.fasteat.model.MenuItem;
import com.tuinstituto.fasteat.model.Order;
import com.tuinstituto.fasteat.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class CartViewModel extends ViewModel {
    private final OrderRepository orderRepository;
    private final MutableLiveData<List<OrderItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> totalAmount = new MutableLiveData<>(0.0);
    private final MutableLiveData<String> orderStatusMessage = new MutableLiveData<>();

    public CartViewModel() {
        this.orderRepository = new OrderRepository();
    }

    public LiveData<List<OrderItem>> getCartItems() {
        return cartItems;
    }

    public LiveData<Double> getTotalAmount() {
        return totalAmount;
    }

    public LiveData<String> getOrderStatusMessage() {
        return orderStatusMessage;
    }

    public void addItemToCart(MenuItem menuItem) {
        if (!menuItem.isDisponible()) {
            orderStatusMessage.setValue("Este platillo está agotado");
            return;
        }

        List<OrderItem> currentList = cartItems.getValue();
        if (currentList == null) currentList = new ArrayList<>();

        boolean found = false;
        for (OrderItem item : currentList) {
            if (item.getItemId() != null && item.getItemId().equals(menuItem.getId())) {
                item.setCantidad(item.getCantidad() + 1);
                found = true;
                break;
            }
        }

        if (!found) {
            currentList.add(new OrderItem(
                    menuItem.getId(),
                    menuItem.getNombre(),
                    menuItem.getPrecio(),
                    1
            ));
        }

        cartItems.setValue(currentList);
        recalculateTotal(currentList);
    }

    private void recalculateTotal(List<OrderItem> list) {
        double total = 0.0;
        for (OrderItem item : list) {
            total += item.getPrecioUnitario() * item.getCantidad();
        }
        totalAmount.setValue(total);
    }

    public void placeOrder(String userId) {
        List<OrderItem> currentList = cartItems.getValue();
        Double total = totalAmount.getValue();

        if (currentList == null || currentList.isEmpty()) {
            orderStatusMessage.setValue("El carrito está vacío");
            return;
        }

        Order order = new Order(
                null,
                userId,
                new ArrayList<>(currentList),
                total != null ? total : 0.0,
                "recibido",
                null
        );

        orderRepository.createOrder(order, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(String orderId) {
                cartItems.setValue(new ArrayList<>());
                totalAmount.setValue(0.0);
                orderStatusMessage.setValue("Pedido enviado (#" + orderId.substring(0, 6) + ")");
            }

            @Override
            public void onError(Exception e) {
                orderStatusMessage.setValue("Error al enviar pedido: " + e.getMessage());
            }
        });
    }
}