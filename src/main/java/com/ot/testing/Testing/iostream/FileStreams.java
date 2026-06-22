package com.ot.testing.Testing.iostream;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class FileStreams {

	private static final String text = """
			Java looks for files in the current working directory. Generally, this is the directory you were
			in when you typed java program_name to start running the program. You can open a file in a
			different directory by passing a full or relative path to the file from the current working
			directory. For example, to read the file /etc/hosts no matter which directory is current, you can
			do this:
			FileInputStream fis = new FileInputStream("/etc/hosts");
			Notice that this code depends on Unix-style pathnames. It is not guaranteed to work on
			Windows or the Mac, though it might; some runtime environments like Apple's Macintosh
			Runtime for Java include extra code to translate from Unix-style filenames to the native style.
			If the file you're trying to read does not exist when the FileInputStream object is
			constructed, a FileNotFoundException (a subclass of java.io.IOException) is thrown. If
			for some other reason a file cannot be read—for example, the current process does not have
			read permission for the file—some other kind of IOException is thrown.
			Example 4.1 reads filenames from the command line, then copies the named files onto
			System.out. The StreamCopier.copy() method from Example 3.3 in the last chapter does
			the actual reading and writing. Notice that that method does not care that the input is coming
			from a file or going to the console. It works regardless of the type of the input and output
			streams it's copying. It will work equally well for other streams still to be introduced,
			including ones that did not even exist when StreamCopier was created.
						""";

	public void inputFile(String name) throws IOException {
		System.out.println("File Input stream starts");
		try (FileInputStream fis = new FileInputStream(name)) {
			System.out.println();
			int n;
			while ((n = fis.available()) > 0) {
				byte b[] = new byte[n];
				int res = fis.read(b);
				if (res == -1)
					break;

				String s = new String(b);

				System.out.println(s);
			}
		} catch (Exception e) {
			System.out.println("Failed to read the file.");
		}finally {
			System.out.println("File Input stream ends");
		}
	}
	
	public void outputFile(String name) throws IOException{
		System.out.println("File Ouput Stream Starts");
		File file=new File(name);
		try(FileOutputStream out=new FileOutputStream(file)){
			byte[] b=text.getBytes();
			
			out.write(b);
			System.out.println(file.getAbsolutePath());
			System.out.println(file.getParent());
			System.out.println(file.getUsableSpace()/1024);
		}finally {
			System.out.println("File ouput stream ends");
		}
	}
}
