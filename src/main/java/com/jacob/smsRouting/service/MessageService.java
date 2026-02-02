package com.jacob.smsRouting.service;

import com.jacob.smsRouting.model.Carrier;
import com.jacob.smsRouting.model.Message;
import com.jacob.smsRouting.model.MessageFormat;
import com.jacob.smsRouting.model.MessageStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class MessageService {
    private final ConcurrentMap<UUID, Message> messages = new ConcurrentHashMap<>();
    private final OptOutService optOutService;
    private final RoutingService routingService;

    public MessageService(OptOutService optOutService, RoutingService routingService) {
        this.optOutService = optOutService;
        this.routingService = routingService;
    }

    public Message createMessage(String destinationNumber, String content, MessageFormat format) {
        Message.Builder messageBuilder = Message.builder()
                .destinationNumber(destinationNumber)
                .content(content)
                .format(format);

        // Check if number is opted out
        if (optOutService.isOptedOut(destinationNumber)) {
            messageBuilder.status(MessageStatus.BLOCKED)
                    .carrier(null);
        } else {
            // Route to carrier and mark as sent
            Carrier carrier = routingService.routeByPhoneNumber(destinationNumber);
            messageBuilder.carrier(carrier)
                    .status(MessageStatus.SENT); // Move from PENDING to SENT after routing
        }

        Message message = messageBuilder.build();
        messages.put(message.getId(), message);
        return message;
    }

    public Message getMessage(UUID id) {
        return messages.get(id);
    }
}
