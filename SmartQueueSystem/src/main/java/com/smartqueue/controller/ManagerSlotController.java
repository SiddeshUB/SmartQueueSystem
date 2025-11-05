package com.smartqueue.controller;

import com.smartqueue.model.Slots;
import com.smartqueue.repository.SlotRepository;
import com.smartqueue.service.ManagerSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/managerslot")
@CrossOrigin(origins = "http://localhost:3000")
public class ManagerSlotController {

    @Autowired
    private ManagerSlotService slotService;
    @Autowired
    private SlotRepository slotRepository;

    // ✅ Get all slots for a store
    @GetMapping("/{storeId}")
    public List<Slots> getSlotsByStore(@PathVariable Long storeId) {
        return slotService.getSlotsByStore(storeId);
    }

    // ✅ Add new slot
    @PostMapping("/{storeId}/add")
    public Slots addSlot(@PathVariable Long storeId, @RequestBody Map<String, Object> payload) {
        LocalDate date = LocalDate.parse(payload.get("date").toString());
        LocalTime time = LocalTime.parse(payload.get("time").toString());
        int tokenNumber = payload.get("tokenNumber") != null
                ? Integer.parseInt(payload.get("tokenNumber").toString())
                : 1;
        return slotService.addSlot(storeId, date, time, tokenNumber);
    }

    // ✅ Delete slot
    @DeleteMapping("/{id}")
    public void deleteSlot(@PathVariable Long id) {
        slotService.deleteSlot(id);
    }

    // ✅ Update slot status
    @PutMapping("/{id}/status")
    public Slots updateStatus(@PathVariable Long id, @RequestParam String status) {
        return slotService.updateStatus(id, status);
    }

    // ✅ Get available slots for user booking
    @GetMapping("/available")
    public List<Slots> getAvailableSlots(@RequestParam Long storeId, @RequestParam String date) {
        return slotService.getAvailableSlots(storeId, LocalDate.parse(date));
    }
    
 // ✅ Update slot details (edit date, time, tokenNumber)
    @PutMapping("/{id}")
    public Slots updateSlot(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        LocalDate date = LocalDate.parse(payload.get("date").toString());
        LocalTime time = LocalTime.parse(payload.get("time").toString());
        int tokenNumber = payload.get("tokenNumber") != null
                ? Integer.parseInt(payload.get("tokenNumber").toString())
                : 1;

        return slotService.updateSlot(id, date, time, tokenNumber);
    }
    
 // ✅ Analytics for dashboard
    @GetMapping("/{managerId}/store/{storeId}/stats")
    public ResponseEntity<?> getStoreStats(
            @PathVariable Long managerId,
            @PathVariable Long storeId) {

        try {
            LocalDate today = LocalDate.now();
            LocalDate startOfWeek = today.with(DayOfWeek.MONDAY);
            LocalDate endOfWeek = today.with(DayOfWeek.SUNDAY);

            // Count bookings for today and this week
            long dailyBookings = slotRepository.countByStoreIdAndDateAndStatus(storeId, today, "BOOKED");
            long weeklyBookings = slotRepository.countByStoreIdAndDateBetweenAndStatus(storeId, startOfWeek, endOfWeek, "BOOKED");

            // Slot distribution by status
            List<Object[]> slotData = slotRepository.countSlotsByStatus(storeId);
            List<Map<String, Object>> slotStats = new ArrayList<>();

            for (Object[] row : slotData) {
                Map<String, Object> map = new HashMap<>();
                map.put("status", row[0]);
                map.put("count", row[1]);
                slotStats.add(map);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("daily", dailyBookings);
            response.put("weekly", weeklyBookings);
            response.put("slots", slotStats);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error fetching stats");
        }
    }
}

