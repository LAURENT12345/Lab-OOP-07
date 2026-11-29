package operation;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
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
    static final String TIME_PATTERN = "dd-MM-yyyy_HH:mm:ss";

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
     * Replaces the content of a file with the given lines, in UTF-8.
     * Missing folders are created.
     *
     * @param path  relative path of the file
     * @param lines the lines to write
     * @throws UncheckedIOException if the file cannot be written
     */
    static void writeLines(String path, List<String> lines) {
        File file = new File(path);
        File folder = file.getParentFile();
        if (folder != null) {
            folder.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + path, e);
        }
    }

    /**
     * Extracts the value of a key from one JSON-like line.
     *
     * @param line the line to search
     * @param key  the key name
     * @return the value, or an empty string if the key is missing
     */
    static String getValue(String line, String key) {
        // Group 1 is a quoted value, which ends at a quote followed by the next
        // key or the closing brace. Group 2 is an unquoted number.
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*"
                + "(?:\"(.*?)\"(?=\\s*,\\s*\"|\\s*\\}$)|([^\",}\\s]+))");
        Matcher matcher = pattern.matcher(line);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
    }
}