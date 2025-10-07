package com.pppopipupu.enablecheats.mixin;

import net.minecraft.world.storage.WorldInfo;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// 不知道为什么反射在正常游戏环境里不生效，runclient倒是可以，还是用mixin吧
@Mixin(WorldInfo.class)
public interface WorldInfoAccessor {

    @Accessor("allowCommands")
    void setAllowCommands(boolean value);

}
