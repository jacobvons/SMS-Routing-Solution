package com.jacob.smsRouting.model;

/**
 * Message format types supported by Sinch messaging platform.
 */
public enum MessageFormat {
    /**
     * Short Message Service - Text messages (160 characters for GSM-7, 70 for UCS-2)
     */
    SMS,
    
    /**
     * Multimedia Messaging Service - Messages with media attachments
     */
    MMS,
    
    /**
     * Rich Communication Services - Enhanced messaging with rich features
     */
    RCS
}
