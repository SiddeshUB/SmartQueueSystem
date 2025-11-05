package com.smartqueue.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.smartqueue.model.Slot;
import com.smartqueue.repository.SlotRepository;

@Component
public class AutoCancelJob {

    @Autowired
    private SlotRepository slotRepository;

    @Scheduled(fixedRate = 5 * 60 * 1000) // Every 5 minutes
    public void cancelMissedSlots() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        List<Slot> slots = slotRepository.findByDateAndStatus(today, "BOOKED");

        for (Slot slot : slots) {
            if (slot.getTime().plusMinutes(15).isBefore(now)) { // 15-min grace
                slot.setStatus("CANCELLED");
                slotRepository.save(slot);
            }
        }
    }
}

