package com.github.paweljanicki.javawebframework;

import java.io.IOException;

import com.github.paweljanicki.javawebframework.server.WebServer;

public class Main {
	
	public static void main(String[] args) throws IOException {
		WebServer server = new WebServer();
		server.start(8080);
	}
	
}
