package com.github.paweljanicki.javawebframework.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestParser {
	
	public static HttpRequest parse(InputStream in, int maxBodySize) throws IOException {
		String requestLine = readLine(in);
		if (requestLine == null)
			return null;
		
		String[] tokens = requestLine.split(" ");
		if (tokens.length != 3)
			throw new BadRequestException();
		
		String method = tokens[0];
		String path = URLDecoder.decode(tokens[1], StandardCharsets.UTF_8);
		String version = tokens[2];
		
		Map<String, String> headers = new HashMap<>();
		Map<String, String> cookies = new HashMap<>();
		
		String line;
		while (true) {
			line = readLine(in);
			
			if (line == null)
				throw new BadRequestException();
			
			if (line.isEmpty())
				break;
			
			tokens = line.split(":", 2);
			if (tokens.length != 2)
				throw new BadRequestException();
			
			if (tokens[0].trim().toLowerCase().equals("cookie")) {
				String[] requsetCookies = tokens[1].trim().split(";");
				
				for (String cookie : requsetCookies) {
					String[] cookieTokens = cookie.trim().split("=", 2);
					
					if (cookieTokens.length != 2)
						throw new BadRequestException();
					
					String name = cookieTokens[0].trim();
					
					if (!HttpUtils.isCookieValid(name, cookieTokens[1].trim()))
						throw new BadRequestException();
					
					String value = URLDecoder.decode(cookieTokens[1].trim(), StandardCharsets.UTF_8);
					
					cookies.put(name, value);
				}
			} else {
				String name = tokens[0].trim().toLowerCase();
				String value = tokens[1].trim();
				
				if (!HttpUtils.isHeaderValid(name, value))
					throw new BadRequestException();
				
				if (name.equals("content-length") && headers.containsKey("content-length"))
					throw new BadRequestException();
				
				headers.put(name, value);
			}
		}
		
		String transferEncoding = headers.get("transfer-encoding");
		if (transferEncoding != null)
			throw new UnsupportedTransferEncodingException();
		
		Map<String, String> queryParameters = new HashMap<>();
		if (path.contains("?")) {
			String[] parameters = path.split("\\?")[1].split("&");
			path = path.split("\\?")[0];
			
			for (String parameter : parameters) {
				tokens = parameter.split("=", 2);
				
				String parameterName = URLDecoder.decode(tokens[0], StandardCharsets.UTF_8);
				String parameterValue = null;
				if (tokens.length == 2)
					parameterValue = URLDecoder.decode(tokens[1], StandardCharsets.UTF_8);
				
				queryParameters.put(parameterName, parameterValue);
			}
		}
		
		Map<String, String> postParameters = new HashMap<>();
		
		byte[] body = new byte[0];
		
		String contentLength = headers.get("content-length");
		if (contentLength != null) {
			int length;
			try {
				length = Integer.parseInt(contentLength);
			} catch (NumberFormatException e) {
				throw new BadRequestException();
			}
			
			if (length < 0)
				throw new BadRequestException();
			
			if (length > maxBodySize)
				throw new ContentTooLargeException();
			
			body = in.readNBytes(length);
			if (body.length != length)
				throw new BadRequestException();
			
			String contentType = headers.get("content-type");
			
			if (method.equals("POST") && contentType != null && contentType.startsWith("application/x-www-form-urlencoded")) {
				String content = new String(body, StandardCharsets.UTF_8);
				
				if (!content.isEmpty()) {
					String[] parameters = content.split("&");
					
					for (String parameter : parameters) {
						tokens = parameter.split("=", 2);
						
						String parameterName = URLDecoder.decode(tokens[0], StandardCharsets.UTF_8);
						String parameterValue = null;
						if (tokens.length == 2)
							parameterValue = URLDecoder.decode(tokens[1], StandardCharsets.UTF_8);
						
						postParameters.put(parameterName, parameterValue);
					}
				}
			}
		}
		
		return new HttpRequest(method, path, version, headers, queryParameters, postParameters, cookies, body);
	}
	
	private static String readLine(InputStream in) throws IOException {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		
		int inputByte;
		while ((inputByte = in.read()) != -1) {
			if ((char) inputByte == '\n')
				return buffer.toString(StandardCharsets.UTF_8);
			
			if ((char) inputByte != '\r')
				buffer.write(inputByte);
		}
		
		if (buffer.size() == 0)
			return null;
		
		throw new BadRequestException();
	}
	
}
