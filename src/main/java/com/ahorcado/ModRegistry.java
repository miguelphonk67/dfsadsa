package com.ahorcado;

import com.ahorcado.block.AtrilBlock;
import com.ahorcado.block.AtrilBlockEntity;
import com.ahorcado.entity.MaquinaEntity;
import com.ahorcado.entity.PizarraEntity;
import com.ahorcado.entity.SogaEntity;
import com.ahorcado.entity.StationItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, AhorcadoMod.ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, AhorcadoMod.ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, AhorcadoMod.ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, AhorcadoMod.ID);

    // Hitbox cuadrada (limitación de Minecraft): la pizarra mide 4.25 de ancho
    public static final RegistryObject<EntityType<PizarraEntity>> PIZARRA = ENTITIES.register("pizarra",
            () -> EntityType.Builder.<PizarraEntity>of(PizarraEntity::new, MobCategory.MISC)
                    .sized(4.3f, 3.5f).clientTrackingRange(10).updateInterval(20)
                    .setShouldReceiveVelocityUpdates(false).build("pizarra"));

    public static final RegistryObject<EntityType<MaquinaEntity>> MAQUINA = ENTITIES.register("maquina",
            () -> EntityType.Builder.<MaquinaEntity>of(MaquinaEntity::new, MobCategory.MISC)
                    .sized(1.5f, 0.75f).clientTrackingRange(8).updateInterval(20)
                    .setShouldReceiveVelocityUpdates(false).build("maquina"));

    public static final RegistryObject<EntityType<SogaEntity>> SOGA = ENTITIES.register("soga",
            () -> EntityType.Builder.<SogaEntity>of(SogaEntity::new, MobCategory.MISC)
                    .sized(0.7f, 40.2f).clientTrackingRange(16).updateInterval(20)
                    .setShouldReceiveVelocityUpdates(false).build("soga"));

    public static final RegistryObject<Item> PIZARRA_ITEM = ITEMS.register("pizarra",
            () -> new StationItem(PIZARRA::get, 15f, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> MAQUINA_ITEM = ITEMS.register("maquina",
            () -> new StationItem(MAQUINA::get, 0f, new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> SOGA_ITEM = ITEMS.register("soga",
            () -> new StationItem(SOGA::get, 0f, new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Block> ATRIL = BLOCKS.register("atril",
            () -> new AtrilBlock(BlockBehaviour.Properties.of().strength(2f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<BlockEntityType<AtrilBlockEntity>> ATRIL_BE = BLOCK_ENTITIES.register("atril",
            () -> BlockEntityType.Builder.of(AtrilBlockEntity::new, ATRIL.get()).build(null));
    public static final RegistryObject<Item> ATRIL_ITEM = ITEMS.register("atril",
            () -> new BlockItem(ATRIL.get(), new Item.Properties()));

    private ModRegistry() {}
}
