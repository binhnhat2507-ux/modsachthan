package vn.omnibook;

import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.omnibook.command.OmniBookCommands;
import vn.omnibook.data.OmniBookState;
import vn.omnibook.data.CultivationSkillState;
import vn.omnibook.data.OmniStorage;
import vn.omnibook.data.SkillSettings;
import vn.omnibook.item.OmniBookEvents;
import vn.omnibook.skill.CultivationSkills;

public final class OmniBookMod implements ModInitializer {
    public static final String MOD_ID = "omni_book";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<Item> OMNI_BOOK_KEY = ResourceKey.create(
            Registries.ITEM,
            id("omni_book")
    );

    public static final Item OMNI_BOOK = Registry.register(
            BuiltInRegistries.ITEM,
            OMNI_BOOK_KEY,
            new Item(new Item.Properties().stacksTo(1).fireResistant()
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            Component.translatable("item.omni_book.omni_book.description"))))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .setId(OMNI_BOOK_KEY))
    );

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        OmniBookState.register();
        CultivationSkillState.register();
        OmniStorage.register();
        SkillSettings.register();
        OmniBookCommands.register();
        OmniBookEvents.register();
        CultivationSkills.register();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(OMNI_BOOK));
        // A dropped book never despawns.
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof ItemEntity item && item.getItem().is(OMNI_BOOK)) item.setUnlimitedLifetime();
        });
        LOGGER.info("Omni Book initialized for Minecraft 26.2.");
    }
}
