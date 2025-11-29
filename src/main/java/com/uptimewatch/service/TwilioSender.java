package com.uptimewatch.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TwilioSender {

    private final String fromNumber;

    public TwilioSender(@Value("${twilio.account-sid}") String sid,
                        @Value("${twilio.auth-token}") String token,
                        @Value("${twilio.whatsapp-from}") String fromNumber) {
        Twilio.init(sid, token);
        this.fromNumber = fromNumber;
    }

    /**
     * Send WhatsApp message. Returns Twilio SID on success.
     */
    public String sendWhatsApp(String toNumber, String body) {
        Message message = Message.creator(
                new PhoneNumber(toNumber),
                new PhoneNumber(fromNumber),
                body
        ).create();
        return message.getSid();
    }
}
