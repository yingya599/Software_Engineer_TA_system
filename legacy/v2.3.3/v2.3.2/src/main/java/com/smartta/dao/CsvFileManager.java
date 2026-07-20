package com.smartta.dao;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton class for managing CSV file operations in a thread-safe manner.
 * Uses file locking to prevent concurrent access corruption.
 */
public class CsvFileManager {
    private static CsvFileManager instance;

    private CsvFileManager() {
    }

    public static synchronized CsvFileManager getInstance() {
        if (instance == null) {
            instance = new CsvFileManager();
        }
        return instance;
    }

    /**
     * Reads all lines from a CSV file with file locking.
     * @param filePath The path to the CSV file
     * @return A list of lines from the file
     * @throws IOException If an I/O error occurs
     */
    public synchronized List<String> readFile(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            file.createNewFile();
            return lines;
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "r");
             FileChannel channel = raf.getChannel();
             FileLock lock = channel.lock(0, Long.MAX_VALUE, true)) {
            // Shared lock acquired for reading
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(raf.getFD())));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    /**
     * Writes lines to a CSV file with exclusive file locking.
     * @param filePath The path to the CSV file
     * @param lines The lines to write
     * @throws IOException If an I/O error occurs
     */
    public synchronized void writeFile(String filePath, List<String> lines) throws IOException {
        File file = new File(filePath);
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw");
             FileChannel channel = raf.getChannel();
             FileLock lock = channel.lock()) {
            // Exclusive lock acquired for writing
            raf.setLength(0); // Truncate file
            for (String line : lines) {
                raf.writeBytes(line);
                raf.writeBytes(System.lineSeparator());
            }
        }
    }

    /**
     * Appends a line to a CSV file with exclusive file locking.
     * @param filePath The path to the CSV file
     * @param line The line to append
     * @throws IOException If an I/O error occurs
     */
    public synchronized void appendLine(String filePath, String line) throws IOException {
        File file = new File(filePath);
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw");
             FileChannel channel = raf.getChannel();
             FileLock lock = channel.lock()) {
            raf.seek(raf.length());
            raf.writeBytes(line);
            raf.writeBytes(System.lineSeparator());
        }
    }
}
