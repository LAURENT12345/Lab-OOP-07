package operation;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Helper for reading the text files used as the database.
 */
final class DataFile {
    static final String USERS = "data/users.txt";

    private DataFile() {
    }

    /**
     * Reads all non-blank lines of a UTF-8 file.
     *
     * @param path relative path of the file
     * @return the lines, or an empty list if the file does not exist
     * @throws UncheckedIOException if the file cannot be read
     */
    static List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line = reader.readLine();
            while (line != null) {
                if (!line.isBlank()) {
                    lines.add(line.trim());
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + path, e);
        }
        return lines;
    }

    /**
     * Extracts the value of a key from one JSON-like line.
     *
     * @param line the line to search
     * @param key  the key name
     * @return the value, or an empty string if the key is missing
     */
    static String getValue(String line, String key) {
        // The value ends at a quote followed by the next key or the closing brace.
        Pattern pattern = Pattern.compile(
                "\"" + key + "\":\"(.*?)\"(?=, \"|\\}$)");
        Matcher matcher = pattern.matcher(line);
        return matcher.find() ? matcher.group(1) : "";
    }
}