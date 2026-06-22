package com.ot.testing.Testing.utils;

public enum EnumTest {
	GET, HEAD, POST, PUT, DELETE, OPTIONS, PATCH;
	
	public static final int MAX_LENGTH;
	static {
		int max=-1;
		for(EnumTest t: values()) {
			if(t.name().length() > max) max=t.name().length();
		}
		
		MAX_LENGTH=max;
	}
}
