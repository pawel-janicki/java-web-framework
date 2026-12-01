package com.github.paweljanicki.javawebframework.server;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

import com.github.paweljanicki.javawebframework.http.HttpRequest;
import com.github.paweljanicki.javawebframework.http.HttpRequestParser;
import com.github.paweljanicki.javawebframework.http.HttpResponse;
import com.github.paweljanicki.javawebframework.routing.Router;

public class WebServer {
	
	private final Router router;
	
	private final HttpResponse badRequest;
	private final HttpResponse notFound;
	
	public WebServer() {
		router = new Router();
		
		badRequest = new HttpResponse(400, "Bad Request");
		badRequest.setBody("<h1>400 Bad Request</h1>".getBytes(StandardCharsets.UTF_8));
		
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
		OutputStream out = client.getOutputStream();
		HttpRequest request = HttpRequestParser.parse(client.getInputStream());
		
		if (request == null) {
			badRequest.send(out);
			return;
		}
		
		Function<HttpRequest, String> handler = router.getRoute(request.getPath());
		
		if (handler == null) {
			notFound.send(out);
			return;
		}
		
		String body = handler.apply(request);
		
		HttpResponse response = new HttpResponse(200, "OK");
		response.setBody(body.getBytes(StandardCharsets.UTF_8));
		response.send(out);
	}
	
	public Router getRouter() {
		return router;
	}
	
}
