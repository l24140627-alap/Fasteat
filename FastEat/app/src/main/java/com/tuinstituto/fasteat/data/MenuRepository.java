package com.tuinstituto.fasteat.data;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.tuinstituto.fasteat.model.MenuItem;

import java.util.ArrayList;
import java.util.List;

public class MenuRepository {
    private static final String COLLECTION_MENU = "menu_items";
    private final FirebaseFirestore db;

    public MenuRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    public ListenerRegistration listenAvailableMenu(MenuCallback menuCallback) {
        return null;
    }

    public interface MenuCallback {
        void onMenuUpdated(List<MenuItem> items);
        void onError(Exception e);
    }

    public ListenerRegistration listenMenuItems(MenuCallback callback) {
        return db.collection(COLLECTION_MENU)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        callback.onError(error);
                        return;
                    }
                    List<MenuItem> items = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            MenuItem item = doc.toObject(MenuItem.class);
                            if (item != null) {
                                if (item.getId() == null || item.getId().isEmpty()) {
                                    item.setId(doc.getId());
                                }
                                items.add(item);
                            }
                        }
                    }
                    callback.onMenuUpdated(items);
                });
    }
}