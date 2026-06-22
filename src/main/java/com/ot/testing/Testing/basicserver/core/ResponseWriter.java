package com.ot.testing.Testing.basicserver.core;

import java.io.IOException;
import java.io.OutputStream;

import com.ot.testing.Testing.basicserver.pojo.HttpResponse;

public interface ResponseWriter {
	public String CRLF="\r\n";
	public void write(OutputStream out, HttpResponse response) throws IOException;
}
