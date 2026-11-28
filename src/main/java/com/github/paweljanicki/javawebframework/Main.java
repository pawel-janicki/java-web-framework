package com.github.paweljanicki.javawebframework;

import java.io.IOException;

import com.github.paweljanicki.javawebframework.server.WebServer;

public class Main {
	
	public static void main(String[] args) throws IOException {
		WebServer server = new WebServer();
		
		server.getRouter().addRoute("/", (request) -> {
			System.out.println(request.getMethod() + " " + request.getPath() + " " + request.getVersion());
			
			return """
					<!DOCTYPE html>
					<html>
					<head>
						<title>Website</title>
					</head>
					<body>
						<h1>Hello World!</h1>
						<a href="test.html">Click me!</a>
					</body>
					</html>
					""";
		});
		
		server.getRouter().addRoute("/test.html", (request) -> {
			System.out.println(request.getMethod() + " " + request.getPath() + " " + request.getVersion());
			
			return """
					<!DOCTYPE html>
					<html>
					<head>
						<title>Website</title>
					</head>
					<body>
						<h1>Test</h1>
						<a href="/">Go back</a>
					</body>
					</html>
					""";
		});
		
		server.start(8080);
	}
	
}
