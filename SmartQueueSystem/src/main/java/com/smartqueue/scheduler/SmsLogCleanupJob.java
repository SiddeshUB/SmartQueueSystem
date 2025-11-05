package com.smartqueue.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.smartqueue.model.SmsLog;
import com.smartqueue.repository.SmsLogRepository;

@Component
public class SmsLogCleanupJob {

    @Autowired
    private SmsLogRepository smsLogRepository;

    @Scheduled(cron = "0 0 3 * * *") // Every day at 3 AM
    public void deleteOldLogs() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);
        List<SmsLog> oldLogs = smsLogRepository.findByTimestampBefore(cutoff);
        smsLogRepository.deleteAll(oldLogs);
        System.out.println("🧹 Deleted " + oldLogs.size() + " old SMS logs");
    }
}

