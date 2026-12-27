package com.renyigesai.bakeries.init;

import com.renyigesai.bakeries.BakeriesMod;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * 模组方块标签静态常量表，避免在热路径中重复构造 TagKey。
 */
public class BakeriesBlockTag {

    public static final TagKey<Block> SOFA = create("sofa");

    private static TagKey<Block> create(String name) {
        return BlockTags.create(BakeriesMod.prefix(name));
    }
}
