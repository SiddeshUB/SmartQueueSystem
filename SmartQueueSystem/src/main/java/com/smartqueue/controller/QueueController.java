package com.smartqueue.controller;

import com.smartqueue.model.Slot;
import com.smartqueue.model.SmsLog;
import com.smartqueue.model.Store;
import com.smartqueue.model.User;
import com.smartqueue.repository.SlotRepository;
import com.smartqueue.repository.SmsLogRepository;
import com.smartqueue.repository.StoreRepository;
import com.smartqueue.repository.UserRepository;
import com.smartqueue.service.EmailService;
import com.smartqueue.service.QueueService;

import org.springframework.security.oauth2.jwt.Jwt;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/slots")
@CrossOrigin(origins = "http://localhost:3000")
public class QueueController {

    @Autowired
    private QueueService queueService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StoreRepository storeRepository;
    
    @Autowired
    private SlotRepository slotRepository;
    
    @Autowired
    private SmsLogRepository smsLogRepository;
    @Autowired
    private EmailService emailService; 

    @PostMapping("/book")
    public ResponseEntity<String> bookSlot(
        @RequestParam Long userId,
        @RequestParam Long storeId,
        @RequestParam String date,
        @RequestParam String time
    ) {
        User user = userRepository.findById(userId).orElseThrow();
        Store store = storeRepository.findById(storeId).orElseThrow();
        LocalDate localDate = LocalDate.parse(date);
        LocalTime localTime = LocalTime.parse(time);

        queueService.bookSlot(user, store, localDate, localTime);

        return ResponseEntity.ok("Slot booked successfully.");
    }

    @GetMapping("/wait-time")
    public long getWaitTime(@RequestParam Long storeId, @RequestParam String date) {
        return queueService.getEstimatedWaitTime(storeId, LocalDate.parse(date));
    }
    @GetMapping("/store/{storeId}/today")
    public List<Slot> getTodaySlots(@PathVariable Long storeId) {
        System.out.println("Fetching queue for store: " + storeId + " on " + LocalDate.now());
        List<Slot> slots = queueService.getSlotsForStore(storeId, LocalDate.now());
        System.out.println("Found slots: " + slots.size());
        return slots;
    }
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    @PutMapping("/{slotId}/complete")
    public ResponseEntity<?> completeSlot(@PathVariable Long slotId) {
        // Call your service to mark the slot as complete
    	queueService.markSlotCompleted(slotId);
        return ResponseEntity.ok().body("Slot marked as completed");
    }

    @GetMapping("/today/count")
    public long getTodayBookingCount() {
        return slotRepository.countByDate(LocalDate.now());
    }
    @GetMapping("/today/queue")
    public long getTodayQueueCount() {
        return slotRepository.countByDateAndStatus(LocalDate.now(), "BOOKED");
    }
    @GetMapping("/logs/recent")
    public List<SmsLog> getRecentLogs() {
        return smsLogRepository.findTop5ByOrderByTimestampDesc();
    }
//    @PutMapping("/slot/{slotId}/status")
//    public ResponseEntity<String> updateSlotStatus(
//        @PathVariable Long slotId,
//        @RequestParam String status
//    ) {
//        Slot slot = slotRepository.findById(slotId)
//            .orElseThrow(() -> new RuntimeException("Slot not found"));
//
//        slot.setStatus(status);
//        slotRepository.save(slot);
//
//        return ResponseEntity.ok("Slot status updated to " + status);
//    }
    
    @PutMapping("/slot/{slotId}/status")
    public ResponseEntity<String> updateSlotStatus(
            @PathVariable Long slotId,
            @RequestParam String status) {

        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        slot.setStatus(status);
        slotRepository.save(slot);

        // ✅ Send email notification when marked as COMPLETED
        if ("COMPLETED".equalsIgnoreCase(status)) {
            try {
                String subject = "Booking Completed - Smart Queue";
                String body = "Hi " + slot.getUser().getName() + ",\n\n"
                        + "Your booking has been marked as completed.\n\n"
                        + "Store: " + slot.getStore().getName()
                        + "\nDate: " + slot.getDate()
                        + "\nTime: " + slot.getTime()
                        + "\n\nThank you for using Smart Queue!";
                
                emailService.sendEmail(slot.getUser().getEmail(), subject, body);
                System.out.println("✅ Completion email sent to: " + slot.getUser().getEmail());
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("⚠️ Failed to send completion email: " + e.getMessage());
            }
        }

        return ResponseEntity.ok("Slot status updated to " + status);
    }

    
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Slot>> getUserSlots(@PathVariable Long userId, @AuthenticationPrincipal Jwt jwt) {
        Long jwtUserId = jwt.getClaim("userId");

        if (!userId.equals(jwtUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to view others' bookings.");
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        List<Slot> slots = slotRepository.findByUser(user);
        return ResponseEntity.ok(slots);
    }
    @PutMapping("/{slotId}/cancel")
    public ResponseEntity<String> cancelSlot(@PathVariable Long slotId) {
        Slot slot = slotRepository.findById(slotId)
            .orElseThrow(() -> new RuntimeException("Slot not found"));
        
        slot.setStatus("CANCELLED");
        slotRepository.save(slot);	

        return ResponseEntity.ok("Slot cancelled successfully");
    }
    @GetMapping("/manager/{managerId}/bookings")
    public List<Slot> getManagerBookings(@PathVariable Long managerId) {
        return queueService.getSlotsByManager(managerId);
    }
    @GetMapping("/booked")
    public ResponseEntity<List<Slot>> getBookedSlots(
            @RequestParam Long storeId,
            @RequestParam String date) {

        LocalDate bookingDate = LocalDate.parse(date);
        List<Slot> bookedSlots = slotRepository.findByStoreIdAndDateAndStatus(storeId, bookingDate, "BOOKED");
        return ResponseEntity.ok(bookedSlots);
    }
    @DeleteMapping("delete/{id}")
    public ResponseEntity<String> deleteBooking(@PathVariable Long id) {
        Optional<Slot> slotOpt = slotRepository.findById(id);
        if (slotOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found");
        }

        slotRepository.deleteById(id);
        return ResponseEntity.ok("Booking deleted successfully");
    }
}
