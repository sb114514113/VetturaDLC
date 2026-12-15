package com.vetturadlc;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * VetturaDLC - 单 mod 引导类 / single-jar bootstrap.
 *
 * 中文：依次初始化三个子模块（遥控方向盘、操作复刻、第一人称隐藏手），随后注册本 mod 专属的创造模式物品栏分页。
 * EN  ：Boots the three bundled modules (remote wheel, op-replay, first-person hand hide), then registers
 *      the dedicated creative tab of the pack.
 */
@Mod(VetturaDLC.MODID)
public final class VetturaDLC {
    public static final String MODID = "vetturadlc";

    public VetturaDLC() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        new com.antaurora.vetturaremote.VetturaRemoteMod();
        new com.antaurora.vetturaopreplay.VetturaOpReplay();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            new com.doubao.vetturafphide.VetturaFpHide();
        }

        // 单独一页的物品栏 / one dedicated creative tab for the whole pack
        ModTabs.register(bus);
    }
}
