package com.capunay.almuerzoservice.service;

/**
 * Excepción lanzada cuando un recurso no existe o no pertenece al usuario autenticado.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
