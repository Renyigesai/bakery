package com.renyigesai.bakeries.common.client;

import com.renyigesai.bakeries.common.key.BakeriesKeyMapping;
import com.renyigesai.bakeries.common.utils.measurer.ClientUtilsMeasurer;
import com.renyigesai.bakeries.common.utils.measurer.IUtilsMeasurer;

public final class ClientOnlyHandler {

    private ClientOnlyHandler() {
    }

    public static IUtilsMeasurer createClientUtilsMeasurer() {
        return new ClientUtilsMeasurer();
    }

    public static String getAuxiliaryKeyName() {
        return BakeriesKeyMapping.AUXILIARY.getKey().getDisplayName().getString();
    }
}
