package com.example.compiler.tables;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class TableData {
    IntegerProperty id;
    StringProperty word;

    public TableData(Integer id, String word) {
        this.id = new SimpleIntegerProperty(id);
        this.word = new SimpleStringProperty(word);
    }
    public Integer getId() {
        return id.get();
    }

    public void setId(Integer id) {
        this.id.set(id);
    }

    public String getWord() {
        return word.get();
    }

    public void setWord(String word) {
        this.word.set(word);
    }

}
