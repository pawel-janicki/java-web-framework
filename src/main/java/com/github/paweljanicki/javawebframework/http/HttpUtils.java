package com.github.paweljanicki.javawebframework.http;

public class HttpUtils {
	
	public static boolean isHeaderValid(String name, String value) {
		if (name == null || name.isBlank() || value == null)
			return false;
		
		for (int i = 0; i < name.length(); i++) {
			if (!isCharValid(name.charAt(i))) {
				return false;
			}
		}
		
		for (int i = 0; i < value.length(); i++) {
			char character = value.charAt(i);
			if (character != '\t' && (character < 0x20 || character > 0x7E)) {
				return false;
			}
		}
		
		return true;
	}
	
	public static boolean isCookieValid(String name, String value) {
		if (name == null || name.isBlank() || value == null)
			return false;
		
		for (int i = 0; i < name.length(); i++) {
			if (!isCharValid(name.charAt(i))) {
				return false;
			}
		}
		
		if (value.startsWith("\"") || value.endsWith("\"")) {
			if (value.length() < 2 || !value.startsWith("\"") || !value.endsWith("\"")) {
				return false;
			}
		}
		
		for (int i = 0; i < value.length(); i++) {
			char character = value.charAt(i);
			
			if (character == ' ' || character == ';' || character == ',' || character == '\\')
				return false;
			
			if (character == '"' && (i != 0 && i != value.length() - 1))
				return false;
			
			if (character < 0x20 || character > 0x7E) {
				return false;
			}
		}
		
		return true;
	}
	
	private static boolean isCharValid(char character) {
		if ((character >= 'a' && character <= 'z') || (character >= 'A' && character <= 'Z') || (character >= '0' && character <= '9'))
            return true;
		
		switch (character) {
		case '!', '#', '$', '%', '&', '\'', '*', '+', '-', '.', '^', '_', '`', '|', '~': return true;
		default: return false;
		}
	}
	
}
