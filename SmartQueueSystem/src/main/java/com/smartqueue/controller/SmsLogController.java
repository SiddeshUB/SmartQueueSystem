package com.smartqueue.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.model.SmsLog;
import com.smartqueue.repository.SmsLogRepository;
import com.smartqueue.service.SmsLogService;

@RestController
@RequestMapping("/api/sms")
public class SmsLogController {
	 @Autowired
	    private SmsLogService smsLogService;

    @Autowired
    private SmsLogRepository smsLogRepository;

    @GetMapping("/logs")
    public List<SmsLog> getAllLogs() {
        return smsLogRepository.findAll(Sort.by(Sort.Direction.DESC, "timestamp"));
    }
    @GetMapping("/stats")
    public Map<String, Long> getSmsStats() {
        long total = smsLogRepository.count();
        long sent = smsLogRepository.countByStatus("SENT");
        long failed = smsLogRepository.countByStatus("FAILED");

        Map<String, Long> stats = new HashMap<>();
        stats.put("sent", sent);
        stats.put("failed", failed);
        stats.put("total", total);
        return stats;
    }
    @GetMapping("/recent")
    public List<SmsLog> getRecentSmsLogs() {
        return smsLogService.getRecentLogs();
    }
}

