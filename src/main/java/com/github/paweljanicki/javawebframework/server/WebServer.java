package com.github.paweljanicki.javawebframework.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.function.Function;

import com.github.paweljanicki.javawebframework.http.HttpRequest;
import com.github.paweljanicki.javawebframework.http.HttpRequestParser;
import com.github.paweljanicki.javawebframework.http.HttpResponse;
import com.github.paweljanicki.javawebframework.routing.Router;

public class WebServer {
	
	private static final Map<String, String> MIME_TYPES = Map.ofEntries(
			Map.entry("html", "text/html; charset=UTF-8"),
			Map.entry("css", "text/css; charset=UTF-8"),
			Map.entry("js", "text/javascript; charset=UTF-8"),
			Map.entry("png", "image/png"),
			Map.entry("jpg", "image/jpeg"),
			Map.entry("jpeg", "image/jpeg"),
			Map.entry("webp", "image/webp"),
			Map.entry("svg",  "image/svg+xml")
	);
	
	private final Router router;
	
	public WebServer() {
		router = new Router();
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
		OutputStream out = client.getOutputStream();
		HttpRequest request = HttpRequestParser.parse(client.getInputStream());
		
		if (request == null) {
			HttpResponse.badRequest().send(out, true);
			return;
		}
		
		Function<HttpRequest, HttpResponse> handler = router.getRoute(request.getPath());
		
		if (handler != null) {
			HttpResponse response = handler.apply(request);
			response.send(out, !request.getMethod().equals("HEAD"));
		} else {
			try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(request.getPath().substring(1))) {
				if (inputStream == null) {
					HttpResponse.notFound().send(out, !request.getMethod().equals("HEAD"));
					return;
				}
				
				byte[] body = inputStream.readAllBytes();
				
				String extension = request.getPath().substring(request.getPath().lastIndexOf('.') + 1).toLowerCase();
				if (request.getPath().equals("/"))
					extension = "html";
				
				String contentType = MIME_TYPES.get(extension);
				if (contentType == null)
					contentType = "application/octet-stream";
				
				HttpResponse response = new HttpResponse(200, "OK");
				response.setHeader("Content-Type", contentType);
				response.setBody(body);
				response.send(out, !request.getMethod().equals("HEAD"));
			}
		}
	}
	
	public Router getRouter() {
		return router;
	}
	
}
