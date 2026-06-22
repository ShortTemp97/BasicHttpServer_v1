package com.ot.testing.Testing.basicserver.EnumTesting;

public enum MetaData {
	GET(true, false),
	POST(false, true),
	DELETE(false, false);
	
	boolean safe; boolean requestSupportBody;
	MetaData(boolean safe, boolean requestSupportBody){
		this.safe=safe;
		this.requestSupportBody=requestSupportBody;
	}
	
	public boolean isSafe() {
		return safe;
	}
	
	public boolean isRequestBodySupported() {
		return requestSupportBody;
	}
}
