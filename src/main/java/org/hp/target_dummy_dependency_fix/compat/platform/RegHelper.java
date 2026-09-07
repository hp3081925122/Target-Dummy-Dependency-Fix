package org.hp.target_dummy_dependency_fix.compat.platform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.hp.target_dummy_dependency_fix.compat.CompatEventBus;
import org.hp.target_dummy_dependency_fix.compat.misc.RegSupplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.util.MutableHashedLinkedMap;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

public final class RegHelper {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "dummmmmmy");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "dummmmmmy");
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, "dummmmmmy");
    private static final List<Consumer<AttributeEvent>> ATTRIBUTE_LISTENERS = new ArrayList<>();
    private static final List<Consumer<ItemToTabEvent>> TAB_LISTENERS = new ArrayList<>();
    private static IEventBus registeredBus;

    private RegHelper() {
    }

    public static synchronized <T extends net.minecraft.world.entity.Entity> RegSupplier<EntityType<T>> registerEntityType(ResourceLocation id, Supplier<EntityType<T>> supplier) {
        registerBus();
        return new RegSupplier<>(ENTITY_TYPES.register(id.getPath(), supplier));
    }

    public static synchronized RegSupplier<Item> registerItem(ResourceLocation id, Supplier<Item> supplier) {
        registerBus();
        return new RegSupplier<>(ITEMS.register(id.getPath(), supplier));
    }

    public static synchronized RegSupplier<SimpleParticleType> registerParticle(ResourceLocation id) {
        registerBus();
        Supplier<SimpleParticleType> supplier = () -> new SimpleParticleType(true);
        return new RegSupplier<>(PARTICLES.register(id.getPath(), supplier));
    }

    public static synchronized void addAttributeRegistration(Consumer<AttributeEvent> listener) {
        registerBus();
        ATTRIBUTE_LISTENERS.add(listener);
    }

    public static synchronized void addItemsToTabsRegistration(Consumer<ItemToTabEvent> listener) {
        registerBus();
        TAB_LISTENERS.add(listener);
    }

    private static void registerBus() {
        IEventBus eventBus = CompatEventBus.get();
        if (registeredBus == eventBus) {
            return;
        }
        ENTITY_TYPES.register(eventBus);
        ITEMS.register(eventBus);
        PARTICLES.register(eventBus);
        eventBus.addListener(RegHelper::onAttributes);
        eventBus.addListener(RegHelper::onCreativeTab);
        registeredBus = eventBus;
    }

    private static synchronized void onAttributes(EntityAttributeCreationEvent event) {
        AttributeEvent wrapper = (entityType, builder) -> event.put(entityType, builder.build());
        ATTRIBUTE_LISTENERS.forEach(listener -> listener.accept(wrapper));
    }

    private static synchronized void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        ItemToTabEvent wrapper = new ItemToTabEventImpl(event);
        TAB_LISTENERS.forEach(listener -> listener.accept(wrapper));
    }

    public interface AttributeEvent {
        void register(EntityType<? extends LivingEntity> entityType, net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder);
    }

    public abstract static class ItemToTabEvent {
        public abstract void addBefore(ResourceKey<CreativeModeTab> tab, Predicate<ItemStack> anchor, ItemLike... items);
    }

    private static final class ItemToTabEventImpl extends ItemToTabEvent {
        private final BuildCreativeModeTabContentsEvent event;

        private ItemToTabEventImpl(BuildCreativeModeTabContentsEvent event) {
            this.event = event;
        }

        @Override
        public void addBefore(ResourceKey<CreativeModeTab> tab, Predicate<ItemStack> anchor, ItemLike... items) {
            if (!event.getTabKey().equals(tab)) {
                return;
            }
            MutableHashedLinkedMap<ItemStack, CreativeModeTab.TabVisibility> entries = event.getEntries();
            ItemStack anchorStack = null;
            for (var entry : entries) {
                if (anchor.test(entry.getKey())) {
                    anchorStack = entry.getKey();
                    break;
                }
            }
            for (ItemLike item : items) {
                ItemStack stack = new ItemStack(item);
                if (anchorStack == null) {
                    event.accept(stack);
                } else {
                    entries.putBefore(anchorStack, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                }
            }
        }
    }
}
