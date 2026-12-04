package com.papeleria.exception;

public class FileStorageException extends RuntimeException {

    public FileStorageException(String mensaje) {
        super(mensaje);
    }

    public FileStorageException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
