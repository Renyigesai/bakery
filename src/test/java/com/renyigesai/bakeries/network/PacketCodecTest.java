package com.renyigesai.bakeries.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 网络数据包 FriendlyByteBuf 编解码往返与边界值单元测试。
 */
@DisplayName("网络数据包编解码测试")
class PacketCodecTest {

    @Test
    @DisplayName("OvenButtonMessage 应无损完成编码与解码往返（含中文与空映射边界）")
    void ovenButtonMessageRoundTrip() throws Exception {
        HashMap<String, String> textState = new LinkedHashMap<>();
        textState.put("temp_input", "220");
        textState.put("note", "法棍烘焙");
        textState.put("empty_value", "");

        OvenButtonMessage original = new OvenButtonMessage(OvenButtonMessage.SET, -128, 64, 1024, 220, textState);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            OvenButtonMessage.toBytes(original, buf);
            OvenButtonMessage decoded = new OvenButtonMessage(buf);

            assertEquals(0, buf.readableBytes(), "解码完成后缓冲区不应有残留字节");
            assertEquals(OvenButtonMessage.SET, readField(decoded, "buttonID"));
            assertEquals(-128, readField(decoded, "x"));
            assertEquals(64, readField(decoded, "y"));
            assertEquals(1024, readField(decoded, "z"));
            assertEquals(220, readField(decoded, "zhen_y"));
            assertEquals(textState, readField(decoded, "textstate"));
        } finally {
            buf.release();
        }
    }

    @Test
    @DisplayName("OvenButtonMessage.writeTextState 与 readTextState 应正确处理空表")
    void ovenButtonMessageEmptyTextStateRoundTrip() {
        HashMap<String, String> emptyMap = new HashMap<>();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            OvenButtonMessage.writeTextState(emptyMap, buf);
            HashMap<String, String> decoded = OvenButtonMessage.readTextState(buf);

            assertEquals(0, buf.readableBytes());
            assertTrue(decoded.isEmpty());
        } finally {
            buf.release();
        }
    }

    @Test
    @DisplayName("SwitchButtonMessage 应无损完成负数与极值坐标往返编解码")
    void switchButtonMessageRoundTrip() throws Exception {
        SwitchButtonMessage original = new SwitchButtonMessage(2, Integer.MIN_VALUE, -64, Integer.MAX_VALUE);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            SwitchButtonMessage.toBytes(original, buf);
            SwitchButtonMessage decoded = new SwitchButtonMessage(buf);

            assertEquals(0, buf.readableBytes());
            assertEquals(2, readField(decoded, "buttonID"));
            assertEquals(Integer.MIN_VALUE, readField(decoded, "x"));
            assertEquals(-64, readField(decoded, "y"));
            assertEquals(Integer.MAX_VALUE, readField(decoded, "z"));
        } finally {
            buf.release();
        }
    }

    @Test
    @DisplayName("KeyAuxiliaryMessage 应无损完成按键类型往返编解码")
    void keyAuxiliaryMessageRoundTrip() throws Exception {
        for (int type : new int[]{0, 1, -1, Integer.MAX_VALUE}) {
            KeyAuxiliaryMessage original = new KeyAuxiliaryMessage(type);
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            try {
                KeyAuxiliaryMessage.toBytes(original, buf);
                KeyAuxiliaryMessage decoded = new KeyAuxiliaryMessage(buf);

                assertEquals(0, buf.readableBytes());
                assertEquals(type, readField(decoded, "type"));
            } finally {
                buf.release();
            }
        }
    }

    @Test
    @DisplayName("FermentationBoxMessage 应无损完成坐标、操作类型与数值往返编解码")
    void fermentationBoxMessageRoundTrip() {
        FermentationBoxMessage original = new FermentationBoxMessage(12, -32, 4096, 1, 600);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            FermentationBoxMessage.toBytes(original, buf);
            FermentationBoxMessage decoded = new FermentationBoxMessage(buf);

            assertEquals(0, buf.readableBytes());
            assertEquals(12, decoded.x);
            assertEquals(-32, decoded.y);
            assertEquals(4096, decoded.z);
            assertEquals(1, decoded.type);
            assertEquals(600, decoded.amount);
        } finally {
            buf.release();
        }
    }

    @Test
    @DisplayName("CakePartTypeSyncS2CPacket 应无损同步多条目与空映射")
    void cakePartTypeSyncPacketRoundTrip() {
        Map<ResourceLocation, String> parts = new LinkedHashMap<>();
        parts.put(new ResourceLocation("bakeries", "cake_base_sponge"), "cake_base");
        parts.put(new ResourceLocation("bakeries", "strawberry_cream"), "cake_cream");
        parts.put(new ResourceLocation("minecraft", "sweet_berries"), "cake_topping");

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            CakePartTypeSyncS2CPacket original = new CakePartTypeSyncS2CPacket(parts);
            CakePartTypeSyncS2CPacket.toBytes(original, buf);
            CakePartTypeSyncS2CPacket decoded = new CakePartTypeSyncS2CPacket(buf);

            assertEquals(0, buf.readableBytes());
            assertEquals(parts, decoded.map);
        } finally {
            buf.release();
        }

        FriendlyByteBuf emptyBuf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            CakePartTypeSyncS2CPacket emptyPacket = new CakePartTypeSyncS2CPacket(Map.of());
            CakePartTypeSyncS2CPacket.toBytes(emptyPacket, emptyBuf);
            CakePartTypeSyncS2CPacket decodedEmpty = new CakePartTypeSyncS2CPacket(emptyBuf);

            assertEquals(0, emptyBuf.readableBytes());
            assertTrue(decodedEmpty.map.isEmpty());
        } finally {
            emptyBuf.release();
        }
    }

    private static Object readField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
