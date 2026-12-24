package com.github.paweljanicki.javawebframework.http;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class HttpResponse {
	
	private int statusCode;
	private String statusMessage;
	private final Map<String, String> headers = new HashMap<>();
	private final List<Cookie> cookies = new ArrayList<>();
	private byte[] body;
	
	public HttpResponse(int statusCode, String statusMessage) {
		this.statusCode = statusCode;
		this.statusMessage = statusMessage;
		this.body = new byte[0];
	}
	
	public void send(OutputStream out, boolean sendBody) throws IOException {
		String formattedHeaders = "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
				"Content-Length: " + body.length + "\r\n";
		
		for (Entry<String, String> header : headers.entrySet()) {
			formattedHeaders += header.getKey() + ": " + header.getValue() + "\r\n";
		}
		
		for (Cookie cookie : cookies) {
			formattedHeaders += "Set-Cookie: " + cookie.toHeader() + "\r\n";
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
	
	public String getHeader(String name) {
		return headers.get(name.toLowerCase());
	}
	
	public void setHeader(String name, String value) {
		if (!HttpUtils.isHeaderValid(name, value))
			return;
		
		headers.put(name.toLowerCase(), value);
	}
	
	public List<Cookie> getCookies() {
		return cookies;
	}
	
	public void addCookie(Cookie cookie) {
		cookies.add(cookie);
	}
	
	public byte[] getBody() {
		return body;
	}
	
	public void setBody(byte[] body) {
		this.body = body;
	}
	
	public static HttpResponse text(String content) {
		return text(200, "OK", content);
	}
	
	public static HttpResponse text(int statusCode, String statusMessage, String content) {
		HttpResponse response = new HttpResponse(statusCode, statusMessage);
		response.setHeader("Content-Type", "text/plain; charset=UTF-8");
		response.setBody(content.getBytes(StandardCharsets.UTF_8));
		return response;
	}
	
	public static HttpResponse html(String content) {
		return html(200, "OK", content);
	}
	
	public static HttpResponse html(int statusCode, String statusMessage, String content) {
		HttpResponse response = new HttpResponse(statusCode, statusMessage);
		response.setHeader("Content-Type", "text/html; charset=UTF-8");
		response.setBody(content.getBytes(StandardCharsets.UTF_8));
		return response;
	}
	
	public static HttpResponse redirect(String location) {
		HttpResponse response = new HttpResponse(303, "See Other");
		response.setHeader("Location", location);
		return response;
	}
	
}
