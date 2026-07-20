package com.smartta.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Owner: Member 5. Verifies the RFC&nbsp;4180 row API and the defensive
 * guarantees stated in {@link CsvFileManager}.
 */
class CsvFileManagerTest {

    private final CsvFileManager mgr = CsvFileManager.getInstance();

    // ---- parseRow / encodeRow round-trip ---------------------------------

    @Test
    void parsesPlainRow() {
        List<String> row = CsvFileManager.parseRow("a,b,c");
        assertEquals(Arrays.asList("a", "b", "c"), row);
    }

    @Test
    void preservesEmptyTrailingFields() {
        // 5-column row with the last two empty
        List<String> row = CsvFileManager.parseRow("TA001,Alice,ta123,,");
        assertEquals(5, row.size());
        assertEquals("", row.get(3));
        assertEquals("", row.get(4));
    }

    @Test
    void parsesQuotedFieldWithComma() {
        List<String> row = CsvFileManager.parseRow("\"hello, world\",x");
        assertEquals(Arrays.asList("hello, world", "x"), row);
    }

    @Test
    void parsesEscapedDoubleQuote() {
        List<String> row = CsvFileManager.parseRow("\"she said \"\"hi\"\"\",ok");
        assertEquals(Arrays.asList("she said \"hi\"", "ok"), row);
    }

    @Test
    void roundTripEncodeDecodePreservesSpecialChars() {
        List<String> original = Arrays.asList(
                "id,with,commas",
                "quote\"inside",
                "plain",
                "");
        String encoded = CsvFileManager.encodeRow(original);
        assertEquals(original, CsvFileManager.parseRow(encoded));
    }

    @Test
    void unterminatedQuoteThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> CsvFileManager.parseRow("\"oops"));
    }

    // ---- file I/O & defensive read --------------------------------------

    @Test
    void missingFileReadsAsEmpty(@TempDir Path tmp) throws IOException {
        Path missing = tmp.resolve("nope.csv");
        assertTrue(mgr.readFile(missing.toString()).isEmpty());
        assertTrue(mgr.readRows(missing.toString()).isEmpty());
    }

    @Test
    void writeThenReadRowsRoundTrip(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("round.csv");
        List<List<String>> rows = Arrays.asList(
                Arrays.asList("J001", "Soft, Eng", "Java;OOP", "8"),
                Arrays.asList("J002", "Web Dev", "HTML;CSS", "6"));
        mgr.writeRows(file.toString(), rows);
        List<List<String>> read = mgr.readRows(file.toString());
        assertEquals(rows, read);
    }

    @Test
    void malformedRowIsSkippedNotThrown(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("bad.csv");
        // line 2 has an unterminated quote — parser must skip it, keep the rest
        Files.write(file, Arrays.asList(
                "good,row,one",
                "\"oops,no,close",
                "good,row,three"
        ));
        List<List<String>> rows = mgr.readRows(file.toString());
        assertEquals(2, rows.size());
        assertEquals("one", rows.get(0).get(2));
        assertEquals("three", rows.get(1).get(2));
    }

    @Test
    void blankLinesAreSkipped(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("blanks.csv");
        Files.writeString(file, "a,b\n\n   \nc,d\n");
        assertEquals(2, mgr.readFile(file.toString()).size());
    }

    @Test
    void utf8BomIsStrippedFromFirstLine(@TempDir Path tmp) throws IOException {
        Path file = tmp.resolve("bom.csv");
        Files.writeString(file, "\uFEFFTA001,Alice");
        List<List<String>> rows = mgr.readRows(file.toString());
        assertEquals("TA001", rows.get(0).get(0)); // BOM stripped
    }

    @Test
    void writeAutoCreatesParentDirectory(@TempDir Path tmp) throws IOException {
        Path nested = tmp.resolve("sub/dir/leaf.csv");
        assertFalse(Files.exists(nested.getParent()));
        mgr.writeFile(nested.toString(), List.of("a,b"));
        assertTrue(Files.isRegularFile(nested));
    }

    // ---- concurrency -----------------------------------------------------

    @Test
    void concurrentReadsAndWritesDoNotCorrupt(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("concurrent.csv");
        mgr.writeFile(file.toString(), List.of("seed,row"));
        int threads = 8;
        int iterations = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            final int tid = t;
            pool.submit(() -> {
                try {
                    start.await();
                    for (int i = 0; i < iterations; i++) {
                        if ((tid + i) % 2 == 0) {
                            mgr.writeFile(file.toString(),
                                    List.of("t" + tid + ",i" + i));
                        } else {
                            mgr.readFile(file.toString());
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS), "tasks did not finish in time");
        pool.shutdownNow();
        // The file always contains exactly one valid row written by some thread
        List<String> finalLines = mgr.readFile(file.toString());
        assertEquals(1, finalLines.size());
        assertTrue(finalLines.get(0).matches("t\\d+,i\\d+"));
    }
}
