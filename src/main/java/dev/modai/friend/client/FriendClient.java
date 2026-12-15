package dev.modai.friend.client;

import dev.modai.friend.FriendRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/** Клиентская часть: привязывает рендер к типу сущности друга. */
public class FriendClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(FriendRegistry.FRIEND, FriendRenderer::new);
    }
}
