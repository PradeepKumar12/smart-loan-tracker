package com.loantracker.repository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Lazy;

import com.google.api.services.sheets.v4.model.AppendValuesResponse;
import com.loantracker.service.GoogleSheetsService;

@Repository
@Lazy
public class GoogleSheetsRepository {

    private final GoogleSheetsService sheetsService;

    public GoogleSheetsRepository(GoogleSheetsService sheetsService) {
        this.sheetsService = sheetsService;
    }

    public List<List<Object>> read(String range) throws IOException {
        return sheetsService.read(range);
    }

    public AppendValuesResponse append(String range, List<List<Object>> rows) throws IOException {
        return sheetsService.append(range, rows);
    }

    public AppendValuesResponse appendAndVerify(
            String range,
            List<List<Object>> rows,
            String idColumnRange,
            String id,
            int idColumnIndex) throws IOException {
        try {
            return sheetsService.append(range, rows);
        } catch (IOException unknownOutcome) {
            Optional<List<Object>> existing = findById(idColumnRange, idColumnIndex, id);
            if (existing.isPresent()) {
                return null;
            }
            throw unknownOutcome;
        }
    }

    public boolean updateById(
            String range,
            int idColumnIndex,
            String id,
            List<Object> replacementRow) throws IOException {
        Optional<RowLocation> location = findRowLocation(range, idColumnIndex, id);
        if (location.isEmpty()) {
            return false;
        }

        String updateRange = exactRowRange(range, location.get().rowNumber());
        sheetsService.update(updateRange, List.of(replacementRow));
        return true;
    }

    public boolean deleteById(
            String range,
            int idColumnIndex,
            String id,
            int sheetId) throws IOException {
        Optional<RowLocation> location = findRowLocation(range, idColumnIndex, id);
        if (location.isEmpty()) {
            return false;
        }

        int rowNumber = location.get().rowNumber();
        try {
            sheetsService.deleteRow(sheetId, rowNumber);
            return true;
        } catch (IOException unknownOutcome) {
            Optional<RowLocation> afterDelete = findRowLocation(range, idColumnIndex, id);
            if (afterDelete.isEmpty()) {
                return true;
            }
            throw unknownOutcome;
        }
    }

    public Optional<List<Object>> findById(String range, int idColumnIndex, String id)
            throws IOException {
        return findRowLocation(range, idColumnIndex, id).map(RowLocation::row);
    }

    private Optional<RowLocation> findRowLocation(String range, int idColumnIndex, String id)
            throws IOException {
        List<List<Object>> rows = sheetsService.read(range);
        int firstRowNumber = firstRowNumber(range);

        for (int index = 0; index < rows.size(); index++) {
            List<Object> row = new ArrayList<>(rows.get(index));
            if (idColumnIndex < row.size()
                    && id.equals(String.valueOf(row.get(idColumnIndex)))) {
                return Optional.of(new RowLocation(firstRowNumber + index, row));
            }
        }
        return Optional.empty();
    }

    private int firstRowNumber(String range) {
        int exclamation = range.indexOf('!');
        String localRange = exclamation >= 0 ? range.substring(exclamation + 1) : range;
        int start = 1;
        for (int index = 0; index < localRange.length(); index++) {
            char character = localRange.charAt(index);
            if (Character.isDigit(character)) {
                start = Integer.parseInt(localRange.substring(index).replaceAll("[^0-9].*", ""));
                break;
            }
        }
        return start;
    }

    private String exactRowRange(String range, int rowNumber) {
        int exclamation = range.indexOf('!');
        if (exclamation >= 0) {
            String sheetName = range.substring(0, exclamation);
            String localRange = range.substring(exclamation + 1);
            String columns = localRange.replaceAll("\\d.*$", "");
            if (columns.contains(":")) {
                String[] bounds = columns.split(":");
                return sheetName + "!" + bounds[0].trim() + rowNumber
                        + ":" + bounds[1].trim() + rowNumber;
            }
            return sheetName + "!" + columns + rowNumber;
        }
        return range + "!" + rowNumber;
    }

    private record RowLocation(int rowNumber, List<Object> row) {
    }
}
