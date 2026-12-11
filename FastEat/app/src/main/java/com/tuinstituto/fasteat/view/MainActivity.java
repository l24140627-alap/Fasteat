package com.tuinstituto.fasteat.view;

import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tuinstituto.fasteat.R;
import com.tuinstituto.fasteat.data.LocationHelper;
import com.tuinstituto.fasteat.model.Order;
import com.tuinstituto.fasteat.viewmodel.CartViewModel;
import com.tuinstituto.fasteat.viewmodel.KitchenViewModel;
import com.tuinstituto.fasteat.viewmodel.MenuViewModel;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1002);
            }
        }

        com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("ordenes_listas");
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        CartViewModel cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        LocationHelper locationHelper = new LocationHelper(this);

        if (!locationHelper.hasLocationPermission()) {
            locationHelper.requestLocationPermission();
        }

        RecyclerView rvMenu = findViewById(R.id.rvMenu);
        rvMenu.setLayoutManager(new LinearLayoutManager(this));
        MenuAdapter adapter = new MenuAdapter(item -> cartViewModel.addItemToCart(item));
        rvMenu.setAdapter(adapter);

        TextView tvTotalCarrito = findViewById(R.id.tvTotalCarrito);
        TextView tvPedidoActivo = findViewById(R.id.tvPedidoActivo);
        Button btnConfirmarPedido = findViewById(R.id.btnConfirmarPedido);

        cartViewModel.getTotalAmount().observe(this, total -> {
            double monto = total != null ? total : 0.0;
            tvTotalCarrito.setText(String.format(Locale.getDefault(), "Total: $%.2f", monto));
        });

        cartViewModel.getOrderStatusMessage().observe(this, msg -> {
            if (msg != null) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });

        KitchenViewModel kitchenViewModel = new ViewModelProvider(this).get(KitchenViewModel.class);
        Button btnAvanzarEstatus = findViewById(R.id.btnAvanzarEstatus);

        kitchenViewModel.getActiveOrder().observe(this, order -> {
            if (order != null) {
                tvPedidoActivo.setText(order.getResumenLegible());
            } else {
                tvPedidoActivo.setText("Pedido actual: Ninguno registrado aún");
            }
        });

        kitchenViewModel.getKitchenMessage().observe(this, msg -> {
            if (msg != null) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });

        btnAvanzarEstatus.setOnClickListener(v -> {
            if (kitchenViewModel.getOrders().getValue() != null && !kitchenViewModel.getOrders().getValue().isEmpty()) {
                Order latestOrder = kitchenViewModel.getOrders().getValue().get(0);
                kitchenViewModel.advanceOrderStatus(latestOrder);
            } else {
                Toast.makeText(this, "No hay pedidos registrados aún", Toast.LENGTH_SHORT).show();
            }
        });

        btnConfirmarPedido.setOnClickListener(v -> locationHelper.checkCampusProximity((withinRange, message) -> {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            if (withinRange) {
                cartViewModel.placeOrder("alumno_demo_01");
            }
        }));

        MenuViewModel menuViewModel = new ViewModelProvider(this).get(MenuViewModel.class);
        menuViewModel.getMenuItems().observe(this, adapter::setItems);
        menuViewModel.getErrorMessage().observe(this, msg -> {
            if (msg != null) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
