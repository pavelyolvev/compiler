package com.example.compiler.tables;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ResultData {
    IntegerProperty idTable;
    IntegerProperty id;
    IntegerProperty idToken;
    StringProperty word;

    public ResultData(int id, int idTable, int idtoken, String word) {
        this.idTable = new SimpleIntegerProperty(idTable);
        this.id = new SimpleIntegerProperty(id);
        this.idToken = new SimpleIntegerProperty(idtoken);
        this.word = new SimpleStringProperty(word);
    }

    public String getIds() {
        return "("+idTable.get()+", " + idToken.get()+")";
    }
    public int getId() {
        return id.get();
    }

    public void setId(int id) {
        this.id.set(id);
    }
    public int getIdTable() {
        return idTable.get();
    }

    public void setIdTable(int id) {
        this.idTable.set(id);
    }
    public int getIdToken() {
        return idToken.get();
    }

    public void setIdToken(int id) {
        this.idToken.set(id);
    }

    public String getWord() {
        return word.get();
    }

    public void setWord(String word) {
        this.word.set(word);
    }

}
