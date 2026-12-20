package com.nfe_processor.exception;

public class XmlInvalidoException extends RuntimeException {

    public XmlInvalidoException(String message) {
        super(message);
    }

    public XmlInvalidoException(String message, Throwable cause) {
        super(message, cause);
    }
}