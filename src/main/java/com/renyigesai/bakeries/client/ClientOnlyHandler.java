package com.renyigesai.bakeries.client;

import com.renyigesai.bakeries.key.BakeriesKeyMapping;
import com.renyigesai.bakeries.util.measurer.ClientUtilsMeasurer;
import com.renyigesai.bakeries.util.measurer.IUtilsMeasurer;

/**
 * 客户端专属桥接类，供公共代码通过 DistExecutor 安全调用客户端逻辑。
 */
public final class ClientOnlyHandler {

    private ClientOnlyHandler() {
    }

    /**
     * 创建客户端文本与模型测量器实例。
     */
    public static IUtilsMeasurer createClientUtilsMeasurer() {
        return new ClientUtilsMeasurer();
    }

    /**
     * 获取客户端辅助按键的本地化显示名称。
     */
    public static String getAuxiliaryKeyName() {
        return BakeriesKeyMapping.AUXILIARY.getKey().getDisplayName().getString();
    }
}
