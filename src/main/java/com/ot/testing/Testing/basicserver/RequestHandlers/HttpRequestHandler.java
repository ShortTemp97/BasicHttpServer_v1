package com.ot.testing.Testing.basicserver.RequestHandlers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import com.ot.testing.Testing.basicserver.pojo.HttpParsingException;
import com.ot.testing.Testing.basicserver.pojo.HttpRequest;
import com.ot.testing.Testing.basicserver.pojo.HttpResponse;

public interface HttpRequestHandler {
	long MAX_FILE_SIZE = 20 * 1024 * 1024;
	Pattern SUPPORTED_NAME_FORMAT=Pattern.compile("[a-zA-Z0-0-9._-]+");

	HttpResponse handleRequest(HttpRequest request) throws HttpParsingException, IOException;
}
