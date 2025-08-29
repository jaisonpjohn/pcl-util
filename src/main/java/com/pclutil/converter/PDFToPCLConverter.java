package com.pclutil.converter;

import com.pclutil.pcl.PCLDocument;
import com.pclutil.pdf.PDFParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public class PDFToPCLConverter {
    private static final Logger logger = LoggerFactory.getLogger(PDFToPCLConverter.class);

    public void convert(File pdfFile, File pclFile) throws IOException {
        logger.info("Converting PDF file {} to PCL file {}", pdfFile.getName(), pclFile.getName());
        
        try (FileOutputStream outputStream = new FileOutputStream(pclFile)) {
            convert(pdfFile, outputStream);
        }
    }

    public void convert(InputStream pdfInputStream, File pclFile) throws IOException {
        logger.info("Converting PDF stream to PCL file {}", pclFile.getName());
        
        try (FileOutputStream outputStream = new FileOutputStream(pclFile)) {
            convert(pdfInputStream, outputStream);
        }
    }

    public void convert(File pdfFile, OutputStream pclOutputStream) throws IOException {
        logger.info("Converting PDF file {} to PCL stream", pdfFile.getName());
        
        PDFParser pdfParser = new PDFParser();
        PCLDocument pclDocument = pdfParser.parsePDF(pdfFile);
        
        generatePCLFromDocument(pclDocument, pclOutputStream);
        
        logger.info("Conversion completed successfully");
    }

    public void convert(InputStream pdfInputStream, OutputStream pclOutputStream) throws IOException {
        logger.info("Converting PDF stream to PCL stream");
        
        PDFParser pdfParser = new PDFParser();
        PCLDocument pclDocument = pdfParser.parsePDF(pdfInputStream);
        
        generatePCLFromDocument(pclDocument, pclOutputStream);
        
        logger.info("Conversion completed successfully");
    }

    private void generatePCLFromDocument(PCLDocument pclDocument, OutputStream outputStream) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream))) {
            writer.print("\u001bE");
            
            for (PCLDocument.PCLPage page : pclDocument.getPages()) {
                generatePCLForPage(page, writer);
                writer.print("\f");
            }
            
            writer.flush();
        }
    }

    private void generatePCLForPage(PCLDocument.PCLPage page, PrintWriter writer) throws IOException {
        writer.print("\u001b&l0O");
        writer.print("\u001b&l0A");
        
        writer.print("\u001b*p0X");
        writer.print("\u001b*p0Y");
        
        for (PCLDocument.PCLGraphicsElement element : page.getElements()) {
            generatePCLForElement(element, writer);
        }
        
        if (!page.getText().isEmpty()) {
            String[] lines = page.getText().split("\n");
            for (String line : lines) {
                writer.print(line);
                writer.print("\r\n");
            }
        }
    }

    private void generatePCLForElement(PCLDocument.PCLGraphicsElement element, PrintWriter writer) throws IOException {
        int x = (int) element.getPosition().getX();
        int y = (int) element.getPosition().getY();
        
        writer.printf("\u001b*p%dX", x);
        writer.printf("\u001b*p%dY", y);
        
        switch (element.getType()) {
            case TEXT:
                writer.print(element.getData());
                break;
            case LINE:
                generateLineCommand(writer);
                break;
            case RECTANGLE:
                generateRectangleCommand(writer);
                break;
            case CIRCLE:
                generateCircleCommand(writer);
                break;
            case IMAGE:
                logger.debug("Image conversion not implemented yet");
                break;
            default:
                logger.warn("Unsupported element type: {}", element.getType());
        }
    }

    private void generateLineCommand(PrintWriter writer) {
        writer.print("\u001b*c100h50V");
    }

    private void generateRectangleCommand(PrintWriter writer) {
        writer.print("\u001b*c100h50v0P");
    }

    private void generateCircleCommand(PrintWriter writer) {
        writer.print("\u001b*c50h50v1P");
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: PDFToPCLConverter <input.pdf> <output.pcl>");
            System.exit(1);
        }

        File inputFile = new File(args[0]);
        File outputFile = new File(args[1]);

        if (!inputFile.exists()) {
            System.err.println("Input file does not exist: " + inputFile.getAbsolutePath());
            System.exit(1);
        }

        PDFToPCLConverter converter = new PDFToPCLConverter();
        try {
            converter.convert(inputFile, outputFile);
            System.out.println("Conversion completed: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error during conversion: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}