package com.github.paweljanicki.javawebframework.http;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Cookie {
	
	private String name;
	private String value;
	
	private Integer maxAge;
	
	private String domain;
	private String path = "/";
	
	private boolean httpOnly;
	private boolean secure;
	private boolean partitioned;
	private SameSite sameSite;
	
	public Cookie(String name, String value) {
		this.name = name;
		this.value = value;
	}
	
	public String toHeader() {
		String header = name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
		
		if (maxAge != null) header += "; Max-Age=" + maxAge;
		if (domain != null) header += "; Domain=" + domain;
		if (path != null) header += "; Path=" + path;
		if (httpOnly) header += "; HttpOnly";
		if (secure) header += "; Secure";
		if (partitioned) header += "; Partitioned";
		if (sameSite != null) header += "; SameSite=" + sameSite.getValue();
		
		return header;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		if (!HttpUtils.isCookieValid(name, value))
			return;
		
		this.name = name;
	}
	
	public String getValue() {
		return value;
	}
	
	public void setValue(String value) {
		if (value == null || !HttpUtils.isCookieValid(name, URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20")))
			return;
		
		this.value = value;
	}
	
	public Integer getMaxAge() {
		return maxAge;
	}
	
	public void setMaxAge(Integer maxAge) {
		this.maxAge = maxAge;
	}
	
	public String getDomain() {
		return domain;
	}
	
	public void setDomain(String domain) {
		this.domain = domain;
	}
	
	public String getPath() {
		return path;
	}
	
	public void setPath(String path) {
		this.path = path;
	}
	
	public boolean isHttpOnly() {
		return httpOnly;
	}
	
	public void setHttpOnly(boolean httpOnly) {
		this.httpOnly = httpOnly;
	}
	
	public boolean isSecure() {
		return secure;
	}
	
	public void setSecure(boolean secure) {
		this.secure = secure;
	}
	
	public boolean isPartitioned() {
		return partitioned;
	}
	
	public void setPartitioned(boolean partitioned) {
		this.partitioned = partitioned;
	}
	
	public SameSite getSameSite() {
		return sameSite;
	}
	
	public void setSameSite(SameSite sameSite) {
		this.sameSite = sameSite;
	}
	
	public enum SameSite {
		
		STRICT("Strict"),
		LAX("Lax"),
		NONE("None");
		
		private final String value;
		
		private SameSite(String value) {
			this.value = value;
		}
		
		public String getValue() {
			return value;
		}
		
	}
	
}
