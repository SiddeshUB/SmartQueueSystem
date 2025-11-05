//package com.smartqueue.controller;
//
//import com.smartqueue.model.Slot;
//import com.smartqueue.model.Slots;
//import com.smartqueue.model.Store;
//import com.smartqueue.model.User;
//import com.smartqueue.repository.SlotRepository;
//import com.smartqueue.repository.StoreRepository;
//import com.smartqueue.repository.UserRepository;
//import com.smartqueue.service.BookedSlotService;
//import com.smartqueue.service.ManagerSlotService;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDate;
//import java.time.LocalTime;
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/bookings")
//@CrossOrigin(origins = "http://localhost:3000")
//public class BookedSlotController {
//
//    @Autowired
//    private BookedSlotService bookedSlotService;
//
//    @Autowired
//    private ManagerSlotService slotService;
//    @Autowired
//    private SlotRepository slotRepository;
//
//    @Autowired
//    private StoreRepository storeRepository;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @PostMapping("/book")
//    public ResponseEntity<?> bookSlot(
//            @RequestParam Long userId,
//            @RequestParam Long storeId,
//            @RequestParam String date,
//            @RequestParam String time) {
//
//        System.out.println("📅 Booking attempt: user=" + userId + ", store=" + storeId + ", date=" + date + ", time=" + time);
//
//        try {
//            // Fetch User and Store from DB
//            User user = userRepository.findById(userId).orElse(null);
//            Store store = storeRepository.findById(storeId).orElse(null);
//
//            // Create new Slot object
//            Slot slot = new Slot();
//            slot.setUser(user);
//            slot.setStore(store);
//            slot.setDate(LocalDate.parse(date));
//            slot.setTime(LocalTime.parse(time));
//            slot.setStatus("BOOKED");
//            slot.setTokenNumber(0); 
//            // Save directly to slot table
//            Slot savedSlot = slotRepository.save(slot);
//
//            return ResponseEntity.ok(savedSlot);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.badRequest().body("❌ Booking failed: " + e.getMessage());
//        }
//    }
//    // ✅ Get all bookings of a user
//    @GetMapping("/user/{userId}")
//    public ResponseEntity<List<Slot>> getUserBookings(@PathVariable Long userId) {
//        return ResponseEntity.ok(bookedSlotService.getBookingsByUser(userId));
//    }
//
//    // ✅ Cancel a booked slot
//    @PutMapping("/{slotId}/cancel")
//    public ResponseEntity<?> cancelBooking(@PathVariable Long slotId) {
//        bookedSlotService.cancelBooking(slotId);
//        return ResponseEntity.ok("Booking cancelled");
//    }
//
//    // ✅ Delete a cancelled slot
//    @DeleteMapping("/delete/{slotId}")
//    public ResponseEntity<?> deleteBooking(@PathVariable Long slotId) {
//        bookedSlotService.deleteBooking(slotId);
//        return ResponseEntity.ok("Booking deleted");
//    }
//    @GetMapping("/available")
//    public List<Slots> getAvailableSlots(@RequestParam Long storeId, @RequestParam String date) {
//        return slotService.getAvailableSlots(storeId, LocalDate.parse(date));
//    }
//    
//    @GetMapping("/bookedSlots")
//    public ResponseEntity<List<String>> getBookedSlots(
//            @RequestParam Long storeId,
//            @RequestParam String date) {
//
//        LocalDate parsedDate = LocalDate.parse(date);
//        List<Slot> bookedSlots = slotRepository.findByStoreIdAndDateAndStatusIn(
//                storeId,
//                parsedDate,
//                List.of("BOOKED", "PENDING")
//        );
//
//        // Return only the time strings (HH:mm)
//        List<String> bookedTimes = bookedSlots.stream()
//                .map(slot -> slot.getTime().toString().substring(0, 5))
//                .toList();
//
//        return ResponseEntity.ok(bookedTimes);
//    }
//
//}
package com.smartqueue.controller;

import com.smartqueue.model.Slot;
import com.smartqueue.model.Slots;
import com.smartqueue.model.Store;
import com.smartqueue.model.User;
import com.smartqueue.repository.SlotRepository;
import com.smartqueue.repository.StoreRepository;
import com.smartqueue.repository.UserRepository;
import com.smartqueue.service.BookedSlotService;
import com.smartqueue.service.EmailService;
import com.smartqueue.service.ManagerSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:3000")
public class BookedSlotController {

    @Autowired
    private BookedSlotService bookedSlotService;

    @Autowired
    private ManagerSlotService slotService;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EmailService emailService; 
  @PostMapping("/book")
    public Slot bookSlot(Long userId, Long storeId, String date, String time) {
        LocalDate bookingDate = LocalDate.parse(date);
        LocalTime bookingTime = LocalTime.parse(time.length() == 5 ? time + ":00" : time);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));

        // ✅ Create new slot (no need for AVAILABLE status)
        Slot slot = new Slot();
        slot.setUser(user);
        slot.setStore(store);
        slot.setDate(bookingDate);
        slot.setTime(bookingTime);
        slot.setStatus("BOOKED");
        slot.setTokenNumber(0);

        Slot savedSlot = slotRepository.save(slot);

        // ✅ Send confirmation email
        String subject = "Booking Confirmed - Smart Queue";
        String body = "Hello " + user.getName() + ",\n\nYour booking is confirmed.\n\n"
                + "Store: " + store.getName()
                + "\nDate: " + date
                + "\nTime: " + time
                + "\n\nThank you for using Smart Queue!";
        try {
            emailService.sendEmail(user.getEmail(), subject, body);
            System.out.println("📧 Email sent to: " + user.getEmail());
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("❌ Email sending failed for: " + user.getEmail());
        }

        return savedSlot;
    }
    // ✅ Get all bookings of a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Slot>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(bookedSlotService.getBookingsByUser(userId));
    }

    // ✅ Cancel booking
    @PutMapping("/{slotId}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long slotId) {
        bookedSlotService.cancelBooking(slotId);
        return ResponseEntity.ok("Booking cancelled");
    }

    // ✅ Mark booking as completed
    @PutMapping("/{slotId}/complete")
    public ResponseEntity<?> completeBooking(@PathVariable Long slotId) {
        bookedSlotService.markBookingAsCompleted(slotId);
        return ResponseEntity.ok("Booking marked as completed");
    }

    // ✅ Delete cancelled booking
    @DeleteMapping("/delete/{slotId}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long slotId) {
        bookedSlotService.deleteBooking(slotId);
        return ResponseEntity.ok("Booking deleted");
    }

    // ✅ Available slots
    @GetMapping("/available")
    public List<Slots> getAvailableSlots(@RequestParam Long storeId, @RequestParam String date) {
        return slotService.getAvailableSlots(storeId, LocalDate.parse(date));
    }

    // ✅ Booked slots
    @GetMapping("/bookedSlots")
    public ResponseEntity<List<String>> getBookedSlots(
            @RequestParam Long storeId,
            @RequestParam String date) {

        LocalDate parsedDate = LocalDate.parse(date);
        List<Slot> bookedSlots = slotRepository.findByStoreIdAndDateAndStatusIn(
                storeId,
                parsedDate,
                List.of("BOOKED", "PENDING")
        );

        List<String> bookedTimes = bookedSlots.stream()
                .map(slot -> slot.getTime().toString().substring(0, 5))
                .toList();

        return ResponseEntity.ok(bookedTimes);
    }
}

