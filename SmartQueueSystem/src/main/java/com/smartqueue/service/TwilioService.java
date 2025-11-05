package com.smartqueue.service;
import com.smartqueue.model.SmsLog;
import com.smartqueue.repository.SmsLogRepository;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
@Service
public class TwilioService {
    @Value("${twilio.account_sid}")
    private String accountSid;
    @Value("${twilio.auth_token}")
    private String authToken;
    @Value("${twilio.trial_number}")
    private String trialNumber;
    @PostConstruct
    public void initTwilio() {
        Twilio.init(accountSid, authToken);
    }
    @Autowired
    private SmsLogRepository smsLogRepository;

    public void sendSms(String toPhoneNumber, String messageBody) {
        SmsLog log = new SmsLog();
        log.setPhoneNumber(toPhoneNumber);
        log.setMessage(messageBody);
        log.setTimestamp(LocalDateTime.now());

        try {
            Message message = Message.creator(
                    new PhoneNumber(toPhoneNumber),
                    new PhoneNumber(trialNumber),
                    messageBody
            ).create();

            log.setStatus("SENT");
            log.setSid(message.getSid());
            System.out.println("✅ SMS sent to " + toPhoneNumber);
        } catch (Exception e) {
            log.setStatus("FAILED");
            log.setSid(null);
            System.err.println("❌ SMS failed: " + e.getMessage());
        }
        smsLogRepository.save(log);
    }
}
