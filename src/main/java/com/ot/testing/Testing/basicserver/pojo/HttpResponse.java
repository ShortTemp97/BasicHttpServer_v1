package com.ot.testing.Testing.basicserver.pojo;

import java.util.HashMap;
import java.util.Map;

public class HttpResponse {
	private int status;
	private String reasonPhrase;
	private Map<String, String> headers=new HashMap<String, String>();
	private byte[] body;
	
	public int getStatus() {
		return status;
	}
	public void setStatus(int status) {
		this.status = status;
	}
	public Map<String, String> getHeaders() {
		return headers;
	}
	public void setHeaders(String key, String value) {
		this.headers.put(key, value);
	}
	public String getReasonPhrase() {
		return reasonPhrase;
	}
	public void setReasonPhrase(String reasonPhrase) {
		this.reasonPhrase = reasonPhrase;
	}
	public byte[] getBody() {
		return body;
	}
	public void setBody(byte[] body) {
		this.body = body;
	}
	
	@Override
	public String toString() {
		return "[Status: "+status+", Reason: "+reasonPhrase+", Headers: "+headers+"]";
	}
	
}
