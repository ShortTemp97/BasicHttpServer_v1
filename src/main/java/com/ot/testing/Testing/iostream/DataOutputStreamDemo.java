package com.ot.testing.Testing.iostream;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class DataOutputStreamDemo {

	public void test1() {
		DataOutputStream dos = null;

		try {
			dos = new DataOutputStream(new FileOutputStream("001.dat"));
			for (int i = 1; i <= 20; i++) {
				dos.writeInt(i);
			}
		} catch (IOException e) {
			System.err.println(e);
		} finally {
			try {
				if (dos != null)
					dos.close();
			} catch (IOException e) {
			}
		}
	}

	public void test2() {
		DataInputStream din = null;
		try {
			din = new DataInputStream(new FileInputStream("001.dat"));
			while (true) {
				int n = din.readInt();
				System.out.println(n);
			}
		} catch (IOException e) {
			System.err.println(e);
		} finally {
			try {
				if (din != null)
					din.close();
			} catch (IOException e) {
			}
		}
	}
}
