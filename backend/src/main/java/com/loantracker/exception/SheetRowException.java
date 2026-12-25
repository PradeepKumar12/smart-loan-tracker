package com.loantracker.exception;

public class SheetRowException extends RuntimeException {

    private final String tab;
    private final int rowNumber;

    public SheetRowException(String tab, int rowNumber, String message) {
        super(message);
        this.tab = tab;
        this.rowNumber = rowNumber;
    }

    public String getTab() {
        return tab;
    }

    public int getRowNumber() {
        return rowNumber;
    }

    @Override
    public String getMessage() {
        return "Malformed row in tab " + tab + " at row " + rowNumber + ": " + super.getMessage();
    }
}
