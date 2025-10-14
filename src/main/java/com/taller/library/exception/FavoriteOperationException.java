package com.taller.library.exception;

/**
 * Excepción lanzada cuando se intenta realizar una operación con favoritos
 * inválida
 */
public class FavoriteOperationException extends RuntimeException {
    public FavoriteOperationException(String message) {
        super(message);
    }
}