package net.meatwo310.create_mochitsuki;

import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Optional;

public final class ModContent {
    private static final float MOCHI_EAT_SECONDS = 3.2F;

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Constants.MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Constants.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MODID);
    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
            DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, Constants.MODID);

    /** Odd steps wait for the press, even steps wait for the arm. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STEP =
            COMPONENTS.registerComponentType("step", builder -> builder
                    .persistent(ExtraCodecs.intRange(IncompleteMochiItem.FIRST_STEP, IncompleteMochiItem.LAST_STEP))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredBlock<KagamiMochiBlock> KAGAMI_MOCHI = BLOCKS.registerBlock(
            "kagami_mochi",
            KagamiMochiBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.5F)
                    .sound(SoundType.SLIME_BLOCK)
                    .noOcclusion()
    );

    public static final DeferredItem<Item> MOCHI_DOUGH = ITEMS.registerSimpleItem("mochi_dough");
    public static final DeferredItem<IncompleteMochiItem> INCOMPLETE_MOCHI =
            ITEMS.registerItem("incomplete_mochi", IncompleteMochiItem::new);
    public static final DeferredItem<Item> MOCHI = ITEMS.registerSimpleItem("mochi", food(5, 0.8F));
    public static final DeferredItem<Item> GRILLED_MOCHI = ITEMS.registerSimpleItem("grilled_mochi", food(8, 0.9F));
    public static final DeferredItem<BlockItem> KAGAMI_MOCHI_ITEM = ITEMS.registerSimpleBlockItem(KAGAMI_MOCHI);

    static {
        ARM_POINTS.register("basin", KneadingBasinPoint.Type::new);
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.create_mochitsuki"))
                .icon(() -> KAGAMI_MOCHI_ITEM.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    output.accept(MOCHI_DOUGH);
                    output.accept(MOCHI);
                    output.accept(GRILLED_MOCHI);
                    output.accept(KAGAMI_MOCHI_ITEM);
                })
                .build());
    }

    private ModContent() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        ARM_POINTS.register(modEventBus);
    }

    private static Item.Properties food(int nutrition, float saturationModifier) {
        // The vanilla builder cannot set a longer eating time.
        return new Item.Properties().food(new FoodProperties(
                nutrition,
                FoodConstants.saturationByModifier(nutrition, saturationModifier),
                false,
                MOCHI_EAT_SECONDS,
                Optional.empty(),
                List.of()
        ));
    }
}
