package com.loantracker.service;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Lazy;

import com.loantracker.model.SheetSchemas;

@Service
@Lazy
public class SheetSchemaService {

    private final GoogleSheetsService sheetsService;

    public SheetSchemaService(GoogleSheetsService sheetsService) {
        this.sheetsService = sheetsService;
    }

    public void ensureSchema() throws IOException {
        Map<String, List<String>> schemas = new LinkedHashMap<>();
        schemas.put(SheetSchemas.LOANS, SheetSchemas.LOAN_HEADERS);
        schemas.put(SheetSchemas.PAYMENTS, SheetSchemas.PAYMENT_HEADERS);
        schemas.put(SheetSchemas.CARDS, SheetSchemas.CARD_HEADERS);
        schemas.put(SheetSchemas.CARD_PAYMENTS, SheetSchemas.CARD_PAYMENT_HEADERS);

        Set<String> existingTitles = new HashSet<>(sheetsService.sheetTitles());
        Map<String, List<List<Object>>> headerRows = new LinkedHashMap<>();

        for (Map.Entry<String, List<String>> entry : schemas.entrySet()) {
            String title = entry.getKey();
            if (existingTitles.contains(title)) {
                String range = title + "!A1:" + columnLetter(entry.getValue().size()) + "1";
                List<List<Object>> headerRow = sheetsService.read(range);
                headerRows.put(title, headerRow);

                if (!headerRow.isEmpty() && headerRow.stream().noneMatch(row -> row == null || row.isEmpty())
                        && !exactHeaderMatch(headerRow.getFirst(), entry.getValue())) {
                    throw new IllegalStateException(
                            "Header mismatch in tab '" + title
                                    + "'. No sheet changes were made.");
                }
            }
        }

        for (Map.Entry<String, List<String>> entry : schemas.entrySet()) {
            String title = entry.getKey();
            List<Object> objects = entry.getValue().stream().map(value -> (Object) value).toList();
            if (!existingTitles.contains(title)) {
                sheetsService.addSheet(title);
                sheetsService.append(title + "!A1:" + columnLetter(objects.size()) + "1",
                        List.of(objects));
                continue;
            }

            List<List<Object>> headerRow = headerRows.get(title);
            if (headerRow == null || headerRow.isEmpty()
                    || headerRow.stream().allMatch(row -> row == null || row.isEmpty())) {
                sheetsService.append(title + "!A1:" + columnLetter(objects.size()) + "1",
                        List.of(objects));
            }
        }
    }

    private boolean exactHeaderMatch(List<Object> actual, List<String> expected) {
        if (actual == null || actual.size() != expected.size()) {
            return false;
        }
        for (int index = 0; index < expected.size(); index++) {
            if (!expected.get(index).equals(String.valueOf(actual.get(index)))) {
                return false;
            }
        }
        return true;
    }

    private String columnLetter(int columnCount) {
        StringBuilder result = new StringBuilder();
        while (columnCount > 0) {
            columnCount--;
            result.insert(0, (char) ('A' + (columnCount % 26)));
            columnCount /= 26;
        }
        return result.toString();
    }
}
