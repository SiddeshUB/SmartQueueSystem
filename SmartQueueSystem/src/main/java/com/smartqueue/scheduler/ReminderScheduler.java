package com.smartqueue.scheduler;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.smartqueue.model.Slot;
import com.smartqueue.repository.SlotRepository;
import com.smartqueue.service.TwilioService;

@Component
public class ReminderScheduler {

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private TwilioService twilioService;

    @Scheduled(fixedRate = 5 * 60 * 1000) // Every 5 minutes
    public void sendUpcomingSlotReminders() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // 10-minute window
        LocalTime lowerBound = now.plusMinutes(9);
        LocalTime upperBound = now.plusMinutes(11);

        List<Slot> slots = slotRepository.findByDateAndStatus(today, "BOOKED");

        for (Slot slot : slots) {
            if (slot.getTime().isAfter(lowerBound) && slot.getTime().isBefore(upperBound)) {
                String phone = slot.getUser().getPhone();
                String message = String.format("Hi %s, your slot at %s is coming up at %s. Please reach on time.",
                        slot.getUser().getName(),
                        slot.getStore().getName(),
                        slot.getTime().toString());

                try {
                    twilioService.sendSms(phone, message);
                } catch (Exception e) {
                    System.out.println("SMS Failed: " + e.getMessage());
                }
            }
        }
    }
}
