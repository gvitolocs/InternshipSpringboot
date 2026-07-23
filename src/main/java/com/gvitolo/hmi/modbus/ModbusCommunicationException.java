package com.gvitolo.hmi.modbus;

public class ModbusCommunicationException extends RuntimeException {
    public ModbusCommunicationException(String message) {
        super(message);
    }

    public ModbusCommunicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
