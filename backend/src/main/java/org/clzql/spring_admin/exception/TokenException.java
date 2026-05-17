package org.clzql.spring_admin.exception;

/**
 * Token过期异常
 */
public class TokenException extends Exception {

	public TokenException(String message) {
		super(message);
	}
}
