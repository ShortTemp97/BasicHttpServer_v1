package com.ot.testing.Testing.basicserver.pojo;

public enum HttpStatusCode {
	SUCCESS_200_OK(200, "Ok"),
	SUCCESS_201_CREATED(201, "Created"),
	SUCCESS_202_ACCEPTED(202, "Accepted"),
	SUCCESS_204_NO_CONTENT(204, "No Content"),
	
	CLIENT_ERROR_400_BAD_REQUEST(400, "Bad Request"),
	CLIENT_ERROR_401_UNAUTHORIZED(401, "Unauthorized"),
	CLIENT_ERROR_403_FORBIDDEN(403, "Forbidden"),
	CLIENT_ERROR_404_NOT_FOUND(404, "Not Found"),
	CLIENT_ERROR_405_METHOD_NOT_ALLOWED(404, "Method Not Allowed"),
	CLIENT_ERROR_406_NOT_ACCEPTABLE(406, "Not Acceptable"),
	CLIENT_ERROR_408_REQUEST_TIMEOUT(408, "Request Timeout"),
	CLIENT_ERROR_409_CONFLICT(409, "Conflict"),
	CLIENT_ERROR_411_LENGTH_REQUIRED(411, "Length Required"),
	CLIENT_ERROR_413_PAYLOAD_TOO_LARGE(413, "Files size too large"),
	CLIENT_ERROR_414_URI_TOO_LONG(414, "URI too Long"),
	
	SERVER_ERROR_500_INTERNAL_SERVER_ERROR(500, "Internal Server Error"),
	SERVER_ERROR_501_NOT_IMPLEMENTED(501, "Not Implemented"),
	SERVER_ERROR_502_BAD_GATEWAY(502, "Bad Gateway"),
	SERVER_ERROR_503_SERVICE_UNAVAILABLE(503, "Service Unavailable"),
	SERVER_ERROR_505_HTTP_VERSION_NOT_SUPPORTED(505, "HTTP version not supported"),
	;
	
	int statusCode;
	String statusMessage;
	HttpStatusCode(int statusCode, String statusMessage){
		this.statusCode=statusCode;
		this.statusMessage=statusMessage;
	}
	
	public int getStatusCode() {
		return statusCode;
	}
	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}
	public String getStatusMessage() {
		return statusMessage;
	}
	public void setStatusMessage(String statusMessage) {
		this.statusMessage = statusMessage;
	}
	
}
