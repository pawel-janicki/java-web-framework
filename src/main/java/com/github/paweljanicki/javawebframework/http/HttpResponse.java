package com.github.paweljanicki.javawebframework.http;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class HttpResponse {
	
	private int statusCode;
	private String statusMessage;
	private final Map<String, String> headers = new HashMap<>();
	private byte[] body;
	
	public HttpResponse(int statusCode, String statusMessage) {
		this.statusCode = statusCode;
		this.statusMessage = statusMessage;
	}
	
	public void send(OutputStream out) throws IOException {
		String formattedHeaders = "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
				"Content-Type: text/html; charset=UTF-8\r\n" +
				"Content-Length: " + body.length + "\r\n" +
				"Connection: close\r\n";
		
		for (Entry<String, String> header : headers.entrySet()) {
			formattedHeaders += header.getKey() + ": " + header.getValue() + "\r\n";
		}
		
		formattedHeaders += "\r\n";
		
		out.write(formattedHeaders.getBytes(StandardCharsets.UTF_8));
		out.write(body);
		out.flush();
	}
	
	public int getStatusCode() {
		return statusCode;
	}
	
	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}
	
	public String getStatusMessage() {
		return statusMessage;
	}
	
	public void setStatusMessage(String statusMessage) {
		this.statusMessage = statusMessage;
	}
	
	public Map<String, String> getHeaders() {
		return headers;
	}
	
	public void setHeader(String name, String value) {
		headers.put(name, value);
	}
	
	public byte[] getBody() {
		return body;
	}
	
	public void setBody(byte[] body) {
		this.body = body;
	}
	
}
