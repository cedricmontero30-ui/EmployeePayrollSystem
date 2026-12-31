package payroll.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Writes rows to a CSV file that opens in Excel or Google Sheets.
 */
public final class CsvWriter {

    private CsvWriter() {
        // Only static methods: no objects of this class.
    }

    /** Writes the header row and then every data row. */
    public static void write(File file, String[] header, List<String[]> rows) throws IOException {
        try (OutputStream out = Files.newOutputStream(file.toPath());
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            // The byte-order mark tells Excel the file is UTF-8, so names like "Peñaflor" show correctly.
            writer.write('\uFEFF');
            writeRow(writer, header);
            for (String[] row : rows) {
                writeRow(writer, row);
            }
        }
    }

    private static void writeRow(BufferedWriter writer, String[] cells) throws IOException {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                writer.write(',');
            }
            writer.write(quote(cells[i]));
        }
        writer.write("\r\n");
    }

    /** Puts quotes around a cell that has a comma, quote or line break, and doubles any quotes inside. */
    static String quote(String cell) {
        String value = cell == null ? "" : cell;
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
