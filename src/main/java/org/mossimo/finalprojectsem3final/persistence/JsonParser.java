package org.mossimo.finalprojectsem3final.persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A small hand-written JSON reader, so the project needs no external library
 *
 * <p>Objects become {@code LinkedHashMap}s, arrays become {@code List}s, every
 * number becomes a {@code Double}, and true, false and null map to their Java
 * equivalents. The static getters at the bottom read a field with a fallback
 * value so an old or damaged save file never crashes the game
 */
public class JsonParser {
    /** Thrown when the text is not valid JSON. The message says where it went wrong */
    public static class JsonException extends RuntimeException {
        /**
         * Creates the exception
         *
         * @param message what was wrong and at which position
         */
        public JsonException(String message) {
            super(message);
        }
    }

    private final String text;

    private int position;

    private JsonParser(String text) {
        this.text = text;
    }

    /**
     * Parses a complete JSON document
     *
     * @param json the text to read
     * @return a Map, List, String, Double, Boolean or null
     * @throws JsonException if the text is empty, malformed or has extra text at the end
     */
    public static Object parse(String json) {
        if (json == null || json.isBlank()) {
            throw new JsonException("Empty JSON document.");
        }

        JsonParser parser = new JsonParser(json);
        Object result = parser.parseValue();

        parser.skipWhitespace();
        if (parser.position < json.length()) {
            throw new JsonException("Unexpected text after the end of the document, at position "
                    + parser.position);
        }
        return result;
    }

    /**
     * Parses a document that must be a JSON object
     *
     * @param json the text to read
     * @return the object's fields in file order
     * @throws JsonException if the document is not an object
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        Object result = parse(json);
        if (!(result instanceof Map)) {
            throw new JsonException("Expected the document to be a JSON object.");
        }
        return (Map<String, Object>) result;
    }

    private Object parseValue() {
        skipWhitespace();

        if (position >= text.length()) {
            throw new JsonException("Ran out of text while expecting a value.");
        }

        char c = text.charAt(position);

        return switch (c) {
            case '{' -> readObject();
            case '[' -> readArray();
            case '"' -> readString();
            case 't', 'f' -> readBoolean();
            case 'n' -> readNull();
            default -> readNumber();
        };
    }

    private Map<String, Object> readObject() {
        Map<String, Object> object = new LinkedHashMap<>();

        expect('{');
        skipWhitespace();

        if (peek() == '}') {
            position++;
            return object;
        }

        while (true) {
            skipWhitespace();

            String key = readString();

            skipWhitespace();
            expect(':');

            object.put(key, parseValue());

            skipWhitespace();
            char next = next();

            if (next == '}') {
                return object;
            }
            if (next != ',') {
                throw new JsonException("Expected ',' or '}' at position " + (position - 1)
                        + " but found '" + next + "'.");
            }
        }
    }

    private List<Object> readArray() {
        List<Object> array = new ArrayList<>();

        expect('[');
        skipWhitespace();

        if (peek() == ']') {
            position++;
            return array;
        }

        while (true) {
            array.add(parseValue());

            skipWhitespace();
            char next = next();

            if (next == ']') {
                return array;
            }
            if (next != ',') {
                throw new JsonException("Expected ',' or ']' at position " + (position - 1)
                        + " but found '" + next + "'.");
            }
        }
    }

    private String readString() {
        expect('"');

        StringBuilder value = new StringBuilder();

        while (true) {
            if (position >= text.length()) {
                throw new JsonException("Unterminated string.");
            }

            char c = text.charAt(position++);

            if (c == '"') {
                return value.toString();
            }

            if (c != '\\') {
                value.append(c);
                continue;
            }

            char escaped = next();
            switch (escaped) {
                case '"'  -> value.append('"');
                case '\\' -> value.append('\\');
                case '/'  -> value.append('/');
                case 'n'  -> value.append('\n');
                case 'r'  -> value.append('\r');
                case 't'  -> value.append('\t');
                case 'b'  -> value.append('\b');
                case 'f'  -> value.append('\f');
                case 'u'  -> {
                    if (position + 4 > text.length()) {
                        throw new JsonException("Truncated \\u escape.");
                    }
                    String hex = text.substring(position, position + 4);
                    position += 4;
                    value.append((char) Integer.parseInt(hex, 16));
                }
                default -> throw new JsonException("Unknown escape '\\" + escaped + "'.");
            }
        }
    }

    private Double readNumber() {
        int start = position;

        if (peek() == '-' || peek() == '+') {
            position++;
        }

        while (position < text.length()) {
            char c = text.charAt(position);
            if (Character.isDigit(c) || c == '.' || c == 'e' || c == 'E' || c == '-' || c == '+') {
                position++;
            } else {
                break;
            }
        }

        String number = text.substring(start, position);

        try {
            return Double.parseDouble(number);
        } catch (NumberFormatException e) {
            throw new JsonException("'" + number + "' is not a number, at position " + start + ".");
        }
    }

    private Boolean readBoolean() {
        if (text.startsWith("true", position)) {
            position += 4;
            return Boolean.TRUE;
        }
        if (text.startsWith("false", position)) {
            position += 5;
            return Boolean.FALSE;
        }
        throw new JsonException("Expected true or false at position " + position + ".");
    }

    private Object readNull() {
        if (text.startsWith("null", position)) {
            position += 4;
            return null;
        }
        throw new JsonException("Expected null at position " + position + ".");
    }

    private void skipWhitespace() {
        while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
            position++;
        }
    }

    private char peek() {
        return position < text.length() ? text.charAt(position) : '\0';
    }

    private char next() {
        if (position >= text.length()) {
            throw new JsonException("Ran out of text.");
        }
        return text.charAt(position++);
    }

    private void expect(char expected) {
        skipWhitespace();
        char actual = next();
        if (actual != expected) {
            throw new JsonException("Expected '" + expected + "' at position "
                    + (position - 1) + " but found '" + actual + "'.");
        }
    }

    /**
      * Reads a text field
      *
     * @param object   a parsed JSON object
     * @param key      the field to read
     * @param fallback returned if the field is missing or not a string
     * @return the field's value or the fallback
     */
    public static String getString(Map<String, Object> object, String key, String fallback) {
        Object value = object.get(key);
        return (value instanceof String string) ? string : fallback;
    }

    /**
      * Reads a number field
      *
     * @param object   a parsed JSON object
     * @param key      the field to read
     * @param fallback returned if the field is missing or not a number
     * @return the field's value or the fallback
     */
    public static double getDouble(Map<String, Object> object, String key, double fallback) {
        Object value = object.get(key);
        return (value instanceof Double number) ? number : fallback;
    }

    /**
      * Reads a number field as an int
      *
     * @param object   a parsed JSON object
     * @param key      the field to read
     * @param fallback returned if the field is missing or not a number
     * @return the field's value, truncated to an int, or the fallback
     */
    public static int getInt(Map<String, Object> object, String key, int fallback) {
        Object value = object.get(key);
        return (value instanceof Double number) ? (int) (double) number : fallback;
    }

    /**
      * Reads a number field as a long
      *
     * @param object   a parsed JSON object
     * @param key      the field to read
     * @param fallback returned if the field is missing or not a number
     * @return the field's value, truncated to a long, or the fallback
     */
    public static long getLong(Map<String, Object> object, String key, long fallback) {
        Object value = object.get(key);
        return (value instanceof Double number) ? (long) (double) number : fallback;
    }

    /**
      * Reads a true or false field
      *
     * @param object   a parsed JSON object
     * @param key      the field to read
     * @param fallback returned if the field is missing or not a boolean
     * @return the field's value or the fallback
     */
    public static boolean getBoolean(Map<String, Object> object, String key, boolean fallback) {
        Object value = object.get(key);
        return (value instanceof Boolean flag) ? flag : fallback;
    }

    /**
      * Reads an array field
      *
     * @param object a parsed JSON object
     * @param key    the field to read
     * @return the array, or an empty list if the field is missing or not an array
     */
    @SuppressWarnings("unchecked")
    public static List<Object> getArray(Map<String, Object> object, String key) {
        Object value = object.get(key);
        return (value instanceof List) ? (List<Object>) value : List.of();
    }

    /**
      * Treats a parsed value as an object
      *
     * @param value a parsed JSON value
     * @return the value as an object, or an empty map if it is not one
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> asObject(Object value) {
        return (value instanceof Map) ? (Map<String, Object>) value : Map.of();
    }
}
