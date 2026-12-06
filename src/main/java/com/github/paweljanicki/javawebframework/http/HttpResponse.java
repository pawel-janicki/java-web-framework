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
		this.body = new byte[0];
	}
	
	public void send(OutputStream out, boolean sendBody) throws IOException {
		String formattedHeaders = "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
				"Content-Length: " + body.length + "\r\n" +
				"Connection: close\r\n";
		
		for (Entry<String, String> header : headers.entrySet()) {
			formattedHeaders += header.getKey() + ": " + header.getValue() + "\r\n";
		}
		
		formattedHeaders += "\r\n";
		
		out.write(formattedHeaders.getBytes(StandardCharsets.UTF_8));
		if (sendBody)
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
	
	public static HttpResponse text(String content) {
		HttpResponse response = new HttpResponse(200, "OK");
		response.setHeader("Content-Type", "text/plain; charset=UTF-8");
		response.setBody(content.getBytes(StandardCharsets.UTF_8));
		return response;
	}
	
	public static HttpResponse html(String content) {
		HttpResponse response = new HttpResponse(200, "OK");
		response.setHeader("Content-Type", "text/html; charset=UTF-8");
		response.setBody(content.getBytes(StandardCharsets.UTF_8));
		return response;
	}
	
	public static HttpResponse redirect(String location) {
		HttpResponse response = new HttpResponse(303, "See Other");
		response.setHeader("Location", location);
		return response;
	}
	
	public static HttpResponse notFound() {
		HttpResponse response = new HttpResponse(404, "Not Found");
		response.setHeader("Content-Type", "text/html; charset=UTF-8");
		response.setBody("<h1>404 Not Found</h1>".getBytes(StandardCharsets.UTF_8));
		return response;
	}
	
	public static HttpResponse badRequest() {
		HttpResponse response = new HttpResponse(400, "Bad Request");
		response.setHeader("Content-Type", "text/html; charset=UTF-8");
		response.setBody("<h1>400 Bad Request</h1>".getBytes(StandardCharsets.UTF_8));
		return response;
	}
	
}
