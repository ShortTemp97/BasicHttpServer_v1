package com.ot.testing.Testing.iostream;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class PrintFilterStream extends FilterInputStream {

	public PrintFilterStream(InputStream in) {
		super(in);
	}
	
	public int read() throws IOException {
		int b=in.read();
		
		if (b == -1)
            return -1;
		
		//Carriage Return, New Line, tab, end of stream
		if(b==10 || b==13 || b==9 || b==-1) return b;
		else if(b>=32 && b<=126) return b;
		else return '?';
	}
	
	public int read(byte[] data, int offset, int length) throws IOException {
		int result=in.read(data, offset, length);
		if (result == -1)
            return -1;
		for(int i=offset;i<offset+result;i++) {
			if(data[i]==10 || data[i]==13 || data[i]==9 || data[i]==-1) ;
			else if (data[i]<32 || data[i]>126) data[i]=(byte) '?';
		}
		return result;
	}
}
