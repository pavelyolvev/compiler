package com.example.compiler;

import com.example.compiler.tables.TableData;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;

public class TableController {

    @FXML
    private TableView<TableData> tableLex;

    @FXML
    private TableView<TableData> tableWords;
    @FXML
    private TableColumn<TableData, Integer> idColumn;

    @FXML
    private TableColumn<TableData, String> wordColumn;

    @FXML
    void initialize() {
        System.out.println("init");
        List<TableData> data = new ArrayList<>();
        data.add(new TableData(1, "String 1"));
        data.add(new TableData(2, "String 2"));
        data.add(new TableData(3, "String 3"));

        tableWords.setItems(FXCollections.observableArrayList(data));
        idColumn.setCellValueFactory(new PropertyValueFactory<>("Id"));
        wordColumn.setCellValueFactory(new PropertyValueFactory<>("Word"));
        tableWords.refresh();

    }
}
