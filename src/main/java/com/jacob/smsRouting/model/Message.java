package com.jacob.smsRouting.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Message {
    private final UUID id;
    private final String destinationNumber;
    private final String content;
    private final MessageFormat format;
    private final MessageStatus status;
    private final Carrier carrier;
    private final LocalDateTime timestamp;

    private Message(Builder builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID();
        this.destinationNumber = builder.destinationNumber;
        this.content = builder.content;
        this.format = builder.format;
        this.status = builder.status != null ? builder.status : MessageStatus.PENDING;
        this.carrier = builder.carrier;
        this.timestamp = builder.timestamp != null ? builder.timestamp : LocalDateTime.now();
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .id(this.id)
                .destinationNumber(this.destinationNumber)
                .content(this.content)
                .format(this.format)
                .status(this.status)
                .carrier(this.carrier)
                .timestamp(this.timestamp);
    }

    public UUID getId() {
        return id;
    }

    public String getDestinationNumber() {
        return destinationNumber;
    }

    public String getContent() {
        return content;
    }

    public MessageFormat getFormat() {
        return format;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public Carrier getCarrier() {
        return carrier;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public static class Builder {
        private UUID id;
        private String destinationNumber;
        private String content;
        private MessageFormat format;
        private MessageStatus status;
        private Carrier carrier;
        private LocalDateTime timestamp;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder destinationNumber(String destinationNumber) {
            this.destinationNumber = destinationNumber;
            return this;
        }

        public Builder content(String content) {
            this.content = content;
            return this;
        }

        public Builder format(MessageFormat format) {
            this.format = format;
            return this;
        }

        public Builder status(MessageStatus status) {
            this.status = status;
            return this;
        }

        public Builder carrier(Carrier carrier) {
            this.carrier = carrier;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Message build() {
            return new Message(this);
        }
    }
}
