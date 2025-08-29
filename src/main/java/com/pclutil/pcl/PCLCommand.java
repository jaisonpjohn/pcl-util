package com.pclutil.pcl;

import java.util.Objects;

public class PCLCommand {
    private final String prefix;
    private final char parameterCharacter;
    private final String value;
    private final char terminator;
    private final CommandType type;

    public enum CommandType {
        ESCAPE_SEQUENCE,
        CONTROL_CODE,
        PRINTABLE_DATA
    }

    public PCLCommand(String prefix, char parameterCharacter, String value, char terminator, CommandType type) {
        this.prefix = prefix;
        this.parameterCharacter = parameterCharacter;
        this.value = value;
        this.terminator = terminator;
        this.type = type;
    }

    public String getPrefix() {
        return prefix;
    }

    public char getParameterCharacter() {
        return parameterCharacter;
    }

    public String getValue() {
        return value;
    }

    public char getTerminator() {
        return terminator;
    }

    public CommandType getType() {
        return type;
    }

    public boolean isEscapeSequence() {
        return type == CommandType.ESCAPE_SEQUENCE;
    }

    public boolean isControlCode() {
        return type == CommandType.CONTROL_CODE;
    }

    public boolean isPrintableData() {
        return type == CommandType.PRINTABLE_DATA;
    }

    public String getFullCommand() {
        if (type == CommandType.PRINTABLE_DATA) {
            return value;
        }
        StringBuilder sb = new StringBuilder();
        if (prefix != null) {
            sb.append(prefix);
        }
        if (parameterCharacter != 0) {
            sb.append(parameterCharacter);
        }
        if (value != null) {
            sb.append(value);
        }
        if (terminator != 0) {
            sb.append(terminator);
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PCLCommand that = (PCLCommand) o;
        return parameterCharacter == that.parameterCharacter &&
                terminator == that.terminator &&
                Objects.equals(prefix, that.prefix) &&
                Objects.equals(value, that.value) &&
                type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(prefix, parameterCharacter, value, terminator, type);
    }

    @Override
    public String toString() {
        return "PCLCommand{" +
                "prefix='" + prefix + '\'' +
                ", parameterCharacter=" + parameterCharacter +
                ", value='" + value + '\'' +
                ", terminator=" + terminator +
                ", type=" + type +
                '}';
    }
}