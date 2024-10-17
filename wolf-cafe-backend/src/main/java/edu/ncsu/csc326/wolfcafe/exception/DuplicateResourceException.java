package edu.ncsu.csc326.wolfcafe.exception;

public class DuplicateResourceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public DuplicateResourceException(String message) {
        super(message);
    }
}