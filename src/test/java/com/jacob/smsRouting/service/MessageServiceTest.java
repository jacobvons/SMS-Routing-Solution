package com.jacob.smsRouting.service;

import com.jacob.smsRouting.model.Carrier;
import com.jacob.smsRouting.model.Message;
import com.jacob.smsRouting.model.MessageFormat;
import com.jacob.smsRouting.model.MessageStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageServiceTest {

    private MessageService messageService;
    private OptOutService optOutService;
    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        optOutService = new OptOutService();
        routingService = new RoutingService();
        messageService = new MessageService(optOutService, routingService);
    }

    @Test
    void testCreateMessage_ValidNumber_CreatesMessage() {
        String destinationNumber = "+61491570156";
        String content = "Hello world";
        MessageFormat format = MessageFormat.SMS;

        Message message = messageService.createMessage(destinationNumber, content, format);

        assertNotNull(message);
        assertNotNull(message.getId());
        assertEquals(destinationNumber, message.getDestinationNumber());
        assertEquals(content, message.getContent());
        assertEquals(format, message.getFormat());
        assertNotNull(message.getCarrier());
        assertEquals(MessageStatus.SENT, message.getStatus());
    }

    @Test
    void testCreateMessage_OptedOutNumber_BlocksMessage() {
        String destinationNumber = "+61491570156";
        optOutService.addOptOut(destinationNumber);
        String content = "Hello world";
        MessageFormat format = MessageFormat.SMS;

        Message message = messageService.createMessage(destinationNumber, content, format);

        assertNotNull(message);
        assertEquals(MessageStatus.BLOCKED, message.getStatus());
        assertNull(message.getCarrier());
    }

    @Test
    void testGetMessage_ExistingId_ReturnsMessage() {
        String destinationNumber = "+61491570156";
        String content = "Hello world";
        MessageFormat format = MessageFormat.SMS;

        Message createdMessage = messageService.createMessage(destinationNumber, content, format);
        Message retrievedMessage = messageService.getMessage(createdMessage.getId());

        assertNotNull(retrievedMessage);
        assertEquals(createdMessage.getId(), retrievedMessage.getId());
        assertEquals(createdMessage.getDestinationNumber(), retrievedMessage.getDestinationNumber());
    }

    @Test
    void testGetMessage_NonExistentId_ReturnsNull() {
        Message message = messageService.getMessage(java.util.UUID.randomUUID());
        assertNull(message);
    }
}
