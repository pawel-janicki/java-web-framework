package com.github.paweljanicki.javawebframework.http;

import java.util.Map;

public class HttpRequest {
	
	private final String method;
	private final String path;
	private final String version;
	
	private final Map<String, String> headers;
	private final Map<String, String> queryParameters;
	
	public HttpRequest(String method, String path, String version, Map<String, String> headers, Map<String, String> queryParameters) {
		this.method = method;
		this.path = path;
		this.version = version;
		this.headers = headers;
		this.queryParameters = queryParameters;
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
	
}
