package com.github.paweljanicki.javawebframework;

import java.io.IOException;
import java.util.Map.Entry;

import com.github.paweljanicki.javawebframework.html.HtmlUtils;
import com.github.paweljanicki.javawebframework.http.HttpResponse;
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
			
			String name = request.getPostParameter("name");
			String age = request.getPostParameter("age");
			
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
			
			return HttpResponse.html("""
					<!DOCTYPE html>
					<html>
					<head>
						<link rel="stylesheet" href="style.css">
						<title>Website</title>
					</head>
					<body>
						<h1>Hello World!</h1>
						<a href="test.html">Click me!</a>
						<form method="POST">
							<input type="text" name="name"><br>
							<input type="number" name="age"><br>
							<input type="submit">
						</form><br>
						""" + HtmlUtils.escape(message) + """
					</body>
					</html>
					""");
		});
		
		server.getRouter().addRoute("/test.html", (request) -> {
			System.out.println(request.getMethod() + " " + request.getPath() + " " + request.getVersion());
			
			if (request.getMethod().equals("POST"))
				return HttpResponse.redirect("/");
			
			return HttpResponse.html("""
					<!DOCTYPE html>
					<html>
					<head>
						<link rel="stylesheet" href="style.css">
						<title>Website</title>
					</head>
					<body>
						<h1>Test</h1>
						<form method="POST">
							<input type="submit" value="Go back">
						</form>
					</body>
					</html>
					""");
		});
		
		server.start(8080);
	}
	
}
