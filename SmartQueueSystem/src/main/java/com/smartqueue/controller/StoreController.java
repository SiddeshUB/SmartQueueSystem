package com.smartqueue.controller;

import com.smartqueue.model.Store;
import com.smartqueue.service.StoreService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend to access
public class StoreController {

    @Autowired
    private StoreService storeService;

    // ➕ Add Store
    @PostMapping("/add")
    public ResponseEntity<Store> addStore(@RequestBody Store store) {
        return ResponseEntity.ok(storeService.addStore(store));
    }

    // ✏️ Update Store
    @PutMapping("/update/{id}")
    public ResponseEntity<Store> updateStore(@PathVariable Long id, @RequestBody Store store) {
        Store updated = storeService.updateStore(id, store);
        return updated != null
                ? ResponseEntity.ok(updated)
                : ResponseEntity.notFound().build();
    }

    // ❌ Delete Store
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteStore(@PathVariable Long id) {
        boolean deleted = storeService.deleteStore(id);
        return deleted
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    // 📄 Get All Stores
    @GetMapping("/all")
    public ResponseEntity<List<Store>> getAllStores() {
        return ResponseEntity.ok(storeService.getAllStores());
    }

    // 📄 Get Store By ID
    @GetMapping("/{id}")
    public ResponseEntity<Store> getStoreById(@PathVariable Long id) {
        return storeService.getStoreById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
