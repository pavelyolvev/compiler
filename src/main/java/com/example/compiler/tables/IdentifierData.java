package com.example.compiler.tables;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class IdentifierData {
    IntegerProperty id;
    IntegerProperty init;
    StringProperty word;
    StringProperty type;

    public IdentifierData(Integer id, String word, Integer init, String type) {
        this.id = new SimpleIntegerProperty(id);
        this.init = new SimpleIntegerProperty(init);
        this.word = new SimpleStringProperty(word);
        this.type = new SimpleStringProperty(type);
    }
    public Integer getId() {
        return id.get();
    }

    public void setId(Integer id) {
        this.id.set(id);
    }
    public Integer getInit() {
        return init.get();
    }

    public void setInit(Integer init) {
        this.init.set(init);
    }

    public String getWord() {
        return word.get();
    }

    public void setWord(String word) {
        this.word.set(word);
    }
    public String getType() {
        return type.get();
    }

    public void setType(String type) {
        this.type.set(type);
    }

}
