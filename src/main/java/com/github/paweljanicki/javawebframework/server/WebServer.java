package com.github.paweljanicki.javawebframework.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

import com.github.paweljanicki.javawebframework.http.HttpRequest;
import com.github.paweljanicki.javawebframework.http.HttpResponse;
import com.github.paweljanicki.javawebframework.routing.Router;

public class WebServer {
	
	private final Router router;
	
	private final HttpResponse badRequest;
	private final HttpResponse methodNotAllowed;
	private final HttpResponse notFound;
	
	public WebServer() {
		router = new Router();
		
		badRequest = new HttpResponse(400, "Bad Request");
		badRequest.setBody("<h1>400 Bad Request</h1>".getBytes(StandardCharsets.UTF_8));
		
		methodNotAllowed = new HttpResponse(405, "Method Not Allowed");
		methodNotAllowed.setBody("<h1>405 Method Not Allowed</h1>".getBytes(StandardCharsets.UTF_8));
		methodNotAllowed.setHeader("Allow", "GET");
		
		notFound = new HttpResponse(404, "Not Found");
		notFound.setBody("<h1>404 Not Found</h1>".getBytes(StandardCharsets.UTF_8));
	}
	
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
		if (requestLine == null)
			return;
		
		System.out.println("[INFO] >> Incoming request: " + requestLine);
		
		String[] tokens = requestLine.split(" ");
		
		if (tokens.length != 3) {
			badRequest.send(out);
			return;
		}
		
		String method = tokens[0];
		
		if (!tokens[0].equals("GET")) {
			methodNotAllowed.send(out);
			return;
		}
		
		String path = tokens[1];
		String version = tokens[2];
		
		Function<HttpRequest, String> handler = router.getRoute(path);
		
		if (handler == null) {
			notFound.send(out);
			return;
		}
		
		HttpRequest request = new HttpRequest(method, path, version);
		String body = handler.apply(request);
		
		HttpResponse response = new HttpResponse(200, "OK");
		response.setBody(body.getBytes(StandardCharsets.UTF_8));
		response.send(out);
	}
	
	public Router getRouter() {
		return router;
	}
	
}
