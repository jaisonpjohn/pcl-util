package com.pclutil.pcl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PCLParser {
    private static final Logger logger = LoggerFactory.getLogger(PCLParser.class);
    
    private static final char ESC = 0x1B;
    private static final String TWO_CHAR_PREFIX = "E&";
    private static final String PARAM_PREFIX = "E*";
    
    private final InputStream input;
    private int position = 0;

    public PCLParser(InputStream input) {
        this.input = input.markSupported() ? input : new BufferedInputStream(input);
    }

    public PCLParser(File file) throws FileNotFoundException {
        this(new FileInputStream(file));
    }

    public List<PCLCommand> parseAll() throws IOException {
        List<PCLCommand> commands = new ArrayList<>();
        PCLCommand command;
        
        while ((command = parseNext()) != null) {
            commands.add(command);
        }
        
        return commands;
    }

    public PCLCommand parseNext() throws IOException {
        int b = input.read();
        if (b == -1) {
            return null;
        }
        
        position++;
        char ch = (char) b;
        
        if (ch == ESC) {
            return parseEscapeSequence();
        } else if (isControlCode(ch)) {
            return new PCLCommand(null, (char) 0, String.valueOf(ch), (char) 0, PCLCommand.CommandType.CONTROL_CODE);
        } else {
            return parsePrintableData(ch);
        }
    }

    private PCLCommand parseEscapeSequence() throws IOException {
        int b = input.read();
        if (b == -1) {
            throw new IOException("Unexpected end of stream after ESC");
        }
        
        position++;
        char paramChar = (char) b;
        
        StringBuilder value = new StringBuilder();
        char terminator = 0;
        
        while (true) {
            b = input.read();
            if (b == -1) {
                break;
            }
            
            position++;
            char ch = (char) b;
            
            if (isTerminator(ch)) {
                terminator = ch;
                break;
            } else if (isParameterCharacter(ch) || Character.isDigit(ch) || ch == '.' || ch == '-' || ch == '+' || ch == '*' || ch == '&') {
                value.append(ch);
            } else {
                throw new IOException("Invalid character in escape sequence: " + ch + " at position " + position);
            }
        }
        
        String prefix = ESC + String.valueOf(paramChar);
        return new PCLCommand(prefix, paramChar, value.toString(), terminator, PCLCommand.CommandType.ESCAPE_SEQUENCE);
    }

    private PCLCommand parsePrintableData(char firstChar) throws IOException {
        StringBuilder data = new StringBuilder();
        data.append(firstChar);
        
        if (input instanceof BufferedInputStream || input.markSupported()) {
            input.mark(1);
            int b;
            while ((b = input.read()) != -1) {
                position++;
                char ch = (char) b;
                
                if (ch == ESC || isControlCode(ch)) {
                    input.reset();
                    position--;
                    break;
                }
                
                data.append(ch);
                input.mark(1);
            }
        } else {
            // Fallback for streams that don't support mark/reset
            // Just return the first character
        }
        
        return new PCLCommand(null, (char) 0, data.toString(), (char) 0, PCLCommand.CommandType.PRINTABLE_DATA);
    }

    private boolean isControlCode(char ch) {
        return ch >= 0x00 && ch <= 0x1F && ch != ESC;
    }

    private boolean isParameterCharacter(char ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }

    private boolean isTerminator(char ch) {
        return (ch >= '@' && ch <= '_') || (ch >= '`' && ch <= '~');
    }

    public void close() throws IOException {
        input.close();
    }

    public int getPosition() {
        return position;
    }
}