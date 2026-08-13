package com.janathulfrathose.janathulfrathosemart.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Shared Gson instance. All JSON API output goes through this. */
public final class JsonUtil {

    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd'T'HH:mm:ss";

    private JsonUtil() {
    }

    private static final TypeAdapter<Instant> INSTANT_ADAPTER = new TypeAdapter<Instant>() {
        @Override
        public void write(JsonWriter out, Instant value) throws IOException {
            out.value(value == null ? null : value.toString());
        }

        @Override
        public Instant read(JsonReader in) throws IOException {
            String s = in.nextString();
            return s == null ? null : Instant.parse(s);
        }
    };

    private static final TypeAdapter<LocalDateTime> DATE_TIME_ADAPTER = new TypeAdapter<LocalDateTime>() {
        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            out.value(value == null ? null : value.format(java.time.format.DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)));
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            String s = in.nextString();
            return s == null ? null : LocalDateTime.parse(s, java.time.format.DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
        }
    };

    private static final TypeAdapter<LocalDate> DATE_ADAPTER = new TypeAdapter<LocalDate>() {
        @Override
        public void write(JsonWriter out, LocalDate value) throws IOException {
            out.value(value == null ? null : value.toString());
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            String s = in.nextString();
            return s == null ? null : LocalDate.parse(s);
        }
    };

    private static final TypeAdapter<LocalTime> TIME_ADAPTER = new TypeAdapter<LocalTime>() {
        @Override
        public void write(JsonWriter out, LocalTime value) throws IOException {
            out.value(value == null ? null : value.toString());
        }

        @Override
        public LocalTime read(JsonReader in) throws IOException {
            String s = in.nextString();
            return s == null ? null : LocalTime.parse(s);
        }
    };

    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .disableHtmlEscaping()
            .registerTypeAdapter(Instant.class, INSTANT_ADAPTER)
            .registerTypeAdapter(LocalDateTime.class, DATE_TIME_ADAPTER)
            .registerTypeAdapter(LocalDate.class, DATE_ADAPTER)
            .registerTypeAdapter(LocalTime.class, TIME_ADAPTER)
            .create();

    private JsonUtil() {
    }

    public static Gson gson() {
        return GSON;
    }

    public static String toJson(Object object) {
        return GSON.toJson(object);
    }
}