package com.tuinstituto.fasteat.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.tuinstituto.fasteat.data.MenuRepository;
import com.tuinstituto.fasteat.model.MenuItem;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class MenuViewModel extends ViewModel {

    private final MenuRepository menuRepository;
    private final MutableLiveData<List<MenuItem>> menuItems = new MutableLiveData<>(getFallbackMenuItems());
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private ListenerRegistration listenerRegistration;

    public MenuViewModel() {
        this.menuRepository = new MenuRepository();
        startListeningMenu();
    }

    public LiveData<List<MenuItem>> getMenuItems() {
        return menuItems;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    private void startListeningMenu() {
        listenerRegistration = menuRepository.listenAvailableMenu(new MenuRepository.MenuCallback() {
            @Override
            public void onMenuUpdated(List<MenuItem> menuList) {
                List<MenuItem> itemsToShow = (menuList != null && !menuList.isEmpty())
                        ? menuList
                        : getFallbackMenuItems();
                menuItems.setValue(itemsToShow);
            }

            @Override
            public void onError(Exception e) {
                menuItems.setValue(getFallbackMenuItems());
                errorMessage.setValue("Mostrando menú de prueba: " + (e != null ? e.getMessage() : ""));
            }
        });
    }

    private List<MenuItem> getFallbackMenuItems() {
        String pkg = "android.resource://com.tuinstituto.fasteat/drawable/";
        List<MenuItem> fallback = new ArrayList<>();
        fallback.add(buildFallbackItem("1", "Tacos de bistec (3 pzas)", 35.0, true, pkg + "tacos"));
        fallback.add(buildFallbackItem("2", "Quesadilla con queso", 25.0, true, pkg + "ques"));
        fallback.add(buildFallbackItem("3", "Torta de milanesa", 45.0, true, pkg + "torta"));
        fallback.add(buildFallbackItem("4", "Agua de horchata (500 ml)", 18.0, true, pkg + "agua"));
        fallback.add(buildFallbackItem("5", "Café americano", 22.0, true, pkg + "cafe"));
        return fallback;
    }

    private MenuItem buildFallbackItem(String id, String nombre, double precio, boolean disponible, String imagenUrl) {
        MenuItem item = new MenuItem();
        invokeSetter(item, new String[]{"setId", "setItemId"}, String.class, id);
        invokeSetter(item, new String[]{"setNombre", "setName", "setTitulo", "setTitle"}, String.class, nombre);
        invokeSetter(item, new String[]{"setPrecio", "setPrice"}, double.class, precio);
        invokeSetter(item, new String[]{"setDisponible", "setAvailable", "setActivo"}, boolean.class, disponible);
        invokeSetter(item, new String[]{"setImagenUrl", "setImageUrl", "setImagen", "setImage"}, String.class, imagenUrl);
        return item;
    }

    private <T> void invokeSetter(Object target, String[] methodNames, Class<T> paramType, T value) {
        for (String name : methodNames) {
            try {
                Method method = target.getClass().getMethod(name, paramType);
                method.invoke(target, value);
                return;
            } catch (Exception ignored) {
                // Intenta con el siguiente nombre posible
            }
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}