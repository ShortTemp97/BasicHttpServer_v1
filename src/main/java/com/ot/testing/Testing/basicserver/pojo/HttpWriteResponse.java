package com.ot.testing.Testing.basicserver.pojo;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ot.testing.Testing.basicserver.core.ResponseWriter;

public class HttpWriteResponse implements ResponseWriter {
	private static final Logger LOG = LoggerFactory.getLogger(HttpWriteResponse.class);

	@Override
	public void write(OutputStream out, HttpResponse response) throws IOException {
		LOG.info("Preparing for HTTP response. ");
		StringBuilder builder = new StringBuilder();
		builder.append("HTTP/1.1 ").append(response.getStatus() + " ").append(response.getReasonPhrase() + CRLF);

		response.getHeaders().forEach((key, value) -> {
			builder.append(key).append(": ").append(value).append(CRLF);
		});
		builder.append(CRLF);
		LOG.debug("Response headers:\n{}", builder);
		out.write(builder.toString().getBytes(StandardCharsets.UTF_8));
		if (response.getBody() != null) {
			LOG.debug("Response body: {}", new String(response.getBody(), StandardCharsets.UTF_8).substring(0,
					Math.min(response.getBody().length, 100)));
			out.write(response.getBody());
		}
		LOG.info("Sending response to the end user.");
		out.flush();
	}
}
