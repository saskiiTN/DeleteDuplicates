package application;

import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class RowInfo {
	private final SimpleStringProperty name;
	private final SimpleStringProperty path;
	private final SimpleStringProperty size;
	private final SimpleLongProperty Duplicates;

	public RowInfo(String name, String path , String size ,long Duplicates) {
		this.name = new SimpleStringProperty(name);
		this.path = new SimpleStringProperty(path);
		this.size = new SimpleStringProperty(size);
		this.Duplicates = new SimpleLongProperty(Duplicates);
	}

	public StringProperty nameProperty() { return name; }
	public StringProperty pathProperty() { return path; }
	public StringProperty sizeProperty() {return size;}
	public LongProperty DuplicatesProperty() {return Duplicates;}

	
	
}
