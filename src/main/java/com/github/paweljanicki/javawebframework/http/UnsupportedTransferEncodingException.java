package com.github.paweljanicki.javawebframework.http;

import java.io.IOException;

public class UnsupportedTransferEncodingException extends IOException {
	
	private static final long serialVersionUID = 3L;
	
	public UnsupportedTransferEncodingException() {
		super("Transfer encoding is unsupported");
	}
	
}
