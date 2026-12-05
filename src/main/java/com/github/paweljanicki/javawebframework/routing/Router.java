package com.github.paweljanicki.javawebframework.routing;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import com.github.paweljanicki.javawebframework.http.HttpRequest;
import com.github.paweljanicki.javawebframework.http.HttpResponse;

public class Router {
	
	private final Map<String, Function<HttpRequest, HttpResponse>> routes = new HashMap<>();
	
	public Function<HttpRequest, HttpResponse> getRoute(String path) {
		return routes.get(path);
	}
	
	public void addRoute(String path, Function<HttpRequest, HttpResponse> handler) {
		routes.put(path, handler);
	}
	
}
