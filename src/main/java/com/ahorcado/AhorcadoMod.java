package com.ahorcado;

import com.ahorcado.game.GameEvents;
import com.ahorcado.net.ModNetwork;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import com.ahorcado.client.ClientConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AhorcadoMod.ID)
public class AhorcadoMod {
    public static final String ID = "ahorcado";

    public AhorcadoMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.BLOCKS.register(bus);
        ModRegistry.BLOCK_ENTITIES.register(bus);
        ModRegistry.ENTITIES.register(bus);
        ModRegistry.ITEMS.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, com.ahorcado.game.CommonConfig.SPEC);
        bus.addListener(this::common);
        bus.addListener(this::tabs);
        MinecraftForge.EVENT_BUS.register(new GameEvents());
    }

    private void common(FMLCommonSetupEvent e) {
        e.enqueueWork(ModNetwork::register);
    }

    private void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            e.accept(ModRegistry.PIZARRA_ITEM);
            e.accept(ModRegistry.MAQUINA_ITEM);
            e.accept(ModRegistry.SOGA_ITEM);
            e.accept(ModRegistry.ATRIL_ITEM);
        }
    }
}
