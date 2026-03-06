package com.example.demo;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RowService {
    private final AtomicLong idGenerator = new AtomicLong(1000);
    private final Map<Long, GridRow> rows = new ConcurrentHashMap<>();

    public RowService() {
        save(new GridRow(null, "AAPL", 192.24, 2_400_000));
        save(new GridRow(null, "MSFT", 421.18, 1_650_000));
        save(new GridRow(null, "GOOGL", 167.91, 1_120_000));
    }

    public List<GridRow> findAll() {
        List<GridRow> list = new ArrayList<>(rows.values());
        list.sort(Comparator.comparing(GridRow::getId));
        return list;
    }

    public GridRow save(GridRow input) {
        long id = input.getId() == null ? idGenerator.incrementAndGet() : input.getId();
        GridRow row = new GridRow(id, input.getSymbol(), input.getPrice(), input.getVolume());
        rows.put(id, row);
        return row;
    }
}
