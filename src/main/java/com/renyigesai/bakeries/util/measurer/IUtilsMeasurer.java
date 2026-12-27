package com.renyigesai.bakeries.util.measurer;

public interface IUtilsMeasurer {
    /**
     * 根据最大像素宽度计算可截取的字符长度。
     */
    int getLength(String string, int maxLength);

    /**
     * 计算字符串的像素宽度。
     */
    int getLength(String string);
}
