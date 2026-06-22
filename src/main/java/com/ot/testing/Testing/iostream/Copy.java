package com.ot.testing.Testing.iostream;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Copy {

	public static void copy(InputStream in, OutputStream out) throws IOException {
		// Do not allow other threads to read from the input
		// or write to the output while copying is taking place
		long start = System.nanoTime();
		synchronized (in) {
			synchronized (out) {
				byte buffer[] = new byte[8192];
//				byte buffer[] = new byte[256];
				while (true) {
					int readBytes = in.read(buffer);
					if (readBytes == -1)
						break;
					out.write(buffer, 0, readBytes);
				}
			}
		}
		long end = System.nanoTime();
		double millis = (end - start) / 1_000_000.0;
		System.out.printf("(Normal) Total Time for Completion: %.2f ms%n", millis);
	}

	public static void bufferCopy(InputStream in, OutputStream out) throws IOException {
		long start = System.nanoTime();
		synchronized (in) {
			synchronized (out) {
				BufferedInputStream bin = new BufferedInputStream(in);
				BufferedOutputStream bout = new BufferedOutputStream(out);

//				//Reads one byte at a time. 
//				while (true) {
//					int datum = bin.read();
//					if (datum == -1)
//						break;
//					bout.write(datum);
//				}

				byte[] buffer = new byte[8192];
				int bytesRead;
				while ((bytesRead = bin.read(buffer)) != -1) {
					bout.write(buffer, 0, bytesRead);
				}
				
				bout.flush();
			}
		}
		long end = System.nanoTime();
		double millis = (end - start) / 1_000_000.0;
		System.out.printf("(Buffered) Total Time for Completion: %.2f ms%n", millis);
	}
}
