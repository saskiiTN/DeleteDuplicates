package application;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

public class Controller {
	private Map<String , List<FileInfo>> map = new HashMap<>();
	@FXML
	private TextField pathTextInput;
	@FXML
	private Label errorMessage;
	@FXML
	private Button scanButton;
	
	@FXML
    private TreeTableView<RowInfo> treeTableView;
    @FXML
    private TreeTableColumn<RowInfo, String> nameCol;
    @FXML
    private TreeTableColumn<RowInfo, String> pathCol;
    @FXML
    private TreeTableColumn<RowInfo, String> sizeCol;
    @FXML
    private TreeTableColumn<RowInfo, Long> DuplicatesCol;
	
	
	
	@FXML
	public void initialize() {
		//hetha bch ya3rf el TreeTable kol data fi ay column y7otna
		//we add root element w ba3d na3mlolo hide
		nameCol.setCellValueFactory(param ->param.getValue().getValue().nameProperty());
		pathCol.setCellValueFactory(param ->param.getValue().getValue().pathProperty());
		sizeCol.setCellValueFactory(param ->param.getValue().getValue().sizeProperty());
		DuplicatesCol.setCellValueFactory(param -> param.getValue().getValue().DuplicatesProperty().asObject());
		
		TreeItem<RowInfo> root = new TreeItem<>(new RowInfo("Root", "Root","Root",67));
        root.setExpanded(true);
        
        treeTableView.setRoot(root);
        treeTableView.setShowRoot(false);
	}
	
	public String getPath() {
		return pathTextInput.getText();
	}
	
	public void FillList(String path) {
		File file = new File(path);
		File [] fileList = file.listFiles();
		
		for(File f : fileList) {
			if(f.isDirectory()) {
				FillList(f.getAbsolutePath());
			}
			else {
				addFileToList(f);
			}
		}
	}
	
	public void addFileToList(File f) {
		String fileName = f.getName();
		String filePath = f.getAbsolutePath();
		long fileSize = f.length();
		
		String key = fileName+"_"+fileSize;
		map.putIfAbsent(key,new ArrayList<>());
		map.get(key).add(new FileInfo(filePath,fileName,fileSize));
	}
	
	//kol item fel map nzidolo parent row , ken el file 3ndo doubles nzidohom as children lel parent row
	public void FillTable() {
		for(List<FileInfo> l : map.values()) {
			TreeItem<RowInfo> rowParent = new TreeItem<>(new RowInfo(l.get(0).getName(),l.get(0).getPath(),convertSize(l.get(0).getSize()),l.size()));
			System.out.println(l.get(0).getName()+l.size());
			if(l.size()>1) {
				for(int i = 1;i<l.size();i++) {
					TreeItem<RowInfo> rowChild = new TreeItem<>(new RowInfo(l.get(i).getName(),l.get(i).getPath(),convertSize(l.get(i).getSize()),0L));
					rowParent.getChildren().add(rowChild);
				}
			}
			treeTableView.getRoot().getChildren().add(rowParent);
		}
	}
	
	public void emptyTable() {
		treeTableView.setRoot(null);
		TreeItem<RowInfo> root = new TreeItem<>(new RowInfo("Root", "Root","Root",67));
        root.setExpanded(true);
        
        treeTableView.setRoot(root);
        treeTableView.setShowRoot(false);
	}
	
	public void scan() {
		emptyTable();
		map.clear();
		File test = new File(getPath());
		if(test.isDirectory()) {
			FillList(getPath());
			FillTable();
		}
		else {
			errorMessage.setText("Invalid Path");
		}
	}
	public void deleteDuplicates() {
		for(List<FileInfo> l : map.values()) {
			if(l.size()>1) {
				for(int i = l.size()-1 ;i>0;i--) {
					File toRemove = new File(l.get(i).getPath());
					Path pathToFile = Paths.get(l.get(i).getPath());

			        try {
			            boolean wasDeleted = Files.deleteIfExists(pathToFile);
			            if (wasDeleted) {
			                System.out.println("File was deleted: " + pathToFile.getFileName());
			            } else {
			                System.out.println("File did not exist or could not be deleted for another reason.");
			            }
			        } catch (IOException e) {
			            // Catch specific I/O errors like permission problems or directory not empty
			            System.err.println("Error deleting file: " + e.getMessage());
			            e.printStackTrace();
			        }
					l.remove(i);
				}
			}
		}
		emptyTable();
		FillTable();
	}
	public String convertSize(long size) {
		float convertedSize;
		convertedSize = size;
		String[]Unit = {"B","kB","MB","GB","TB"};
		int unit = 0;
		while(convertedSize>1024) {
			convertedSize = convertedSize / 1024;
			unit++;
		}
		return (int)(Math.ceil(convertedSize))+" "+Unit[unit];
	}
	
	public void browseFolder(ActionEvent e) {
		DirectoryChooser directoryChooser = new DirectoryChooser();
		directoryChooser.setTitle("Select a Folder");
		directoryChooser.setInitialDirectory(new File("c:\\"));
		
		Stage stage = (Stage)scanButton.getScene().getWindow();
		File folder = directoryChooser.showDialog(stage);
		
		if(folder != null) {
			pathTextInput.setText(folder.getAbsolutePath());
		}
	}
}
