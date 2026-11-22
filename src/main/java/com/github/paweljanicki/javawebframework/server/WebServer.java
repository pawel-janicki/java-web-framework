package com.github.paweljanicki.javawebframework.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class WebServer {
	
	public void start(int port) throws IOException {
		try (ServerSocket serverSocket = new ServerSocket(port)) {
			System.out.println("[INFO] >> Server started on port '" + port + "'");
			
			while (true) {
				Socket clientSocket = serverSocket.accept();
				
				try (clientSocket) {
					handleClient(clientSocket);
				} catch (IOException e) {
					System.err.println("[ERROR] >> Failed to handle client: " + e.getMessage());
				}
			}
		}
	}
	
	private void handleClient(Socket client) throws IOException {
		BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
		OutputStream out = client.getOutputStream();
		
		String requestLine = in.readLine();
		System.out.println("[INFO] >> Incoming request: " + requestLine);
		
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
		
		byte[] bodyInBytes = body.getBytes(StandardCharsets.UTF_8);
		
		String headers = "HTTP/1.1 200 OK\r\n" +
				"Content-Type: text/html; charset=UTF-8\r\n" +
				"Content-Length: " + bodyInBytes.length + "\r\n" +
				"Connection: close\r\n\r\n";
		
		out.write(headers.getBytes(StandardCharsets.UTF_8));
		out.write(bodyInBytes);
		out.flush();
	}
	
}
