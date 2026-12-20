package com.github.paweljanicki.javawebframework.http;

import java.util.Map;

public class HttpRequest {
	
	private final String method;
	private final String path;
	private final String version;
	
	private final Map<String, String> headers;
	private final Map<String, String> queryParameters;
	private final Map<String, String> postParameters;
	private final Map<String, String> cookies;
	
	private final byte[] body;
	
	public HttpRequest(String method, String path, String version, Map<String, String> headers, Map<String, String> queryParameters, Map<String, String> postParameters, Map<String, String> cookies, byte[] body) {
		this.method = method;
		this.path = path;
		this.version = version;
		this.headers = Map.copyOf(headers);
		this.queryParameters = Map.copyOf(queryParameters);
		this.postParameters = Map.copyOf(postParameters);
		this.cookies = Map.copyOf(cookies);
		this.body = body.clone();
	}
	
	public String getMethod() {
		return method;
	}
	
	public String getPath() {
		return path;
	}
	
	public String getVersion() {
		return version;
	}
	
	public Map<String, String> getHeaders() {
		return headers;
	}
	
	public String getHeader(String name) {
		return headers.get(name.toLowerCase());
	}
	
	public Map<String, String> getQueryParameters() {
		return queryParameters;
	}
	
	public String getQueryParameter(String name) {
		return queryParameters.get(name);
	}
	
	public Map<String, String> getPostParameters() {
		return postParameters;
	}
	
	public String getPostParameter(String name) {
		return postParameters.get(name);
	}
	
	public Map<String, String> getCookies() {
		return cookies;
	}
	
	public String getCookie(String name) {
		return cookies.get(name);
	}
	
	public byte[] getBody() {
		return body.clone();
	}
	
}
