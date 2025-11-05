package com.smartqueue.service;

import com.smartqueue.model.Slot;
import com.smartqueue.model.User;
import com.smartqueue.model.Store;
import com.smartqueue.repository.SlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class QueueService {

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private TwilioService twilioService;

    public Slot bookSlot(User user, Store store, LocalDate date, LocalTime time) {
        int currentCount = slotRepository
                .findByStoreIdAndDateAndStatus(store.getId(), date, "BOOKED").size();

        Slot slot = new Slot();
        slot.setUser(user);
        slot.setStore(store);
        slot.setDate(date);
        slot.setTime(time);
        slot.setTokenNumber(currentCount + 1);
        slot.setStatus("BOOKED");

        Slot savedSlot = slotRepository.save(slot);

        // ✅ Send confirmation SMS
        String message = "Hi " + user.getName() + 
                         ", your SmartQueue slot at " + store.getName() + 
                         " is booked on " + date + " at " + time + 
                         ". Your token: " + savedSlot.getTokenNumber();
        twilioService.sendSms(user.getPhone(), message);

        return savedSlot;
    }

    public List<Slot> getSlotsForStore(Long storeId, LocalDate date) {
        return slotRepository.findByStoreIdAndDateAndStatus(storeId, date, "BOOKED");
    }

    public long getEstimatedWaitTime(Long storeId, LocalDate date) {
        List<Slot> slots = slotRepository.findByStoreIdAndDateAndStatus(storeId, date, "BOOKED");
        return slots.size() * 10; // 10 minutes per person
    }

    public void markSlotCompleted(Long slotId) {
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));
        slot.setStatus("COMPLETED");
        slotRepository.save(slot);

        // ✅ Send completion SMS
        String message = "Hi " + slot.getUser().getName() + 
                         ", your visit to " + slot.getStore().getName() + 
                         " has been completed. Thank you for using SmartQueue!";
        twilioService.sendSms(slot.getUser().getPhone(), message);
    }
    
    public void cancelSlot(Long slotId) {
        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));
        slot.setStatus("CANCELLED");
        slotRepository.save(slot);

        String message = "Hi " + slot.getUser().getName() + 
                         ", your SmartQueue slot at " + slot.getStore().getName() + 
                         " on " + slot.getDate() + " at " + slot.getTime() + 
                         " has been cancelled.";
        twilioService.sendSms(slot.getUser().getPhone(), message);
    }
    
    public List<Slot> getSlotsByManager(Long managerId) {
        return slotRepository.findByStore_Manager_Id(managerId);
    }


}

