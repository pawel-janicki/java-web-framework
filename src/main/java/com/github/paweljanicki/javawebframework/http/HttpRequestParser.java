package com.github.paweljanicki.javawebframework.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestParser {
	
	public static HttpRequest parse(InputStream inputStream) throws IOException {
		BufferedReader in = new BufferedReader(new InputStreamReader(inputStream));
		
		String requestLine = in.readLine();
		if (requestLine == null)
			return null;
		
		String[] tokens = requestLine.split(" ");
		if (tokens.length != 3)
			return null;
		
		String method = tokens[0];
		String path = tokens[1];
		String version = tokens[2];
		
		Map<String, String> headers = new HashMap<>();
		
		String line;
		while ((line = in.readLine()) != null && !line.isEmpty()) {
			tokens = line.split(":", 2);
			if (tokens.length != 2)
				return null;
			
			headers.put(tokens[0].trim().toLowerCase(), tokens[1].trim());
		}
		
		Map<String, String> queryParameters = new HashMap<>();
		if (path.contains("?")) {
			String[] parameters = path.split("\\?")[1].split("&");
			path = path.split("\\?")[0];
			
			for (String queryParameter : parameters) {
				tokens = queryParameter.split("=", 2);
				
				String parameterName = URLDecoder.decode(tokens[0], StandardCharsets.UTF_8);
				String parameterValue = null;
				if (tokens.length == 2)
					parameterValue = URLDecoder.decode(tokens[1], StandardCharsets.UTF_8);
				
				queryParameters.put(parameterName, parameterValue);
			}
		}
		
		return new HttpRequest(method, path, version, headers, queryParameters);
	}
	
}
