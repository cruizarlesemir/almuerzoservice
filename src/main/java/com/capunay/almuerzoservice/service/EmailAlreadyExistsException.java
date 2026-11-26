package com.capunay.almuerzoservice.service;

/**
 * Excepción lanzada cuando se intenta registrar un email ya existente.
 */
public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
