package com.jacob.smsRouting.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import java.util.UUID;

@JsonDeserialize(builder = MessageResponse.Builder.class)
public class MessageResponse {
    private final UUID id;
    private final MessageStatus status;
    private final Carrier carrier;

    private MessageResponse(Builder builder) {
        this.id = builder.id;
        this.status = builder.status;
        this.carrier = builder.carrier;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .id(this.id)
                .status(this.status)
                .carrier(this.carrier);
    }

    public UUID getId() {
        return id;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public Carrier getCarrier() {
        return carrier;
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class Builder {
        private UUID id;
        private MessageStatus status;
        private Carrier carrier;

        public Builder id(UUID id) {
            this.id = id;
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

        public MessageResponse build() {
            return new MessageResponse(this);
        }
    }
}
