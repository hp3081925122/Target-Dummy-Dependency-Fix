package org.hp.target_dummy_dependency_fix.compat.platform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.hp.target_dummy_dependency_fix.compat.CompatEventBus;
import org.hp.target_dummy_dependency_fix.compat.misc.RegSupplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RegHelper {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "dummmmmmy");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "dummmmmmy");
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, "dummmmmmy");
    private static final List<Consumer<AttributeEvent>> ATTRIBUTE_LISTENERS = new ArrayList<>();
    private static final List<Consumer<ItemToTabEvent>> TAB_LISTENERS = new ArrayList<>();
    private static IEventBus registeredBus;

    private RegHelper() {
    }

    public static synchronized <T extends net.minecraft.world.entity.Entity> RegSupplier<EntityType<T>> registerEntityType(Identifier id, Supplier<EntityType<T>> supplier) {
        registerBus();
        return new RegSupplier<>(ENTITY_TYPES.register(id.getPath(), supplier));
    }

    public static synchronized <T extends net.minecraft.world.entity.Entity> RegSupplier<EntityType<T>> registerEntityType(Identifier id, EntityType.Builder<T> builder) {
        registerBus();
        return new RegSupplier<>(ENTITY_TYPES.register(id.getPath(), key ->
                builder.build(ResourceKey.create(Registries.ENTITY_TYPE, key))));
    }

    public static synchronized RegSupplier<Item> registerItem(Identifier id, Supplier<Item> supplier) {
        registerBus();
        return new RegSupplier<>(ITEMS.register(id.getPath(), supplier));
    }

    // 按 26.1.2 目标模组的接口约定创建带注册键的物品属性。
    public static synchronized RegSupplier<Item> registerItem(Identifier id, Function<Item.Properties, Item> factory) {
        registerBus();
        return new RegSupplier<>(ITEMS.register(id.getPath(), key -> factory.apply(
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key)))));
    }

    public static synchronized RegSupplier<SimpleParticleType> registerParticle(Identifier id) {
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

    public static synchronized void startRegisteringFor(Object bus) {
        if (!(bus instanceof IEventBus eventBus)) {
            throw new IllegalArgumentException("Expected a NeoForge mod event bus");
        }
        registerBus(eventBus);
    }

    private static void registerBus() {
        registerBus(CompatEventBus.get());
    }

    private static void registerBus(IEventBus eventBus) {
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

    // 保持目标模组字节码要求的接口签名。
    public interface ItemToTabEvent {
        void addBefore(ResourceKey<CreativeModeTab> tab, Predicate<ItemStack> anchor, ItemLike... items);
    }

    private static final class ItemToTabEventImpl implements ItemToTabEvent {
        private final BuildCreativeModeTabContentsEvent event;

        private ItemToTabEventImpl(BuildCreativeModeTabContentsEvent event) {
            this.event = event;
        }

        @Override
        public void addBefore(ResourceKey<CreativeModeTab> tab, Predicate<ItemStack> anchor, ItemLike... items) {
            if (!event.getTabKey().equals(tab)) {
                return;
            }
            ItemStack anchorStack = null;
            for (ItemStack entry : event.getParentEntries()) {
                if (anchor.test(entry)) {
                    anchorStack = entry;
                    break;
                }
            }
            for (ItemLike item : items) {
                ItemStack stack = new ItemStack(item);
                if (anchorStack == null) {
                    event.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                } else {
                    event.insertBefore(anchorStack, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                }
            }
        }
    }
}
