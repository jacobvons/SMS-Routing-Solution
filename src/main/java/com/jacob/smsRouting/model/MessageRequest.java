package com.jacob.smsRouting.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@JsonDeserialize(builder = MessageRequest.Builder.class)
public class MessageRequest {
    /**
     * E.164 international phone number format regex pattern.
     * Pattern breakdown:
     * - ^\+ : Must start with a plus sign
     * - [1-9] : First digit must be 1-9 (country codes don't start with 0)
     * - \d{1,14} : Followed by 1-14 additional digits (total 1-15 digits after +)
     * - $ : End of string (no extra characters allowed)
     * Examples: +61491570156, +6421234567, +12025551234
     */
    private static final String E164_PHONE_NUMBER_PATTERN = "^\\+[1-9]\\d{1,14}$";

    @NotBlank(message = "destination_number is required")
    @Pattern(regexp = E164_PHONE_NUMBER_PATTERN, message = "Invalid phone number format")
    private final String destination_number;

    @NotBlank(message = "content is required")
    private final String content;

    @NotNull(message = "format is required")
    private final MessageFormat format;

    private MessageRequest(Builder builder) {
        this.destination_number = builder.destination_number;
        this.content = builder.content;
        this.format = builder.format;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .destination_number(this.destination_number)
                .content(this.content)
                .format(this.format);
    }

    public String getDestination_number() {
        return destination_number;
    }

    public String getContent() {
        return content;
    }

    public MessageFormat getFormat() {
        return format;
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static class Builder {
        private String destination_number;
        private String content;
        private MessageFormat format;

        public Builder destination_number(String destination_number) {
            this.destination_number = destination_number;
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

        public MessageRequest build() {
            return new MessageRequest(this);
        }
    }
}
