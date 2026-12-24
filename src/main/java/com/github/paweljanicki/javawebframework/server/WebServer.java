package com.github.paweljanicki.javawebframework.server;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

import com.github.paweljanicki.javawebframework.http.HttpRequest;
import com.github.paweljanicki.javawebframework.http.HttpRequestParser;
import com.github.paweljanicki.javawebframework.http.HttpResponse;
import com.github.paweljanicki.javawebframework.http.UnsupportedTransferEncodingException;
import com.github.paweljanicki.javawebframework.http.BadRequestException;
import com.github.paweljanicki.javawebframework.http.CompressionUtils;
import com.github.paweljanicki.javawebframework.http.ContentTooLargeException;
import com.github.paweljanicki.javawebframework.routing.Router;

public class WebServer {
	
	private static final Map<String, String> MIME_TYPES = Map.ofEntries(
			Map.entry("txt", "text/plain; charset=UTF-8"),
			Map.entry("html", "text/html; charset=UTF-8"),
			Map.entry("css", "text/css; charset=UTF-8"),
			Map.entry("js", "text/javascript; charset=UTF-8"),
			Map.entry("png", "image/png"),
			Map.entry("jpg", "image/jpeg"),
			Map.entry("jpeg", "image/jpeg"),
			Map.entry("webp", "image/webp"),
			Map.entry("svg", "image/svg+xml")
	);
	
	private static final List<String> ALLOWED_METHODS = List.of(
			"GET",
			"POST",
			"HEAD"
	);
	
	private static final String STATIC_FILES_DIRECTORY_NAME = "public";
	
	private final Router router;
	private final Map<Integer, Function<HttpRequest, HttpResponse>> errorHandlers = new HashMap<>();
	
	private int timeout = 5000;
	private int maxRequestBodySize = 1024 * 1024;
	
	public WebServer() {
		router = new Router();
		
		setErrorHandler(400, (request) -> {
			return HttpResponse.html(400, "Bad Request", "<h1>400 Bad Request</h1>");
		});
		
		setErrorHandler(404, (request) -> {
			return HttpResponse.html(404, "Not Found", "<h1>404 Not Found</h1>");
		});
		
		setErrorHandler(405, (request) -> {
			String allow = "";
			for (int i = 0; i < ALLOWED_METHODS.size(); i++) {
				allow += ALLOWED_METHODS.get(i);
				if (i < ALLOWED_METHODS.size() - 1)
					allow += ", ";
			}
			
			HttpResponse response = HttpResponse.html(405, "Method Not Allowed", "<h1>405 Method Not Allowed</h1>");
			response.setHeader("Allow", allow);
			return response;
		});
		
		setErrorHandler(413, (request) -> {
			return HttpResponse.html(413, "Content Too Large", "<h1>413 Content Too Large</h1>");
		});
		
		setErrorHandler(500, (request) -> {
			return HttpResponse.html(500, "Internal Server Error", "<h1>500 Internal Server Error</h1>");
		});
	}
	
	public void start(int port) throws IOException {
		try (ServerSocket serverSocket = new ServerSocket(port);
			ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			System.out.println("[INFO] >> Server started on port '" + port + "'");
			
			while (true) {
				Socket clientSocket = serverSocket.accept();
				
				executor.submit(() -> {
					try (clientSocket) {
						clientSocket.setSoTimeout(timeout);
						
						BufferedInputStream in = new BufferedInputStream(clientSocket.getInputStream());
						
						boolean close = false;
						while (!close) {
							close = handleClient(clientSocket, in);
						}
					} catch (SocketTimeoutException | SocketException e) {
					
					} catch (Exception e) {
						System.err.println("[ERROR] >> Failed to handle client: " + e.getMessage());
					}
				});
			}
		}
	}
	
	private boolean handleClient(Socket client, InputStream in) throws IOException {
		OutputStream out = client.getOutputStream();
		HttpRequest request = null;
		HttpResponse response;
		
		boolean close = true;
		
		try {
			request = HttpRequestParser.parse(in, maxRequestBodySize);
			
			if (request == null)
				return true;
			
			close = shouldClose(request);
			
			Function<HttpRequest, HttpResponse> handler = router.getRoute(request.getPath());
			
			if (!ALLOWED_METHODS.contains(request.getMethod())) {
				response = getErrorResponse(405, request);
			} else {
				if (handler != null) {
					response = handler.apply(request);
				} else {
					String filePath = STATIC_FILES_DIRECTORY_NAME + request.getPath().replace('\\', '/');
					if (request.getPath().equals("/"))
						filePath = STATIC_FILES_DIRECTORY_NAME + "/index.html";
					
					Path normalizedPath = Path.of(filePath).normalize();
					
					if (!normalizedPath.startsWith(STATIC_FILES_DIRECTORY_NAME) || filePath.endsWith("/")) {
						response = getErrorResponse(404, request);
					} else {
						try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(normalizedPath.toString().replace('\\', '/'))) {
							if (inputStream == null) {
								response = getErrorResponse(404, request);
							} else {
								String extension = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();
								String contentType = MIME_TYPES.get(extension);
								if (contentType == null)
									contentType = "application/octet-stream";
								
								byte[] body = inputStream.readAllBytes();
								
								response = new HttpResponse(200, "OK");
								response.setHeader("Content-Type", contentType);
								response.setBody(body);
							}
						}
					}
				}
			}
		} catch (SocketTimeoutException | SocketException e) {
			throw e;
		} catch (ContentTooLargeException e) {
			response = getErrorResponse(413, null);
		} catch (UnsupportedTransferEncodingException e) {
			response = getErrorResponse(501, null);
		} catch (BadRequestException e) {
			response = getErrorResponse(400, null);
		} catch (Exception e) {
			System.err.println("[ERROR] >> Failed to handle client: " + e.getMessage());
			e.printStackTrace();
			
			response = getErrorResponse(500, request);
			close = true;
		}
		
		if (close) {
			response.setHeader("Connection", "close");
		} else if (request != null && request.getVersion().equals("HTTP/1.0")) {
			response.setHeader("Connection", "keep-alive");
		}
		
		CompressionUtils.compressResponse(request, response);
		
		boolean sendBody = request == null || !"HEAD".equals(request.getMethod());
		response.send(out, sendBody);
		
		return close;
	}
	
	private boolean shouldClose(HttpRequest request) {
		String connection = request.getHeaders().get("connection");
		
		if (connection == null)
			return !request.getVersion().equals("HTTP/1.1");
		
		boolean keepAlive = false;
		
		for (String token : connection.split(",")) {
			if (token.trim().equalsIgnoreCase("close")) {
				return true;
			} else if (token.trim().equalsIgnoreCase("keep-alive")) {
				keepAlive = true;
			}
		}
		
		if (keepAlive)
			return false;
		
		return !request.getVersion().equals("HTTP/1.1");
	}
	
	private HttpResponse getErrorResponse(int statusCode, HttpRequest request) {
		Function<HttpRequest, HttpResponse> handler = errorHandlers.get(statusCode);
		
		if (handler == null)
			return HttpResponse.html(statusCode, "", "<h1>" + statusCode + " Error</h1>");
		
		return handler.apply(request);
	}
	
	public Router getRouter() {
		return router;
	}
	
	public void setErrorHandler(int statusCode, Function<HttpRequest, HttpResponse> handler) {
		errorHandlers.put(statusCode, handler);
	}
	
	public int getTimeout() {
		return timeout;
	}
	
	public void setTimeout(int timeout) {
		if (timeout < 0)
			throw new IllegalArgumentException("Timeout can't be negative");
		
		this.timeout = timeout;
	}
	
	public int getMaxRequestBodySize() {
		return maxRequestBodySize;
	}
	
	public void setMaxRequestBodySize(int maxRequestBodySize) {
		if (maxRequestBodySize < 0)
			throw new IllegalArgumentException("Maximum request body size can't be negative");
		
		this.maxRequestBodySize = maxRequestBodySize;
	}
	
}
