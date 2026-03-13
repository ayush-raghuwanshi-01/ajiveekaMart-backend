package com.mapit.sup.trade.exception;

/**
 * 
 * @author Manoj Sethiya
 */
public class ResourceNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
