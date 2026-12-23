package client.gui;

import common.model.HumanBeing;

import javax.swing.table.AbstractTableModel;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class HumanTableModel extends AbstractTableModel {
    private final List<HumanBeing> masterList = new ArrayList<>();
    private List<HumanBeing> displayedList = new ArrayList<>();

    private String filterString = "";
    private int sortedColumn = -1;
    private boolean ascending = true;

    private final String[] columnKeys = {
            "col_id", "col_name", "col_x", "col_y", "col_date", "col_hero",
            "col_toothpick", "col_speed", "col_soundtrack", "col_waiting",
            "col_mood", "col_car_name", "col_car_cool"
    };

    private ResourceBundle bundle;
    private Locale locale;

    public HumanTableModel(ResourceBundle bundle, Locale locale) {
        this.bundle = bundle;
        this.locale = locale;
    }

    public void updateLocale(ResourceBundle bundle, Locale locale) {
        this.bundle = bundle;
        this.locale = locale;
        fireTableHeadersChanged();
    }

    public synchronized void setElements(List<HumanBeing> elements) {
        masterList.clear();
        masterList.addAll(elements);
        applyFilterAndSort();
    }

    public synchronized void setFilter(String filter) {
        this.filterString = filter.trim().toLowerCase();
        applyFilterAndSort();
    }

    public synchronized void setSort(int column, boolean ascending) {
        this.sortedColumn = column;
        this.ascending = ascending;
        applyFilterAndSort();
    }

    private void applyFilterAndSort() {
        Stream<HumanBeing> stream = masterList.stream();

        // 1. Filtering using Stream API
        if (!filterString.isEmpty()) {
            stream = stream.filter(hb ->
                    String.valueOf(hb.id()).contains(filterString) ||
                            hb.name().toLowerCase().contains(filterString) ||
                            String.valueOf(hb.coordinates().x()).contains(filterString) ||
                            String.valueOf(hb.coordinates().y()).contains(filterString) ||
                            hb.creationDate().toString().contains(filterString) ||
                            hb.soundtrackName().toLowerCase().contains(filterString) ||
                            (hb.minutesOfWaiting() != null && String.valueOf(hb.minutesOfWaiting()).contains(filterString)) ||
                            hb.mood().name().toLowerCase().contains(filterString) ||
                            (hb.car() != null && hb.car().name().toLowerCase().contains(filterString))
            );
        }

        // 2. Sorting using Stream API
        if (sortedColumn >= 0) {
            Comparator<HumanBeing> comparator = getComparatorForColumn(sortedColumn);
            if (comparator != null) {
                if (!ascending) {
                    comparator = comparator.reversed();
                }
                stream = stream.sorted(comparator);
            }
        }

        displayedList = stream.collect(Collectors.toList());
        fireTableDataChanged();
    }

    private Comparator<HumanBeing> getComparatorForColumn(int col) {
        return switch (col) {
            case 0 -> Comparator.comparing(HumanBeing::id);
            case 1 -> Comparator.comparing(HumanBeing::name);
            case 2 -> Comparator.comparing(hb -> hb.coordinates().x());
            case 3 -> Comparator.comparing(hb -> hb.coordinates().y());
            case 4 -> Comparator.comparing(HumanBeing::creationDate);
            case 5 -> Comparator.comparing(HumanBeing::realHero);
            case 6 -> Comparator.comparing(hb -> hb.hasToothpick() != null && hb.hasToothpick());
            case 7 -> Comparator.comparing(HumanBeing::impactSpeed);
            case 8 -> Comparator.comparing(HumanBeing::soundtrackName);
            case 9 -> Comparator.comparing(hb -> hb.minutesOfWaiting() != null ? hb.minutesOfWaiting() : Integer.MIN_VALUE);
            case 10 -> Comparator.comparing(hb -> hb.mood().name());
            case 11 -> Comparator.comparing(hb -> hb.car() != null ? hb.car().name() : "");
            case 12 -> Comparator.comparing(hb -> hb.car() != null && hb.car().cool() != null && hb.car().cool());
            default -> null;
        };
    }

    @Override
    public int getRowCount() {
        return displayedList.size();
    }

    @Override
    public int getColumnCount() {
        return columnKeys.length;
    }

    @Override
    public String getColumnName(int column) {
        return bundle.getString(columnKeys[column]);
    }

    public synchronized HumanBeing getRow(int row) {
        if (row >= 0 && row < displayedList.size()) {
            return displayedList.get(row);
        }
        return null;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        HumanBeing hb = displayedList.get(rowIndex);
        NumberFormat numFormat = NumberFormat.getInstance(locale);

        // Use only this localized formatter (delete the old line 135):
        DateTimeFormatter dateFormat = DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM)
                .withLocale(locale);

        return switch (columnIndex) {
            case 0 -> hb.id();
            case 1 -> hb.name();
            case 2 -> numFormat.format(hb.coordinates().x());
            case 3 -> numFormat.format(hb.coordinates().y());
            // ... rest of your switch case statement
            case 4 -> hb.creationDate().format(dateFormat);
            case 5 -> hb.realHero();
            case 6 -> hb.hasToothpick();
            case 7 -> numFormat.format(hb.impactSpeed());
            case 8 -> hb.soundtrackName();
            case 9 -> hb.minutesOfWaiting();
            case 10 -> hb.mood();
            case 11 -> hb.car() != null ? hb.car().name() : null;
            case 12 -> hb.car() != null ? hb.car().cool() : null;
            default -> null;
        };
    }

    private void fireTableHeadersChanged() {
        fireTableStructureChanged();
    }
}
