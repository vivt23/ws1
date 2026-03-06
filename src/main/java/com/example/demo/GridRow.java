package com.example.demo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class GridRow {
    private Long id;

    @NotBlank
    private String symbol;

    @PositiveOrZero
    private double price;

    @PositiveOrZero
    private long volume;

    public GridRow() {
    }

    public GridRow(Long id, String symbol, double price, long volume) {
        this.id = id;
        this.symbol = symbol;
        this.price = price;
        this.volume = volume;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public long getVolume() {
        return volume;
    }

    public void setVolume(long volume) {
        this.volume = volume;
    }
}
