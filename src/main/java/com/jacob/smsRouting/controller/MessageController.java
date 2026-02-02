package com.jacob.smsRouting.controller;

import com.jacob.smsRouting.exception.MessageNotFoundException;
import com.jacob.smsRouting.model.Message;
import com.jacob.smsRouting.model.MessageRequest;
import com.jacob.smsRouting.model.MessageResponse;
import com.jacob.smsRouting.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(@Valid @RequestBody MessageRequest request) {
        Message message = messageService.createMessage(
            request.getDestination_number(),
            request.getContent(),
            request.getFormat()
        );

        MessageResponse response = MessageResponse.builder()
                .id(message.getId())
                .status(message.getStatus())
                .carrier(message.getCarrier())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MessageResponse> getMessageStatus(@PathVariable String id) {
        UUID messageId;
        try {
            messageId = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid message ID format. Expected UUID format, but received: " + id
            );
        }

        Message message = messageService.getMessage(messageId);
        if (message == null) {
            throw new MessageNotFoundException("No message found with ID: " + id);
        }

        MessageResponse response = MessageResponse.builder()
                .id(message.getId())
                .status(message.getStatus())
                .carrier(message.getCarrier())
                .build();

        return ResponseEntity.ok(response);
    }
}
