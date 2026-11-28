package com.github.paweljanicki.javawebframework.routing;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import com.github.paweljanicki.javawebframework.http.HttpRequest;

public class Router {
	
	private final Map<String, Function<HttpRequest, String>> routes = new HashMap<>();
	
	public Function<HttpRequest, String> getRoute(String path) {
		return routes.get(path);
	}
	
	public void addRoute(String path, Function<HttpRequest, String> handler) {
		routes.put(path, handler);
	}
	
}
