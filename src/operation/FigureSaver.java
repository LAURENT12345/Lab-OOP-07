package operation;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.zip.CRC32;
import java.util.zip.DeflaterOutputStream;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.Chart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

/**
 * Draws JavaFX charts and saves them as PNG files in data/figure. The PNG file
 * is written by hand so that only the permitted libraries are needed.
 */
final class FigureSaver {
    private static final String FOLDER = "data/figure";
    private static final int WIDTH = 1000;
    private static final int HEIGHT = 650;
    private static boolean started;

    private FigureSaver() {
    }

    /**
     * Creates a bar chart with one series.
     *
     * @param title      chart title
     * @param xLabel     label of the horizontal axis
     * @param yLabel     label of the vertical axis
     * @param series     the values to draw, in display order
     * @return the chart
     */
    static BarChart<String, Number> barChart(String title, String xLabel,
            String yLabel, XYChart.Series<String, Number> series) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);
        xAxis.setAnimated(false);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.getData().add(series);
        return chart;
    }

    /**
     * Draws a chart on the JavaFX thread and saves it as a PNG file.
     *
     * @param maker    creates the chart
     * @param fileName name of the file inside data/figure
     * @throws UncheckedIOException if the figure cannot be created or saved
     */
    static void save(Supplier<Chart> maker, String fileName) {
        startToolkit();
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Exception> failure = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                Chart chart = maker.get();
                chart.setAnimated(false);
                Scene scene = new Scene(chart, WIDTH, HEIGHT);
                writePng(scene.snapshot(null), new File(FOLDER, fileName));
            } catch (IOException | RuntimeException e) {
                failure.set(e);
            } finally {
                done.countDown();
            }
        });
        try {
            done.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            failure.set(e);
        }
        if (failure.get() != null) {
            throw new UncheckedIOException("Cannot create the figure " + fileName,
                    new IOException(failure.get()));
        }
    }

    /** Starts JavaFX the first time a figure is needed. */
    private static void startToolkit() {
        if (!started) {
            Platform.startup(() -> { });
            // Keep JavaFX running between figures although no window is open.
            Platform.setImplicitExit(false);
            started = true;
        }
    }

    /** Writes an image as an 8-bit RGBA PNG file. */
    private static void writePng(WritableImage image, File file)
            throws IOException {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();

        ByteArrayOutputStream header = new ByteArrayOutputStream();
        DataOutputStream headerData = new DataOutputStream(header);
        headerData.writeInt(width);
        headerData.writeInt(height);
        // Bit depth 8, colour type RGBA, default compression, filter, no interlace.
        headerData.write(new byte[] {8, 6, 0, 0, 0});

        ByteArrayOutputStream pixels = new ByteArrayOutputStream();
        PixelReader reader = image.getPixelReader();
        try (DeflaterOutputStream compressed = new DeflaterOutputStream(pixels)) {
            byte[] row = new byte[1 + width * 4];
            for (int y = 0; y < height; y++) {
                // row[0] stays 0, which means the row is not filtered.
                for (int x = 0; x < width; x++) {
                    int argb = reader.getArgb(x, y);
                    int start = 1 + x * 4;
                    row[start] = (byte) (argb >> 16);
                    row[start + 1] = (byte) (argb >> 8);
                    row[start + 2] = (byte) argb;
                    row[start + 3] = (byte) (argb >>> 24);
                }
                compressed.write(row);
            }
        }

        file.getParentFile().mkdirs();
        try (DataOutputStream output =
                new DataOutputStream(new FileOutputStream(file))) {
            output.write(new byte[] {(byte) 137, 80, 78, 71, 13, 10, 26, 10});
            writeChunk(output, "IHDR", header.toByteArray());
            writeChunk(output, "IDAT", pixels.toByteArray());
            writeChunk(output, "IEND", new byte[0]);
        }
    }

    /** Writes one PNG chunk: length, type, data and checksum. */
    private static void writeChunk(DataOutputStream output, String type,
                                   byte[] data) throws IOException {
        byte[] typeBytes = type.getBytes("US-ASCII");
        CRC32 checksum = new CRC32();
        checksum.update(typeBytes);
        checksum.update(data);
        output.writeInt(data.length);
        output.write(typeBytes);
        output.write(data);
        output.writeInt((int) checksum.getValue());
    }
}
