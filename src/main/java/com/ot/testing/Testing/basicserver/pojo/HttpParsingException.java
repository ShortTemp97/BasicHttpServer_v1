package com.ot.testing.Testing.basicserver.pojo;

public class HttpParsingException extends Exception {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	HttpStatusCode status;
	Exception e;
	public HttpParsingException(HttpStatusCode status) {
		super(status.statusMessage);
		this.status=status;
	}
	public HttpParsingException(HttpStatusCode status, String message) {
		super(status.statusMessage+": "+ message);
		this.status=status;
	}
	
	public HttpParsingException(HttpStatusCode status, String message, Throwable cause) {
		super(status.statusMessage+": "+ message, cause);
		this.status=status;
	}
	
	public HttpStatusCode getStatus() {
		return status;
	}
	public void setStatus(HttpStatusCode status) {
		this.status = status;
	}
	
}
