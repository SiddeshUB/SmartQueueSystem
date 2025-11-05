package com.smartqueue.service;

import com.smartqueue.model.Slots;
import com.smartqueue.model.Store;
import com.smartqueue.repository.ManagerSlotRepository;
import com.smartqueue.repository.StoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ManagerSlotService {

    @Autowired
    private ManagerSlotRepository slotRepo;

    @Autowired
    private StoreRepository storeRepo;

    public List<Slots> getSlotsByStore(Long storeId) {
        Store store = storeRepo.findById(storeId).orElseThrow(() -> new RuntimeException("Store not found"));
        return slotRepo.findByStore(store);
    }

    public Slots addSlot(Long storeId, LocalDate date, LocalTime time, int tokenNumber) {
        Store store = storeRepo.findById(storeId).orElseThrow(() -> new RuntimeException("Store not found"));
        Slots slot = new Slots();
        slot.setStore(store);
        slot.setDate(date);
        slot.setTime(time);
        slot.setTokenNumber(tokenNumber);
        slot.setStatus("AVAILABLE");
        return slotRepo.save(slot);
    }

    public void deleteSlot(Long id) {
        slotRepo.deleteById(id);
    }

    public Slots updateStatus(Long id, String status) {
        Slots slot = slotRepo.findById(id).orElseThrow(() -> new RuntimeException("Slot not found"));
        slot.setStatus(status);
        return slotRepo.save(slot);
    }

    public List<Slots> getAvailableSlots(Long storeId, LocalDate date) {
        Store store = storeRepo.findById(storeId).orElseThrow(() -> new RuntimeException("Store not found"));
        return slotRepo.findByStoreAndDate(store, date)
                .stream()
                .filter(s -> "AVAILABLE".equalsIgnoreCase(s.getStatus()))
                .toList();
    }

    public Slots updateSlot(Long id, LocalDate date, LocalTime time, int tokenNumber) {
        Slots slot = slotRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        slot.setDate(date);
        slot.setTime(time);
        slot.setTokenNumber(tokenNumber);

        return slotRepo.save(slot);
    }


}

