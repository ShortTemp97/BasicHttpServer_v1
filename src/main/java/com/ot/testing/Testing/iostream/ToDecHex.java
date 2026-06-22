package com.ot.testing.Testing.iostream;

import java.io.FileInputStream;
import java.io.IOException;

public class ToDecHex {
	
	public static void toDec(String filename) throws IOException, InterruptedException {
		
		FileInputStream fis=new FileInputStream(filename);
		byte[] buffer=new byte[16];
		int readBytes;
		boolean end=false;
		while(!end) {
			readBytes=0;
			int readVal=fis.read(buffer, readBytes, buffer.length-readBytes);
			if(readVal==-1) {
				end=true;
				break;
			}
			readBytes+=readVal;
//			Thread.sleep(2000);
			for(int i=0;i<readBytes;i++) {
				int dec=buffer[i];
				
//				System.out.print(dec+" "+((char)dec));
//				System.out.write(dec);
				System.out.print(Integer.toHexString(dec)+" ");
			}
			System.out.println();
		}
		
		fis.close();
			
	}
}
