package com.github.paweljanicki.javawebframework.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

public class CompressionUtils {
	
	private static final Map<String, Integer> SUPPORTED_ENCODINGS = Map.ofEntries(
			Map.entry("gzip", 1024)
	);
	
	private static final List<String> COMPRESSED_CONTENT = List.of(
			"text/plain",
			"text/html",
			"text/css",
			"text/javascript",
			"image/svg+xml"
	);
	
	public static void compressResponse(HttpRequest request, HttpResponse response) throws IOException {
		if (request == null || response == null)
			return;
		
		if (response.getHeader("content-encoding") != null)
			return;
		
		String contentType = response.getHeader("content-type");
		if (contentType == null)
			return;
		
		contentType = contentType.toLowerCase().strip();
		if (contentType.contains(";"))
			contentType = contentType.substring(0, contentType.indexOf(';'));
		
		if (!COMPRESSED_CONTENT.contains(contentType))
			return;
		
		addVaryHeader(response);
		
		String encoding = getEncoding(request, response);
		if (encoding == null)
			return;
		
		if (encoding.equals("gzip"))
			gzip(response);
		
		response.setHeader("Content-Encoding", encoding);
	}
	
	private static void addVaryHeader(HttpResponse response) {
		String vary = response.getHeader("vary");
		if (vary == null) {
			response.setHeader("Vary", "Accept-Encoding");
			return;
		}
		
		if (vary.equals("*"))
			return;
		
		for (String token : vary.split(",")) {
			if (token.trim().equalsIgnoreCase("Accept-Encoding")) {
				return;
			}
		}
		
		response.setHeader("Vary", vary + ", Accept-Encoding");
	}
	
	private static String getEncoding(HttpRequest request, HttpResponse response) {
		if (request == null)
			return null;
		
		String acceptEncoding = request.getHeader("accept-encoding");
		if (acceptEncoding == null)
			return null;
		
		acceptEncoding = acceptEncoding.toLowerCase();
		
		Map<String, Float> encodings = new HashMap<>();
		
		for (String token : acceptEncoding.split(",")) {
			String[] parts = token.split(";", 2);
			
			String encodingName = parts[0].trim();
			float priority = 1;
			
			if (parts.length == 2) {
				String[] priorityParameter = parts[1].split("=", 2);
				
				if (priorityParameter.length != 2 || !priorityParameter[0].trim().equals("q"))
					continue;
				
				try {
					priority = Float.parseFloat(priorityParameter[1]);
				} catch (NumberFormatException e) {
					continue;
				}
				
				if (!Float.isFinite(priority) || priority < 0 || priority > 1)
					continue;
			}
			
			encodings.put(encodingName, priority);
		}
		
		String encoding = null;
		float priority = 0;
		
		Float wildcardPriority = encodings.get("*");
		
		for (String supportedEncoding : SUPPORTED_ENCODINGS.keySet()) {
			Float encodingPriority = encodings.get(supportedEncoding);
			
			if (encodingPriority == null)
				encodingPriority = wildcardPriority;
			
			if (encodingPriority != null && encodingPriority > priority && response.getBody().length >= SUPPORTED_ENCODINGS.get(supportedEncoding)) {
				encoding = supportedEncoding;
				priority = encodingPriority;
			}
		}
		
		return encoding;
	}
	
	private static void gzip(HttpResponse response) throws IOException {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		try (GZIPOutputStream gzip = new GZIPOutputStream(output)) {
			gzip.write(response.getBody());
		}
		
		response.setBody(output.toByteArray());
	}
	
}
