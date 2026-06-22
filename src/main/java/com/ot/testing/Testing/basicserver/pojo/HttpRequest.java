package com.ot.testing.Testing.basicserver.pojo;

import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
	private HttpMethod method;
	private String path;
	private String version;
	private Map<String, String> headers=new HashMap<String, String>();
	private Map<String, String> queryParams=new HashMap<String, String>();
	private byte[] body;
	
	public HttpMethod getMethod() {
		return method;
	}
	public void setMethod(HttpMethod method) {
		this.method = method;
	}
	public String getPath() {
		return path;
	}
	public void setPath(String path) {
		this.path = path;
	}
	public String getVersion() {
		return version;
	}
	public void setVersion(String version) {
		this.version = version;
	}
	public Map<String, String> getHeaders() {
		return headers;
	}
	public void setHeaders(String name, String value) {
		this.headers.put(name, value);
	}
	public Map<String, String> getQueryParams() {
		return queryParams;
	}
	public void setQueryParams(String key, String value) {
		queryParams.put(key, value);
	}
	public byte[] getBody() {
		return body;
	}
	public void setBody(byte[] body) {
		this.body = body;
	}
	
	@Override
	public String toString() {
		return "[Method: "+getMethod()+", Path: "+getPath()+", Version: "+getVersion()+", Params: "+getQueryParams()+", Headers: "+getHeaders()+" ]";
	}
	
}
