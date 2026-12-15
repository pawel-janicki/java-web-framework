package com.github.paweljanicki.javawebframework.http;

import java.io.IOException;

public class ContentTooLargeException extends IOException {
	
	private static final long serialVersionUID = 1L;
	
	public ContentTooLargeException() {
		super("Request body is too large");
	}
	
}
