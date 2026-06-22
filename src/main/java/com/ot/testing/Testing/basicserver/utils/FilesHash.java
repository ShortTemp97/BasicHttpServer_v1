package com.ot.testing.Testing.basicserver.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FilesHash {
	public static String hash(byte[] bytes) throws NoSuchAlgorithmException {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] digest = md.digest(bytes);

		StringBuilder builder = new StringBuilder();
		for (byte b : digest) {
			builder.append(String.format("%02x", b));
		}

		return builder.toString();
	}
}
