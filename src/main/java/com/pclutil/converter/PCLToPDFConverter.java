package com.pclutil.converter;

import com.pclutil.pcl.PCLDocument;
import com.pclutil.pcl.PCLInterpreter;
import com.pclutil.pdf.PDFGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public class PCLToPDFConverter {
    private static final Logger logger = LoggerFactory.getLogger(PCLToPDFConverter.class);

    public void convert(File pclFile, File pdfFile) throws IOException {
        logger.info("Converting PCL file {} to PDF file {}", pclFile.getName(), pdfFile.getName());
        
        try (FileInputStream inputStream = new FileInputStream(pclFile)) {
            convert(inputStream, pdfFile);
        }
    }

    public void convert(InputStream pclInputStream, File pdfFile) throws IOException {
        logger.info("Converting PCL stream to PDF file {}", pdfFile.getName());
        
        PCLInterpreter interpreter = new PCLInterpreter();
        PCLDocument pclDocument = interpreter.interpret(pclInputStream);
        
        PDFGenerator pdfGenerator = new PDFGenerator();
        pdfGenerator.generateFromPCL(pclDocument, pdfFile);
        
        logger.info("Conversion completed successfully");
    }

    public void convert(File pclFile, OutputStream pdfOutputStream) throws IOException {
        logger.info("Converting PCL file {} to PDF stream", pclFile.getName());
        
        try (FileInputStream inputStream = new FileInputStream(pclFile)) {
            convert(inputStream, pdfOutputStream);
        }
    }

    public void convert(InputStream pclInputStream, OutputStream pdfOutputStream) throws IOException {
        logger.info("Converting PCL stream to PDF stream");
        
        PCLInterpreter interpreter = new PCLInterpreter();
        PCLDocument pclDocument = interpreter.interpret(pclInputStream);
        
        PDFGenerator pdfGenerator = new PDFGenerator();
        pdfGenerator.generateFromPCL(pclDocument, pdfOutputStream);
        
        logger.info("Conversion completed successfully");
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: PCLToPDFConverter <input.pcl> <output.pdf>");
            System.exit(1);
        }

        File inputFile = new File(args[0]);
        File outputFile = new File(args[1]);

        if (!inputFile.exists()) {
            System.err.println("Input file does not exist: " + inputFile.getAbsolutePath());
            System.exit(1);
        }

        PCLToPDFConverter converter = new PCLToPDFConverter();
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