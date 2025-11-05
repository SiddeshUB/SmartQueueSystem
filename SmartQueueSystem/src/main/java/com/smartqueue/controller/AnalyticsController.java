package com.smartqueue.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.repository.SlotRepository;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "http://localhost:3000")
public class AnalyticsController {

    @Autowired
    private SlotRepository slotRepository;

    @GetMapping("/today")
    public Map<String, Long> getTodayStats() {
        LocalDate today = LocalDate.now();
        long total = slotRepository.countByDate(today);
        long completed = slotRepository.countByDateAndStatus(today, "COMPLETED");
        long cancelled = slotRepository.countByDateAndStatus(today, "CANCELLED");
        long booked = slotRepository.countByDateAndStatus(today, "BOOKED");

        Map<String, Long> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("completed", completed);
        stats.put("cancelled", cancelled);
        stats.put("booked", booked);
        stats.put("noShow", total - completed); // approximate

        return stats;
    }

    @GetMapping("/last7days")
    public List<Map<String, Object>> getLast7DaysStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            long total = slotRepository.countByDate(date);
            long completed = slotRepository.countByDateAndStatus(date, "COMPLETED");

            Map<String, Object> day = new HashMap<>();
            day.put("date", date.toString());
            day.put("total", total);
            day.put("completed", completed);
            result.add(day);
        }
        return result;
    }
}

