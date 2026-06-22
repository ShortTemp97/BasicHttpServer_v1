package com.ot.testing.Testing.iostream;

import java.io.IOException;
import java.io.InputStream;

public class StreamPrinter {
	InputStream in;

	public StreamPrinter(InputStream in) {
		this.in = in;
	}

	public void print() {
		try {
			while (true) {
				int datum = in.read();
				if (datum == -1)
					break;
				System.out.println(datum);
//				System.out.write(datum);
			}
		} catch (IOException e) {
			System.err.println("Couldn't read from System.in!");
		}
	}
}
