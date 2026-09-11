package com.epam.rd.autocode.assessment.appliances.exception;

public class ClientNotFoundException extends RuntimeException {
    
    public ClientNotFoundException(String message) {
        super(message);
    }
    
    public ClientNotFoundException(Long clientId) {
        super("Client not found with id: " + clientId);
    }
    
    public ClientNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
