package com.taller.library.exception;

/**
 * Excepción lanzada cuando se intenta crear un usuario que ya existe
 */
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}