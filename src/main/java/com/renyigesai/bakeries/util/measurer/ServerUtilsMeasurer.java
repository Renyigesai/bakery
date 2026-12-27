package com.renyigesai.bakeries.util.measurer;

/**
 * 专服侧文本长度估算实现，不依赖任何客户端字体渲染类。
 */
public class ServerUtilsMeasurer implements IUtilsMeasurer {

    /**
     * 估算单个字符在默认字体下的近似像素宽度（ASCII 半角约 6 像素，非 ASCII 全角约 9 像素）。
     */
    private static int estimateCharWidth(char c) {
        return c <= 0x7F ? 6 : 9;
    }

    @Override
    public int getLength(String string, int maxLength) {
        if (string == null || maxLength <= 0) {
            throw new IllegalArgumentException("文本不能为空且最大宽度必须为正数");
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
            throw new IllegalArgumentException("文本不能为空");
        }
        int width = 0;
        for (int i = 0; i < string.length(); i++) {
            width += estimateCharWidth(string.charAt(i));
        }
        return width;
    }
}
