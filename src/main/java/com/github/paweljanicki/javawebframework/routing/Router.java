package com.github.paweljanicki.javawebframework.routing;

import java.util.HashMap;
import java.util.Map;

public class Router {
	
	private final Map<String, String> routes = new HashMap<>();
	
	public String getRoute(String path) {
		return routes.get(path);
	}
	
	public void addRoute(String path, String content) {
		routes.put(path, content);
	}
	
}
