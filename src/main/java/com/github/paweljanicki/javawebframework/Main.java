package com.github.paweljanicki.javawebframework;

import java.io.IOException;

import com.github.paweljanicki.javawebframework.html.HtmlUtils;
import com.github.paweljanicki.javawebframework.http.Cookie;
import com.github.paweljanicki.javawebframework.http.HttpResponse;
import com.github.paweljanicki.javawebframework.server.WebServer;

public class Main {
	
	public static void main(String[] args) throws IOException {
		WebServer server = new WebServer();
		
		server.getRouter().addRoute("/", (request) -> {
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
			
			int website_visits = 1;
			try {
				website_visits = Integer.parseInt(request.getCookie("website_visits")) + 1;
			} catch (NumberFormatException e) {
				
			}
			
			HttpResponse response = HttpResponse.html("""
					<!DOCTYPE html>
					<html>
					<head>
						<link rel="stylesheet" href="style.css">
						<title>Website</title>
					</head>
					<body>
						<h1>Hello World!</h1>
						<a href="test">Click me!</a>
						<form method="POST">
							<input type="text" name="name"><br>
							<input type="number" name="age"><br>
							<input type="submit">
						</form><br>
						""" + HtmlUtils.escape(message) + """
						<br>
						""" + HtmlUtils.escape(String.valueOf(website_visits)) + """
						<br>
						""" + HtmlUtils.escape(request.getCookie("test_cookie")) + """
					</body>
					</html>
					""");
			
			Cookie visitsCookie = new Cookie("website_visits", String.valueOf(website_visits));
			visitsCookie.setMaxAge(3600);
			response.addCookie(visitsCookie);
			
			response.addCookie(new Cookie("test_cookie", "Hello World"));
			
			return response;
		});
		
		server.getRouter().addRoute("/test", (request) -> {
			if (request.getMethod().equals("POST"))
				return HttpResponse.redirect("/");
			
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			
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
