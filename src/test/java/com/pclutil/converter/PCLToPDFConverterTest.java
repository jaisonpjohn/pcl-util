package com.pclutil.converter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.nio.file.Path;

class PCLToPDFConverterTest {

    private PCLToPDFConverter converter;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        converter = new PCLToPDFConverter();
    }

    @Test
    void testConvertSimplePCLToPDF() throws IOException {
        // Create a simple PCL file
        File pclFile = tempDir.resolve("test.pcl").toFile();
        try (FileWriter writer = new FileWriter(pclFile)) {
            writer.write("\u001bE");  // Reset
            writer.write("Hello World");
            writer.write("\f");  // Form feed
        }

        File pdfFile = tempDir.resolve("test.pdf").toFile();

        // Convert
        converter.convert(pclFile, pdfFile);

        // Verify PDF was created
        assertTrue(pdfFile.exists());
        assertTrue(pdfFile.length() > 0);
    }

    @Test
    void testConvertComplexPCLToPDF() throws IOException {
        // Create a more complex PCL file
        File pclFile = tempDir.resolve("complex.pcl").toFile();
        try (FileWriter writer = new FileWriter(pclFile)) {
            writer.write("\u001bE");  // Reset
            writer.write("\u001b&l0O");  // Orientation
            writer.write("\u001b*p100X");  // X position
            writer.write("\u001b*p200Y");  // Y position
            writer.write("Line 1\r\n");
            writer.write("Line 2\r\n");
            writer.write("\f");  // Form feed
            writer.write("Page 2 content");
            writer.write("\f");
        }

        File pdfFile = tempDir.resolve("complex.pdf").toFile();

        // Convert
        converter.convert(pclFile, pdfFile);

        // Verify PDF was created
        assertTrue(pdfFile.exists());
        assertTrue(pdfFile.length() > 0);
    }

    @Test
    void testConvertStreamToPDF() throws IOException {
        String pclContent = "\u001bEHello from stream\f";
        InputStream pclStream = new ByteArrayInputStream(pclContent.getBytes());
        
        File pdfFile = tempDir.resolve("stream.pdf").toFile();

        // Convert
        converter.convert(pclStream, pdfFile);

        // Verify PDF was created
        assertTrue(pdfFile.exists());
        assertTrue(pdfFile.length() > 0);
    }

    @Test
    void testConvertToOutputStream() throws IOException {
        File pclFile = tempDir.resolve("test.pcl").toFile();
        try (FileWriter writer = new FileWriter(pclFile)) {
            writer.write("\u001bETest content\f");
        }

        ByteArrayOutputStream pdfStream = new ByteArrayOutputStream();

        // Convert
        converter.convert(pclFile, pdfStream);

        // Verify PDF data was generated
        assertTrue(pdfStream.size() > 0);
        
        // PDF files should start with %PDF
        byte[] pdfData = pdfStream.toByteArray();
        String header = new String(pdfData, 0, Math.min(4, pdfData.length));
        assertEquals("%PDF", header);
    }

    @Test
    void testConvertNonexistentFile() {
        File nonexistentFile = new File("nonexistent.pcl");
        File outputFile = tempDir.resolve("output.pdf").toFile();

        assertThrows(FileNotFoundException.class, () -> {
            converter.convert(nonexistentFile, outputFile);
        });
    }

    @Test
    void testConvertEmptyPCL() throws IOException {
        File pclFile = tempDir.resolve("empty.pcl").toFile();
        pclFile.createNewFile();  // Create empty file

        File pdfFile = tempDir.resolve("empty.pdf").toFile();

        // Convert
        converter.convert(pclFile, pdfFile);

        // Verify PDF was created (even if empty input)
        assertTrue(pdfFile.exists());
    }
}