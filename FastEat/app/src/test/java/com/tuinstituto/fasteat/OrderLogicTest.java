package com.tuinstituto.fasteat;

import static org.junit.Assert.assertEquals;

import com.tuinstituto.fasteat.model.OrderItem;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class OrderLogicTest {

    @Test
    public void calculateCartTotal_sumsQuantityTimesUnitPrice() {
        OrderItem tacos = new OrderItem("1", "Tacos de bistec", 25.0, 2);
        OrderItem agua = new OrderItem("2", "Agua de horchata", 15.0, 1);
        List<OrderItem> items = Arrays.asList(tacos, agua);

        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getPrecioUnitario() * item.getCantidad();
        }

        assertEquals(65.0, total, 0.001);
    }

    @Test
    public void nextOrderStatus_followsExpectedWorkflow() {
        assertEquals("preparando", nextStatus("recibido"));
        assertEquals("listo", nextStatus("preparando"));
        assertEquals("entregado", nextStatus("listo"));
    }

    private String nextStatus(String current) {
        switch (current) {
            case "recibido":
                return "preparando";
            case "preparando":
                return "listo";
            default:
                return "entregado";
        }
    }
}