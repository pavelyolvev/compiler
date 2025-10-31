package com.example.compiler.tables;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SyntaxData {
    StringProperty name;
    IntegerProperty start;
    IntegerProperty end;

    public SyntaxData(String name, int start, int end) {
        this.name = new SimpleStringProperty(name);
        this.start = new SimpleIntegerProperty(start);
        this.end = new SimpleIntegerProperty(end);
    }
    public Integer getStart() {
        return start.get();
    }

    public void setStart(Integer id) {
        this.start.set(id);
    }
    public Integer getEnd() {
        return end.get();
    }

    public void setEnd(Integer id) {
        this.end.set(id);
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

}
