package com.smartqueue.service;

import com.smartqueue.model.Store;
import com.smartqueue.repository.StoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StoreService {

    @Autowired
    private StoreRepository storeRepository;

    public Store addStore(Store store) {
        return storeRepository.save(store);
    }

    public Store updateStore(Long id, Store updatedStore) {
        Optional<Store> existing = storeRepository.findById(id);
        if (existing.isPresent()) {
            Store store = existing.get();
            store.setName(updatedStore.getName());
            store.setAddress(updatedStore.getAddress());
            store.setPhone(updatedStore.getPhone());
            return storeRepository.save(store);
        }
        return null;
    }

    public boolean deleteStore(Long id) {
        if (storeRepository.existsById(id)) {
            storeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Store> getAllStores() {
        return storeRepository.findAll();
    }

    public Optional<Store> getStoreById(Long id) {
        return storeRepository.findById(id);
    }
}
