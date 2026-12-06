package org.mossimo.finalprojectsem3final.persistence;

public class JsonWriter {
    private final StringBuilder out = new StringBuilder();

    private int depth;

    private boolean needsComma;

    private final boolean pretty;

    public JsonWriter() {
        this(true);
    }

    public JsonWriter(boolean pretty) {
        this.pretty = pretty;
    }

    public JsonWriter beginObject() {
        separate();
        out.append('{');
        depth++;
        needsComma = false;
        return this;
    }

    public JsonWriter endObject() {
        depth--;
        newlineAndIndent();
        out.append('}');
        needsComma = true;
        return this;
    }

    public JsonWriter beginArray() {
        separate();
        out.append('[');
        depth++;
        needsComma = false;
        return this;
    }

    public JsonWriter endArray() {
        depth--;
        newlineAndIndent();
        out.append(']');
        needsComma = true;
        return this;
    }

    public JsonWriter name(String fieldName) {
        separate();
        out.append('"').append(escape(fieldName)).append('"').append(':');
        if (pretty) {
            out.append(' ');
        }

        needsComma = false;
        return this;
    }

    public JsonWriter field(String fieldName, String value) {
        name(fieldName);
        value(value);
        return this;
    }

    public JsonWriter field(String fieldName, double value) {
        name(fieldName);
        value(value);
        return this;
    }

    public JsonWriter field(String fieldName, long value) {
        name(fieldName);
        value(value);
        return this;
    }

    public JsonWriter field(String fieldName, int value) {
        name(fieldName);
        value(value);
        return this;
    }

    public JsonWriter field(String fieldName, boolean value) {
        name(fieldName);
        value(value);
        return this;
    }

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

    public JsonWriter value(long number) {
        separate();
        out.append(number);
        needsComma = true;
        return this;
    }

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

    @Override
    public String toString() {
        return out.toString();
    }
}
