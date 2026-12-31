package com.renyigesai.bakeries.common.utils.measurer;

public class ServerUtilsMeasurer implements IUtilsMeasurer {

    private static int estimateCharWidth(char c) {
        return c <= 0x7F ? 6 : 9;
    }

    @Override
    public int getLength(String string, int maxLength) {
        if (string == null || maxLength <= 0) {
            throw new IllegalArgumentException("Text cannot be null and Max width must be positive");
        }
        int width = 0;
        int length = 0;
        for (int i = 0; i < string.length(); i++) {
            width += estimateCharWidth(string.charAt(i));
            length++;
            if (width > maxLength) {
                return length - 1;
            }
        }
        return string.length();
    }

    @Override
    public int getLength(String string) {
        if (string == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }
        int width = 0;
        for (int i = 0; i < string.length(); i++) {
            width += estimateCharWidth(string.charAt(i));
        }
        return width;
    }
}
