package dev.modai.friend;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Регистрация типа сущности друга и его атрибутов. */
public final class FriendRegistry {

    public static final ResourceKey<EntityType<?>> FRIEND_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(FriendMod.MOD_ID, "friend"));

    public static final EntityType<FriendEntity> FRIEND = Registry.register(
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,
            FRIEND_KEY.identifier(),
            EntityType.Builder.of(FriendEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .build(FRIEND_KEY));

    private FriendRegistry() {}

    public static void register() {
        FabricDefaultAttributeRegistry.register(FRIEND, FriendEntity.createAttributes());
    }
}
