package com.github.paweljanicki.javawebframework;

import java.io.IOException;
import java.util.Map.Entry;

import com.github.paweljanicki.javawebframework.server.WebServer;

public class Main {
	
	public static void main(String[] args) throws IOException {
		WebServer server = new WebServer();
		
		server.getRouter().addRoute("/", (request) -> {
			System.out.println(request.getMethod() + " " + request.getPath() + " " + request.getVersion());
			
			for (Entry<String, String> header : request.getHeaders().entrySet()) {
				System.out.println(header.getKey() + ": " + header.getValue());
			}
			
			for (Entry<String, String> parameter : request.getQueryParameters().entrySet()) {
				System.out.println(parameter.getKey() + " = " + parameter.getValue());
			}
			
			String name = request.getQueryParameter("name");
			String age = request.getQueryParameter("age");
			
			String message = "";
			
			if (name != null && age != null) {
				message = "Fill in all the data";
				
				try {
					if (!name.isBlank()) {
						message = "Welcome " + name + ", " + Integer.parseInt(age) + "!";
					}
				} catch (NumberFormatException e) {
					
				}
			}
			
			return """
					<!DOCTYPE html>
					<html>
					<head>
						<link rel="stylesheet" href="style.css">
						<title>Website</title>
					</head>
					<body>
						<h1>Hello World!</h1>
						<a href="test.html">Click me!</a>
						<form method="GET">
							<input type="text" name="name"><br>
							<input type="number" name="age"><br>
							<input type="submit">
						</form><br>
						""" + message + """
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
						<link rel="stylesheet" href="style.css">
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
