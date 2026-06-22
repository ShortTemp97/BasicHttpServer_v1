package com.ot.testing.Testing.basicserver.pojo;

import java.util.HashMap;
import java.util.Map;

public enum HttpMethod {
	GET, PUT, POST, HEAD, PATCH, DELETE, OPTIONS;
	
	public static final int MAX_LENGTH;
	static {
		int max=-1;
		for(HttpMethod method: values()) {
			max=Math.max(max, method.name().length());
		}
		MAX_LENGTH=max;
	}
	public static final Map<String, HttpMethod> LOOKUP;
	
	static {
		Map<String, HttpMethod> methods=new HashMap<>();
		for(HttpMethod method:values()) {
			methods.put(method.name(), method);
		}
		LOOKUP=Map.copyOf(methods);
	}

	public static HttpMethod fromToken(String token) {
		if (token == null || token.isBlank())
			return null;
		try {
			return valueOf(token.toUpperCase());
		} catch (IllegalArgumentException e) {
			// TODO: handle exception
			return null;
		}
	}
	
	public boolean hasBody() {
		return this==POST || this==PUT || this==PATCH;
	}
}
