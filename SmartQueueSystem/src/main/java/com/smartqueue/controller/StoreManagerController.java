package com.smartqueue.controller;
import com.smartqueue.config.JwtUtils;
import com.smartqueue.model.Store;
import com.smartqueue.model.StoreManager;
import com.smartqueue.repository.StoreRepository;
import com.smartqueue.service.StoreManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/manager")
@CrossOrigin(origins = "http://localhost:3000")
public class StoreManagerController {

    @Autowired
    private StoreManagerService managerService;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private JwtUtils jwtUtils;

    // ✅ Register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody StoreManager manager) {
        return ResponseEntity.ok(managerService.register(manager));
    }

    // ✅ Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody StoreManager manager) {
        Optional<StoreManager> found = managerService.login(manager.getEmail(), manager.getPassword());
        if (found.isPresent()) {
            StoreManager m = found.get();
            String token = JwtUtils.generateToken(m.getEmail());
            return ResponseEntity.ok(Map.of(
                    "id", m.getId(),
                    "name", m.getName(),
                    "token", token
            ));
        } else {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    // ✅ Add new store
    @PostMapping("/{managerId}/store")
    public ResponseEntity<?> addStore(@PathVariable Long managerId, @RequestBody Store store) {
        try {
            StoreManager manager = new StoreManager();
            manager.setId(managerId);
            store.setManager(manager);
            return ResponseEntity.ok(storeRepository.save(store));
        } catch (Exception e) {
            return ResponseEntity.status(403).body("Forbidden: Cannot add store for manager ID " + managerId);
        }
    }

    // ✅ Get manager store
    @GetMapping("/{managerId}/store")
    public ResponseEntity<?> getManagerStore(@PathVariable Long managerId) {
        try {
            return ResponseEntity.ok(storeRepository.findByManagerId(managerId));
        } catch (Exception e) {
            return ResponseEntity.status(403).body("Forbidden: Unauthorized access");
        }
    }

    // ✅ Update store details
    @PutMapping("/{managerId}/store/{storeId}")
    public ResponseEntity<?> updateStore(
            @PathVariable Long managerId,
            @PathVariable Long storeId,
            @RequestBody Store updatedStore) {

        Optional<Store> storeOpt = storeRepository.findById(storeId);
        if (storeOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Store not found");
        }

        Store store = storeOpt.get();

        // Ensure only the store owner can update
        if (!store.getManager().getId().equals(managerId)) {
            return ResponseEntity.status(403).body("Unauthorized to update this store");
        }

        store.setName(updatedStore.getName());
        store.setAddress(updatedStore.getAddress());
        store.setPhone(updatedStore.getPhone());

        Store saved = storeRepository.save(store);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/{managerId}/store/{storeId}/upload-image")
    public ResponseEntity<String> uploadStoreImage(
            @PathVariable Long managerId,
            @PathVariable Long storeId,
            @RequestParam("file") MultipartFile file) {

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body("No file selected");
            }

            // ✅ Create upload directory (outside target folder)
            String uploadDir = System.getProperty("user.dir") + "/uploads/store-images/";
            File directory = new File(uploadDir);
            if (!directory.exists()) directory.mkdirs();

            // ✅ Create unique file name
            String fileName = "store_" + storeId + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File destination = new File(uploadDir + fileName);

            // ✅ Save file physically
            file.transferTo(destination);

            // ✅ Save image path in DB
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new RuntimeException("Store not found"));
            store.setImageUrl("/uploads/store-images/" + fileName);
            storeRepository.save(store);

            return ResponseEntity.ok("Image uploaded successfully");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Upload failed: " + e.getMessage());
        }
    }
    
    

}

