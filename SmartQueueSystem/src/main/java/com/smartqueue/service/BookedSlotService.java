////utli aivg lvqy pqml
package com.smartqueue.service;
import com.smartqueue.model.Slot;
import com.smartqueue.model.Store;
import com.smartqueue.model.User;
import com.smartqueue.repository.BookedSlotRepository;
import com.smartqueue.repository.StoreRepository;
import com.smartqueue.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
@Service
public class BookedSlotService {
    @Autowired
    private BookedSlotRepository slotRepository;
    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService; // ✅ New

    // ✅ Book a slot
    public Slot bookSlot(Long userId, Long storeId, String date, String time) {
    	LocalDate bookingDate = LocalDate.parse(date);
        LocalTime bookingTime = LocalTime.parse(time.length() == 5 ? time + ":00" : time);
        List<Slot> availableSlots = slotRepository.findByStoreIdAndDateAndStatus(storeId, LocalDate.parse(date), "AVAILABLE");
        Slot slot = availableSlots.stream()
                .filter(s -> s.getTime().toString().startsWith(time))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Slot not available"));

        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Store store = storeRepository.findById(storeId).orElseThrow(() -> new RuntimeException("Store not found"));

        slot.setUser(user);
        slot.setStore(store);
        slot.setDate(bookingDate);
        slot.setTime(bookingTime);
        slot.setStatus("BOOKED");
        slot.setTokenNumber(slot.getTokenNumber() + 1);
        Slot savedSlot = slotRepository.save(slot);
        // ✅ Send booking confirmation email
        String subject = "Booking Confirmed - Smart Queue";
        String body = "Hello " + user.getName() + ",\n\nYour booking is confirmed.\n\n"
                + "Store: " + store.getName()
                + "\nDate: " + date
                + "\nTime: " + time
                + "\n\nThank you for using Smart Queue!";
        emailService.sendEmail(user.getEmail(), subject, body);
        System.out.println(slot.getUser().getEmail());

        return savedSlot;
    }

    // ✅ Get user's bookings
    public List<Slot> getBookingsByUser(Long userId) {
        return slotRepository.findByUserId(userId);
    }

    // ✅ Cancel booking
    public void cancelBooking(Long slotId) {
        Slot slot = slotRepository.findById(slotId).orElseThrow(() -> new RuntimeException("Slot not found"));
        slot.setStatus("CANCELLED");
        slotRepository.save(slot);

        // ✅ Send cancellation email
        String subject = "Booking Cancelled - Smart Queue";
        String body = "Hi " + slot.getUser().getName() + ",\n\nYour booking has been cancelled.\n\n"
                + "Store: " + slot.getStore().getName()
                + "\nDate: " + slot.getDate()
                + "\nTime: " + slot.getTime()
                + "\n\nYou can rebook anytime from your dashboard.";
        emailService.sendEmail(slot.getUser().getEmail(), subject, body);
        System.out.println(slot.getUser().getEmail());

    }

    // ✅ Delete cancelled booking
    public void deleteBooking(Long slotId) {
        slotRepository.deleteById(slotId);
    }

    // ✅ Mark booking as completed
    public void markBookingAsCompleted(Long slotId) {
        Slot slot = slotRepository.findById(slotId).orElseThrow(() -> new RuntimeException("Slot not found"));
        slot.setStatus("COMPLETED");
        slotRepository.save(slot);

        // ✅ Send completion email
        String subject = "Booking Completed - Smart Queue";
        String body = "Hi " + slot.getUser().getName() + ",\n\nYour booking is marked as completed.\n\n"
                + "Store: " + slot.getStore().getName()
                + "\nDate: " + slot.getDate()
                + "\nTime: " + slot.getTime()
                + "\n\nWe hope you had a great experience!";
        emailService.sendEmail(slot.getUser().getEmail(), subject, body);
        System.out.println(slot.getUser().getEmail());
    }

    // ✅ Get available slots (created by manager)
    public List<Slot> getAvailableSlots(Long storeId, String date) {
        return slotRepository.findByStoreIdAndDateAndStatus(storeId, LocalDate.parse(date), "AVAILABLE");
    }
}

