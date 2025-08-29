package com.pclutil;

import com.pclutil.converter.PCLToPDFConverter;
import com.pclutil.converter.PDFToPCLConverter;
import org.apache.commons.cli.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

public class PCLConverter {
    private static final Logger logger = LoggerFactory.getLogger(PCLConverter.class);

    private static final String VERSION = "1.0.0";

    public static void main(String[] args) {
        Options options = createOptions();
        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();

        try {
            CommandLine cmd = parser.parse(options, args);

            if (cmd.hasOption("help")) {
                printHelp(formatter, options);
                return;
            }

            if (cmd.hasOption("version")) {
                System.out.println("PCL-PDF Converter version " + VERSION);
                return;
            }

            String mode = cmd.getOptionValue("mode");
            String input = cmd.getOptionValue("input");
            String output = cmd.getOptionValue("output");

            if (mode == null || input == null || output == null) {
                System.err.println("Error: Missing required arguments");
                printHelp(formatter, options);
                System.exit(1);
            }

            File inputFile = new File(input);
            File outputFile = new File(output);

            if (!inputFile.exists()) {
                System.err.println("Error: Input file does not exist: " + inputFile.getAbsolutePath());
                System.exit(1);
            }

            switch (mode.toLowerCase()) {
                case "pcl2pdf":
                case "pcltopdf":
                    convertPCLToPDF(inputFile, outputFile);
                    break;
                case "pdf2pcl":
                case "pdftopcl":
                    convertPDFToPCL(inputFile, outputFile);
                    break;
                default:
                    System.err.println("Error: Invalid mode. Use 'pcl2pdf' or 'pdf2pcl'");
                    printHelp(formatter, options);
                    System.exit(1);
            }

        } catch (ParseException e) {
            System.err.println("Error parsing command line: " + e.getMessage());
            printHelp(formatter, options);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error during conversion: " + e.getMessage());
            logger.error("Conversion failed", e);
            System.exit(1);
        }
    }

    private static Options createOptions() {
        Options options = new Options();

        Option modeOption = Option.builder("m")
                .longOpt("mode")
                .hasArg()
                .argName("MODE")
                .desc("Conversion mode: 'pcl2pdf' or 'pdf2pcl'")
                .required()
                .build();

        Option inputOption = Option.builder("i")
                .longOpt("input")
                .hasArg()
                .argName("FILE")
                .desc("Input file path")
                .required()
                .build();

        Option outputOption = Option.builder("o")
                .longOpt("output")
                .hasArg()
                .argName("FILE")
                .desc("Output file path")
                .required()
                .build();

        Option helpOption = Option.builder("h")
                .longOpt("help")
                .desc("Show this help message")
                .build();

        Option versionOption = Option.builder("v")
                .longOpt("version")
                .desc("Show version information")
                .build();

        options.addOption(modeOption);
        options.addOption(inputOption);
        options.addOption(outputOption);
        options.addOption(helpOption);
        options.addOption(versionOption);

        return options;
    }

    private static void printHelp(HelpFormatter formatter, Options options) {
        formatter.printHelp("pcl-converter", 
                "Java-based PCL to PDF and PDF to PCL converter", 
                options,
                "\nExamples:\n" +
                "  Convert PCL to PDF: pcl-converter -m pcl2pdf -i input.pcl -o output.pdf\n" +
                "  Convert PDF to PCL: pcl-converter -m pdf2pcl -i input.pdf -o output.pcl\n\n" +
                "This tool is for PCL/PDF conversion.\n",
                true);
    }

    private static void convertPCLToPDF(File inputFile, File outputFile) throws IOException {
        System.out.println("Converting PCL to PDF...");
        System.out.println("Input:  " + inputFile.getAbsolutePath());
        System.out.println("Output: " + outputFile.getAbsolutePath());

        PCLToPDFConverter converter = new PCLToPDFConverter();
        long startTime = System.currentTimeMillis();
        
        converter.convert(inputFile, outputFile);
        
        long endTime = System.currentTimeMillis();
        System.out.printf("Conversion completed successfully in %d ms%n", endTime - startTime);
        System.out.println("Output file size: " + outputFile.length() + " bytes");
    }

    private static void convertPDFToPCL(File inputFile, File outputFile) throws IOException {
        System.out.println("Converting PDF to PCL...");
        System.out.println("Input:  " + inputFile.getAbsolutePath());
        System.out.println("Output: " + outputFile.getAbsolutePath());

        PDFToPCLConverter converter = new PDFToPCLConverter();
        long startTime = System.currentTimeMillis();
        
        converter.convert(inputFile, outputFile);
        
        long endTime = System.currentTimeMillis();
        System.out.printf("Conversion completed successfully in %d ms%n", endTime - startTime);
        System.out.println("Output file size: " + outputFile.length() + " bytes");
    }
}