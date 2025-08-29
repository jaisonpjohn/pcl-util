# Test Files

This directory contains sample files for testing the PCL-PDF converter.

## Files

- `sample.pcl` - A basic PCL file with text and positioning commands
- Generated PDF files will be created here during testing

## Usage

Use these files to test the converter:

```bash
# Convert PCL to PDF
java -jar target/pcl-pdf-converter-1.0.0.jar -m pcl2pdf -i test-files/sample.pcl -o test-files/output.pdf

# Convert PDF back to PCL  
java -jar target/pcl-pdf-converter-1.0.0.jar -m pdf2pcl -i test-files/output.pdf -o test-files/output.pcl
```