package application;

public class FileInfo {
	String name;
	String path;
	long size;
	
	public FileInfo(String path,String name,long size) {
		this.path = path;
		this.name = name;
		this.size = size;
	}
	public String getName() {
		return this.name;
	}
	public String getPath() {
		return this.path;
	}
	public long getSize() {
		return this.size;
	}
}
