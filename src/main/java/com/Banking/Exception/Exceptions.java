package com.banking.exception;

public class Exceptions {
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String msg) { super(msg); }
    }
    public static class InsufficientFundsException extends RuntimeException {
        public InsufficientFundsException(String msg) { super(msg); }
    }
    public static class AccountFrozenException extends RuntimeException {
        public AccountFrozenException(String msg) { super(msg); }
    }
    public static class DuplicateResourceException extends RuntimeException {
        public DuplicateResourceException(String msg) { super(msg); }
    }
    public static class UnauthorizedAccessException extends RuntimeException {
        public UnauthorizedAccessException(String msg) { super(msg); }
    }
}
