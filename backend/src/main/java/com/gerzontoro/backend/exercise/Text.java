package com.gerzontoro.backend.exercise;

/** Limpieza del texto libre que escribe el facilitador. */
final class Text {

    static final int MAX_LENGTH = 500;

    private Text() {}

    /** Sin caracteres nulos (PostgreSQL no los admite) y de largo limitado. */
    static boolean isValid(String value) {
        return value == null || (value.indexOf('\0') < 0 && trim(value).length() <= MAX_LENGTH);
    }

    /** Recorta como la pantalla: también los espacios no separables, que strip() deja. */
    static String trim(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && isBlank(value.charAt(start))) {
            start++;
        }
        while (end > start && isBlank(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(start, end);
    }

    private static boolean isBlank(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '﻿';
    }
}
