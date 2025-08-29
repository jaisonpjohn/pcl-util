package com.pclutil.converter;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.nio.file.Path;

class PDFToPCLConverterTest {

    private PDFToPCLConverter converter;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        converter = new PDFToPCLConverter();
    }

    @Test
    void testConvertSimplePDFToPCL() throws IOException {
        // Create a simple PDF file
        File pdfFile = tempDir.resolve("test.pdf").toFile();
        createSimplePDF(pdfFile, "Hello World");

        File pclFile = tempDir.resolve("test.pcl").toFile();

        // Convert
        converter.convert(pdfFile, pclFile);

        // Verify PCL was created
        assertTrue(pclFile.exists());
        assertTrue(pclFile.length() > 0);

        // Read and verify PCL content
        String pclContent = readFileContent(pclFile);
        assertTrue(pclContent.contains("Hello World"));
    }

    @Test
    void testConvertMultiPagePDFToPCL() throws IOException {
        // Create a multi-page PDF
        File pdfFile = tempDir.resolve("multipage.pdf").toFile();
        createMultiPagePDF(pdfFile);

        File pclFile = tempDir.resolve("multipage.pcl").toFile();

        // Convert
        converter.convert(pdfFile, pclFile);

        // Verify PCL was created
        assertTrue(pclFile.exists());
        assertTrue(pclFile.length() > 0);

        // Read and verify PCL content
        String pclContent = readFileContent(pclFile);
        assertTrue(pclContent.contains("Page 1"));
        assertTrue(pclContent.contains("Page 2"));
        
        // Should contain form feed characters between pages
        assertTrue(pclContent.contains("\f"));
    }

    @Test
    void testConvertStreamToPCL() throws IOException {
        File pdfFile = tempDir.resolve("stream.pdf").toFile();
        createSimplePDF(pdfFile, "Stream test");

        try (FileInputStream pdfStream = new FileInputStream(pdfFile)) {
            File pclFile = tempDir.resolve("stream.pcl").toFile();

            // Convert
            converter.convert(pdfStream, pclFile);

            // Verify PCL was created
            assertTrue(pclFile.exists());
            assertTrue(pclFile.length() > 0);
        }
    }

    @Test
    void testConvertToOutputStream() throws IOException {
        File pdfFile = tempDir.resolve("test.pdf").toFile();
        createSimplePDF(pdfFile, "Output stream test");

        ByteArrayOutputStream pclStream = new ByteArrayOutputStream();

        // Convert
        converter.convert(pdfFile, pclStream);

        // Verify PCL data was generated
        assertTrue(pclStream.size() > 0);
        
        String pclContent = pclStream.toString();
        assertTrue(pclContent.contains("Output stream test"));
    }

    @Test
    void testConvertNonexistentFile() {
        File nonexistentFile = new File("nonexistent.pdf");
        File outputFile = tempDir.resolve("output.pcl").toFile();

        assertThrows(IOException.class, () -> {
            converter.convert(nonexistentFile, outputFile);
        });
    }

    @Test
    void testConvertEmptyPDF() throws IOException {
        // Create an empty PDF
        File pdfFile = tempDir.resolve("empty.pdf").toFile();
        try (PDDocument document = new PDDocument()) {
            document.save(pdfFile);
        }

        File pclFile = tempDir.resolve("empty.pcl").toFile();

        // Convert
        converter.convert(pdfFile, pclFile);

        // Verify PCL was created
        assertTrue(pclFile.exists());
    }

    private void createSimplePDF(File pdfFile, String text) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(PDType1Font.COURIER, 12);
                contentStream.newLineAtOffset(100, 700);
                contentStream.showText(text);
                contentStream.endText();
            }

            document.save(pdfFile);
        }
    }

    private void createMultiPagePDF(File pdfFile) throws IOException {
        try (PDDocument document = new PDDocument()) {
            // Page 1
            PDPage page1 = new PDPage();
            document.addPage(page1);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page1)) {
                contentStream.beginText();
                contentStream.setFont(PDType1Font.COURIER, 12);
                contentStream.newLineAtOffset(100, 700);
                contentStream.showText("Page 1 content");
                contentStream.endText();
            }

            // Page 2
            PDPage page2 = new PDPage();
            document.addPage(page2);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page2)) {
                contentStream.beginText();
                contentStream.setFont(PDType1Font.COURIER, 12);
                contentStream.newLineAtOffset(100, 700);
                contentStream.showText("Page 2 content");
                contentStream.endText();
            }

            document.save(pdfFile);
        }
    }

    private String readFileContent(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            int ch;
            while ((ch = reader.read()) != -1) {
                content.append((char) ch);
            }
        }
        return content.toString();
    }
}