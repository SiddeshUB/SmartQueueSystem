//package com.smartqueue.service;
//
//import com.smartqueue.model.Slot;
//import com.smartqueue.model.Store;
//import com.smartqueue.repository.SlotRepository;
//
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDate;
//import java.time.LocalTime;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class SlotService {
//
//    private final SlotRepository slotRepository;
//
//    public SlotService(SlotRepository slotRepository) {
//        this.slotRepository = slotRepository;
//    }
//
//    public Slot createSlot(Store store, LocalDate date, LocalTime time, int tokenNumber) {
//        Slot slot = new Slot();
//        slot.setStore(store);
//        slot.setDate(date);
//        slot.setTime(time);
//        slot.setTokenNumber(tokenNumber);
//        slot.setStatus("AVAILABLE");
//        return slotRepository.save(slot);
//    }
//
//    public List<Slot> getAllSlotsForStore(Store store) {
//        return slotRepository.findByStore(store);
//    }
//
//    public boolean deleteSlot(Long id) {
//        if (slotRepository.existsById(id)) {
//            slotRepository.deleteById(id);
//            return true;
//        }
//        return false;
//    }
//
//    public Optional<Slot> setSlotStatus(Long id, String status) {
//        Optional<Slot> slotOpt = slotRepository.findById(id);
//        if (slotOpt.isPresent()) {
//            Slot slot = slotOpt.get();
//            slot.setStatus(status);
//            slotRepository.save(slot);
//        }
//        return slotOpt;
//    }
//}

// src/main/java/com/smartqueue/service/SlotService.java
package com.smartqueue.service;

import com.smartqueue.model.Slot;
import com.smartqueue.model.Store;
import com.smartqueue.model.StoreManager;
import com.smartqueue.repository.SlotRepository;
import com.smartqueue.repository.StoreRepository;
import com.smartqueue.repository.StoreManagerRepository; // if exists
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SlotService {

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private StoreManagerRepository managerRepository; // optional; used to validate ownership

    // Validate manager owns the store
    public boolean managerOwnsStore(Long managerId, Long storeId) {
        Optional<Store> storeOpt = storeRepository.findById(storeId);
        if (storeOpt.isEmpty()) return false;
        Store store = storeOpt.get();
        return store.getManager() != null && store.getManager().getId().equals(managerId);
    }

    public Slot createSlot(Slot slot) {
        return slotRepository.save(slot);
    }

    public List<Slot> createRangeSlots(Long storeId,
                                       LocalDate fromDate,
                                       LocalDate toDate,
                                       LocalTime startTime,
                                       LocalTime endTime,
                                       int intervalMinutes,
                                       int tokenNumber) {

        Store store = storeRepository.findById(storeId).orElseThrow();
        List<Slot> created = new ArrayList<>();

        for (LocalDate date = fromDate; !date.isAfter(toDate); date = date.plusDays(1)) {
            LocalTime t = startTime;
            while (!t.isAfter(endTime)) {
                // prevent duplicates
                if (!slotRepository.existsByStoreIdAndDateAndTime(storeId, date, t)) {
                    Slot slot = new Slot();
                    slot.setStore(store);
                    slot.setDate(date);
                    slot.setTime(t);
                    slot.setStatus("AVAILABLE");
                    slot.setTokenNumber(tokenNumber);
                    created.add(slotRepository.save(slot));
                }
                t = t.plusMinutes(intervalMinutes);
            }
        }
        return created;
    }

    public List<Slot> getSlotsForStore(Long storeId, LocalDate date) {
        return slotRepository.findByStoreIdAndDate(storeId, date);
    }

    public Optional<Slot> getSlot(Long id) {
        return slotRepository.findById(id);
    }

    public Slot updateSlot(Slot slot) {
        return slotRepository.save(slot);
    }

    public void deleteSlot(Long id) {
        slotRepository.deleteById(id);
    }

    public List<Slot> getAllSlotsForManager(Long managerId) {
        return slotRepository.findByStore_Manager_Id(managerId);
    }
    public Slot createSlot(Long storeId, Slot slot) {
    	Store store = storeRepository.findById(storeId).orElseThrow();
//        Store store = slotRepository.findById(storeId).orElseThrow(() -> new RuntimeException("Store not found"));
        if (slotRepository.existsByStoreIdAndDateAndTime(storeId, slot.getDate(), slot.getTime())) {
            throw new RuntimeException("Slot already exists at this time");
        }
        slot.setStore(store);
        slot.setStatus("AVAILABLE");
        return slotRepository.save(slot);
    }

    public List<Slot> getSlotsByStore(Long storeId) {
        return slotRepository.findByStoreId(storeId);
    }

    public Slot updateSlotStatus(Long slotId, String status) {
        Slot slot = slotRepository.findById(slotId).orElseThrow(() -> new RuntimeException("Slot not found"));
        slot.setStatus(status);
        return slotRepository.save(slot);
    }

//    public void deleteSlot(Long slotId) {
//        slotRepo.deleteById(slotId);
//    }
    
    public List<Slot> getAvailableSlots(Long storeId, String date) {
        LocalDate localDate = LocalDate.parse(date); // convert String to LocalDate
        return slotRepository.findByStoreIdAndDateAndStatus(storeId, localDate, "AVAILABLE");
    }
    }

