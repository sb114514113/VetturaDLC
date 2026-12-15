/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.world.item.CreativeModeTabs
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraftforge.event.BuildCreativeModeTabContentsEvent
 *  net.minecraftforge.event.RegisterCommandsEvent
 *  net.minecraftforge.event.ServerChatEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.ModLoadingContext
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 *  net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 *  net.minecraftforge.server.ServerLifecycleHooks
 */
package com.antaurora.vetturaopreplay;

import com.antaurora.vetturaopreplay.OpConfig;
import com.antaurora.vetturaopreplay.PlaySessions;
import com.antaurora.vetturaopreplay.PlayerModes;
import com.antaurora.vetturaopreplay.RecSessions;
import com.antaurora.vetturaopreplay.item.ReplayDriveItem;
import com.antaurora.vetturaopreplay.net.OpNet;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.server.ServerLifecycleHooks;

// === VetturaDLC 合并补丁 / merge patch ===
// 中文：本文件相对原始 mod 只做了合并所需的最小改动 —— 去掉独立 @Mod 注解（改由 com.vetturadlc.VetturaDLC 统一引导）、
//      并给配置文件指定独立文件名，避免同 mod 下多个 COMMON 配置互相覆盖。
// EN   : Minimal changes needed for the merge: the standalone @Mod annotation is removed (bootstrapped by
//       com.vetturadlc.VetturaDLC), and each config gets an explicit file name so the COMMON configs
//       of the bundled modules no longer collide.

public class VetturaOpReplay {
    public static final String MODID = "vettura_opreplay";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"vettura_opreplay");
    public static final RegistryObject<Item> REPLAY_DRIVE = ITEMS.register("replay_drive", () -> new ReplayDriveItem(new Item.Properties().m_41487_(1)));

    public VetturaOpReplay() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, (IConfigSpec)OpConfig.SPEC, "vetturadlc-opreplay-common.toml");
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        bus.addListener(VetturaOpReplay::commonSetup);
        bus.addListener(VetturaOpReplay::buildTabs);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(OpNet::register);
    }

    private static void buildTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.f_256869_) {
            event.accept(REPLAY_DRIVE);
        }
    }

    @Mod.EventBusSubscriber(modid="vetturadlc", bus=Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ServerTicks {
        private ServerTicks() {
        }

        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event) {
            event.getDispatcher().register((LiteralArgumentBuilder)((LiteralArgumentBuilder)LiteralArgumentBuilder.literal((String)"opreplay").then(LiteralArgumentBuilder.literal((String)"take").executes(c -> {
                PlayerModes.takeOver(((CommandSourceStack)c.getSource()).m_81375_());
                return 1;
            }))).then(LiteralArgumentBuilder.literal((String)"self").executes(c -> {
                PlayerModes.toggleSelf(((CommandSourceStack)c.getSource()).m_81375_());
                return 1;
            })));
        }

        @SubscribeEvent
        public static void onChat(ServerChatEvent event) {
            PlayerModes.onChat(event);
        }

        @SubscribeEvent
        public static void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return;
            }
            PlaySessions.tickServer(server);
            RecSessions.tickServer(server);
        }
    }
}

