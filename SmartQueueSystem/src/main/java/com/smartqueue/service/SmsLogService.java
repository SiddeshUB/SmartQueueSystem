package com.smartqueue.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.smartqueue.model.SmsLog;
import com.smartqueue.repository.SmsLogRepository;

@Service
public class SmsLogService {

    @Autowired
    private SmsLogRepository smsLogRepository;

    public List<SmsLog> getRecentLogs() {
        return smsLogRepository.findTop10ByOrderByTimestampDesc();
    }
}

