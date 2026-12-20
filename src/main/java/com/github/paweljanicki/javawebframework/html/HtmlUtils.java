package com.github.paweljanicki.javawebframework.html;

public class HtmlUtils {
	
	public static String escape(String input) {
		if (input == null)
			return "";
		return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
	}
	
}
