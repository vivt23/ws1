package com.example.demo;

public class RowUpdateEvent {
    private String type;
    private GridRow row;

    public RowUpdateEvent() {
    }

    public RowUpdateEvent(String type, GridRow row) {
        this.type = type;
        this.row = row;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public GridRow getRow() {
        return row;
    }

    public void setRow(GridRow row) {
        this.row = row;
    }
}
