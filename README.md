# PCL-PDF Converter

A Java-based PCL to PDF and PDF to PCL converter. This tool provides bidirectional conversion between PCL (Printer Command Language) and PDF formats.

## Features

- **PCL to PDF Conversion**: Convert PCL files to PDF format
- **PDF to PCL Conversion**: Convert PDF files back to PCL format
- **Command-line Interface**: Easy-to-use CLI with comprehensive options
- **Cross-platform**: Pure Java implementation works on Windows, macOS, and Linux
- **Comprehensive PCL Support**: Handles text, positioning, graphics commands, and page formatting
- **High-quality PDF Output**: Uses Apache PDFBox for reliable PDF generation

## Requirements

- Java 11 or higher
- Maven 3.6+ (for building)

## Building

```bash
mvn clean package
```

This creates a shaded JAR file in the `target/` directory: `pcl-pdf-converter-1.0.0.jar`

## Usage

### Command Line Interface

```bash
java -jar pcl-pdf-converter-1.0.0.jar [OPTIONS]
```

#### Options

- `-m, --mode <MODE>`: Conversion mode ('pcl2pdf' or 'pdf2pcl') [REQUIRED]
- `-i, --input <FILE>`: Input file path [REQUIRED]
- `-o, --output <FILE>`: Output file path [REQUIRED]
- `-h, --help`: Show help message
- `-v, --version`: Show version information

#### Examples

**Convert PCL to PDF:**
```bash
java -jar pcl-pdf-converter-1.0.0.jar -m pcl2pdf -i document.pcl -o document.pdf
```

**Convert PDF to PCL:**
```bash
java -jar pcl-pdf-converter-1.0.0.jar -m pdf2pcl -i document.pdf -o document.pcl
```

### Programmatic Usage

#### PCL to PDF Conversion

```java
import com.pclutil.converter.PCLToPDFConverter;
import java.io.File;

PCLToPDFConverter converter = new PCLToPDFConverter();
File pclFile = new File("input.pcl");
File pdfFile = new File("output.pdf");
converter.convert(pclFile, pdfFile);
```

#### PDF to PCL Conversion

```java
import com.pclutil.converter.PDFToPCLConverter;
import java.io.File;

PDFToPCLConverter converter = new PDFToPCLConverter();
File pdfFile = new File("input.pdf");
File pclFile = new File("output.pcl");
converter.convert(pdfFile, pclFile);
```

## Supported PCL Commands

### Basic Commands
- `ESC E` - Reset printer
- `ESC &l<n>O` - Page orientation (0=portrait, 1=landscape)
- `ESC &l<n>A` - Page size selection
- `ESC *p<n>X` - Horizontal cursor positioning
- `ESC *p<n>Y` - Vertical cursor positioning

### Control Codes
- `FF` (Form Feed) - New page
- `CR` (Carriage Return) - Return to left margin
- `LF` (Line Feed) - Move to next line
- `TAB` - Horizontal tab

### Text and Graphics
- Printable ASCII text
- Basic font selection commands
- Simple graphics commands

## Architecture

The converter consists of several key components:

### PCL Processing
- **PCLParser**: Parses PCL commands and control codes
- **PCLInterpreter**: Interprets PCL commands and builds document model
- **PCLDocument**: Internal representation of PCL content

### PDF Processing
- **PDFGenerator**: Generates PDF from PCL document model using Apache PDFBox
- **PDFParser**: Extracts text and structure from PDF files

### Converters
- **PCLToPDFConverter**: Main converter for PCL → PDF
- **PDFToPCLConverter**: Main converter for PDF → PCL

## Testing

Run the test suite:

```bash
mvn test
```

Test files are located in the `test-files/` directory and include sample PCL files for testing conversion functionality.

## Limitations

### Current Limitations
- Limited graphics support (basic shapes only)
- Font mapping is simplified (maps to standard PDF fonts)
- Some advanced PCL features not yet implemented
- Image handling is basic

### Future Enhancements
- Enhanced graphics support
- Better font handling and embedding
- Advanced PCL macro support
- Image processing improvements
- Performance optimizations

## Dependencies

- **Apache PDFBox 2.0.29**: PDF manipulation and generation
- **Commons CLI 1.5.0**: Command line argument parsing
- **SLF4J 1.7.36**: Logging facade
- **Logback 1.2.12**: Logging implementation
- **JUnit 5.9.2**: Testing framework


## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Ensure all tests pass
5. Submit a pull request

## Support

For issues and questions:
1. Check the existing documentation
2. Review test cases for usage examples
3. File an issue with detailed reproduction steps