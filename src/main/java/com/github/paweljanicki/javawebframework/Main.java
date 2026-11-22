package com.github.paweljanicki.javawebframework;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.github.paweljanicki.javawebframework.http.HttpResponse;
import com.github.paweljanicki.javawebframework.server.WebServer;

public class Main {
	
	public static void main(String[] args) throws IOException {
		WebServer server = new WebServer();
		
		String body = """
				<!DOCTYPE html>
				<html>
				<head>
					<title>Website</title>
				</head>
				<body>
					<h1>Hello World!</h1>
				</body>
				</html>
				""";
		
		HttpResponse response = new HttpResponse(200, "OK");
		response.setBody(body.getBytes(StandardCharsets.UTF_8));
		server.setResponse(response);
		
		server.start(8080);
	}
	
}
