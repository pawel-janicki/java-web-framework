package com.github.paweljanicki.javawebframework.http;

import java.io.IOException;

public class BadRequestException extends IOException {
	
	private static final long serialVersionUID = 2L;
	
	public BadRequestException() {
		super("Request is incorrect");
	}
	
}
