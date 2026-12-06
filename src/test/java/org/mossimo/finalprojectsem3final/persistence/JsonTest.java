package org.mossimo.finalprojectsem3final.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTest {
    private static final double TOLERANCE = 0.0001;

    @Test
    @DisplayName("A simple object survives a round trip")
    void simpleObject_roundTrips() {
        String json = new JsonWriter()
                .beginObject()
                .field("version", 1)
                .field("cash", 8410.33)
                .field("difficulty", "NORMAL")
                .field("won", true)
                .endObject()
                .toString();

        Map<String, Object> parsed = JsonParser.parseObject(json);

        assertEquals(1, JsonParser.getInt(parsed, "version", -1));
        assertEquals(8410.33, JsonParser.getDouble(parsed, "cash", 0), TOLERANCE);
        assertEquals("NORMAL", JsonParser.getString(parsed, "difficulty", ""));
        assertTrue(JsonParser.getBoolean(parsed, "won", false));
    }

    @Test
    @DisplayName("Nested objects and arrays survive a round trip")
    void nestedStructures_roundTrip() {
        String json = new JsonWriter()
                .beginObject()
                .field("seed", 84L)
                .name("holdings").beginArray()
                    .beginObject()
                        .field("symbol", "NVT")
                        .field("shares", 30)
                        .field("averageCost", 102.76)
                    .endObject()
                    .beginObject()
                        .field("symbol", "QAI")
                        .field("shares", 12)
                        .field("averageCost", 186.64)
                    .endObject()
                .endArray()
                .endObject()
                .toString();

        Map<String, Object> parsed = JsonParser.parseObject(json);

        assertEquals(84L, JsonParser.getLong(parsed, "seed", 0));

        List<Object> holdings = JsonParser.getArray(parsed, "holdings");
        assertEquals(2, holdings.size());

        Map<String, Object> first = JsonParser.asObject(holdings.get(0));
        assertEquals("NVT", JsonParser.getString(first, "symbol", ""));
        assertEquals(30, JsonParser.getInt(first, "shares", 0));
        assertEquals(102.76, JsonParser.getDouble(first, "averageCost", 0), TOLERANCE);

        Map<String, Object> second = JsonParser.asObject(holdings.get(1));
        assertEquals("QAI", JsonParser.getString(second, "symbol", ""));
        assertEquals(12, JsonParser.getInt(second, "shares", 0));
    }

    @Test
    @DisplayName("Quotes, backslashes and newlines in text survive a round trip")
    void awkwardStrings_roundTrip() {
        String awkward = "She said \"buy\" \\ then left.\nNew line\tand a tab.";

        String json = new JsonWriter()
                .beginObject()
                .field("text", awkward)
                .endObject()
                .toString();

        Map<String, Object> parsed = JsonParser.parseObject(json);

        assertEquals(awkward, JsonParser.getString(parsed, "text", ""),
                "the string must come back exactly as it went in");
    }

    @Test
    @DisplayName("Whole numbers are written without a trailing .0")
    void wholeNumbers_areWrittenCleanly() {
        String json = new JsonWriter(false)
                .beginObject()
                .field("shares", 20.0)
                .field("price", 102.76)
                .endObject()
                .toString();

        assertTrue(json.contains("\"shares\":20"),
                "20.0 should be written as 20, was: " + json);
        assertFalse(json.contains("20.0"), "no trailing .0 on a whole number");
        assertTrue(json.contains("102.76"), "a real decimal is kept");

        Map<String, Object> parsed = JsonParser.parseObject(json);
        assertEquals(20.0, JsonParser.getDouble(parsed, "shares", 0), TOLERANCE);
    }

    @Test
    @DisplayName("Empty objects and arrays are handled")
    void emptyStructures_work() {
        String json = new JsonWriter()
                .beginObject()
                .name("holdings").beginArray().endArray()
                .name("settings").beginObject().endObject()
                .endObject()
                .toString();

        Map<String, Object> parsed = JsonParser.parseObject(json);

        assertTrue(JsonParser.getArray(parsed, "holdings").isEmpty(),
                "a player who owns nothing saves an empty array, not a crash");
        assertTrue(JsonParser.asObject(parsed.get("settings")).isEmpty());
    }

    @Test
    @DisplayName("Missing and wrongly-typed fields fall back instead of throwing")
    void missingFields_fallBack() {
        String json = new JsonWriter()
                .beginObject()
                .field("cash", 500.0)
                .field("name", "text not a number")
                .endObject()
                .toString();

        Map<String, Object> parsed = JsonParser.parseObject(json);

        assertEquals(-1, JsonParser.getInt(parsed, "doesNotExist", -1));
        assertEquals("fallback", JsonParser.getString(parsed, "alsoMissing", "fallback"));
        assertFalse(JsonParser.getBoolean(parsed, "missingFlag", false));

        assertEquals(0.0, JsonParser.getDouble(parsed, "name", 0.0), TOLERANCE);

        assertTrue(JsonParser.getArray(parsed, "notAnArray").isEmpty());
    }

    @Test
    @DisplayName("Malformed JSON throws a message naming the position")
    void malformedJson_throwsClearly() {
        assertThrows(JsonParser.JsonException.class,
                () -> JsonParser.parse("{\"cash\": 500"));

        assertThrows(JsonParser.JsonException.class,
                () -> JsonParser.parse("{\"a\":1 \"b\":2}"));

        assertThrows(JsonParser.JsonException.class,
                () -> JsonParser.parse("this is not json"));

        assertThrows(JsonParser.JsonException.class, () -> JsonParser.parse(""));
        assertThrows(JsonParser.JsonException.class, () -> JsonParser.parse(null));

        assertThrows(JsonParser.JsonException.class,
                () -> JsonParser.parse("{\"a\":1} extra"));

        Map<String, Object> parsed = JsonParser.parseObject("{\"symbol\": null}");
        assertNull(parsed.get("symbol"));
        assertTrue(parsed.containsKey("symbol"),
                "the key exists even though its value is null");
    }
}
