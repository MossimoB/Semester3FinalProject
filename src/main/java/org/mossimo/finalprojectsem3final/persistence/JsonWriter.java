package org.mossimo.finalprojectsem3final.persistence;

/**
 * Builds JSON text one piece at a time with chained calls, adding commas and
 * indentation automatically
 *
 * <pre>
 * new JsonWriter().beginObject().field("cash", 9500.0).endObject().toString()
 * </pre>
 */
public class JsonWriter {
    private final StringBuilder out = new StringBuilder();

    private int depth;

    private boolean needsComma;

    private final boolean pretty;

    /** Creates a writer that produces indented, human-readable output */
    public JsonWriter() {
        this(true);
    }

    /**
     * Creates a writer with a chosen layout
     *
     * @param pretty true for indented output, false for a single line
     */
    public JsonWriter(boolean pretty) {
        this.pretty = pretty;
    }

    /**
     * Opens a JSON object
     *
     * @return this writer, for chaining
     */
    public JsonWriter beginObject() {
        separate();
        out.append('{');
        depth++;
        needsComma = false;
        return this;
    }

    /**
     * Closes the current JSON object
     *
     * @return this writer, for chaining
     */
    public JsonWriter endObject() {
        depth--;
        newlineAndIndent();
        out.append('}');
        needsComma = true;
        return this;
    }

    /**
     * Opens a JSON array
     *
     * @return this writer, for chaining
     */
    public JsonWriter beginArray() {
        separate();
        out.append('[');
        depth++;
        needsComma = false;
        return this;
    }

    /**
     * Closes the current JSON array
     *
     * @return this writer, for chaining
     */
    public JsonWriter endArray() {
        depth--;
        newlineAndIndent();
        out.append(']');
        needsComma = true;
        return this;
    }

    /**
     * Writes a field name. The next value written becomes that field's value
     *
     * @param fieldName the field name, escaped automatically
     * @return this writer, for chaining
     */
    public JsonWriter name(String fieldName) {
        separate();
        out.append('"').append(escape(fieldName)).append('"').append(':');
        if (pretty) {
            out.append(' ');
        }

        needsComma = false;
        return this;
    }

    /**
      * Writes a text field
      *
     * @param fieldName the field name
     * @param value     the text value, or null
     * @return this writer, for chaining
     */
    public JsonWriter field(String fieldName, String value) {
        name(fieldName);
        value(value);
        return this;
    }

    /**
      * Writes a decimal number field
      *
     * @param fieldName the field name
     * @param value     the number
     * @return this writer, for chaining
     */
    public JsonWriter field(String fieldName, double value) {
        name(fieldName);
        value(value);
        return this;
    }

    /**
      * Writes a whole number field
      *
     * @param fieldName the field name
     * @param value     the number
     * @return this writer, for chaining
     */
    public JsonWriter field(String fieldName, long value) {
        name(fieldName);
        value(value);
        return this;
    }

    /**
      * Writes a whole number field
      *
     * @param fieldName the field name
     * @param value     the number
     * @return this writer, for chaining
     */
    public JsonWriter field(String fieldName, int value) {
        name(fieldName);
        value(value);
        return this;
    }

    /**
      * Writes a true or false field
      *
     * @param fieldName the field name
     * @param value     true or false
     * @return this writer, for chaining
     */
    public JsonWriter field(String fieldName, boolean value) {
        name(fieldName);
        value(value);
        return this;
    }

    /**
     * Writes a string, or null if the text is null
     *
     * @param text the value
     * @return this writer, for chaining
     */
    public JsonWriter value(String text) {
        separate();
        if (text == null) {
            out.append("null");
        } else {
            out.append('"').append(escape(text)).append('"');
        }
        needsComma = true;
        return this;
    }

    /**
     * Writes a number. Whole numbers are written without a decimal point, and NaN
     * or infinity is written as 0 because JSON cannot represent them
     *
     * @param number the value
     * @return this writer, for chaining
     */
    public JsonWriter value(double number) {
        separate();

        if (Double.isNaN(number) || Double.isInfinite(number)) {
            out.append('0');
        } else if (number == Math.floor(number) && Math.abs(number) < 1e15) {
            out.append((long) number);
        } else {
            out.append(number);
        }

        needsComma = true;
        return this;
    }

    /**
      * Writes a whole number
      *
     * @param number the value
     * @return this writer, for chaining
     */
    public JsonWriter value(long number) {
        separate();
        out.append(number);
        needsComma = true;
        return this;
    }

    /**
      * Writes true or false
      *
     * @param flag the value
     * @return this writer, for chaining
     */
    public JsonWriter value(boolean flag) {
        separate();
        out.append(flag);
        needsComma = true;
        return this;
    }

    private void separate() {
        if (needsComma) {
            out.append(',');
        }
        newlineAndIndent();
    }

    private void newlineAndIndent() {
        if (!pretty || out.isEmpty()) {
            return;
        }
        out.append('\n');
        out.append("  ".repeat(Math.max(0, depth)));
    }

    /**
     * Escapes quotes, backslashes and control characters
     *
     * @param text raw text
     * @return text that is safe to put between JSON quotes
     */
    static String escape(String text) {
        StringBuilder escaped = new StringBuilder(text.length() + 8);

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            switch (c) {
                case '"'  -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                default -> {
                    if (c < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) c));
                    } else {
                        escaped.append(c);
                    }
                }
            }
        }
        return escaped.toString();
    }

    /** {@return the JSON written so far} */
    @Override
    public String toString() {
        return out.toString();
    }
}
