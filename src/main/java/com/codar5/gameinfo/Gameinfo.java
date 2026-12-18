package com.codar5.gameinfo;

import com.codar5.gameinfo.network.DamageNumberPayload;
import com.codar5.gameinfo.network.FurnaceDataPayload;
import com.codar5.gameinfo.network.GameInfoNetwork;
import com.codar5.gameinfo.network.SlimeChunkSyncPayload;
import com.codar5.gameinfo.util.SlimeChunkUtil;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Map;
import java.util.WeakHashMap;

public class Gameinfo implements ModInitializer {

    private static final Map<LivingEntity, Float> PRE_HIT_HEALTH = new WeakHashMap<>();

    @Override
    public void onInitialize() {
        GameInfoNetwork.registerPayloads();

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            PRE_HIT_HEALTH.put(entity, entity.getHealth());
            return true;
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
            PRE_HIT_HEALTH.remove(entity);
            if (blocked || damage <= 0.0f) return;
            sendDamageNumber(entity, damage);
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            Float preHealth = PRE_HIT_HEALTH.remove(entity);
            if (preHealth == null || preHealth <= 0.0f) return;
            sendDamageNumber(entity, preHealth);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!(player.level() instanceof ServerLevel level)) continue;
                if (player.tickCount % 10 != 0) continue;

                BlockPos center = player.blockPosition();
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -3, -6), center.offset(6, 3, 6))) {
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if (blockEntity instanceof AbstractFurnaceBlockEntity furnace) {
                        GameInfoNetwork.sendToPlayer(player, new FurnaceDataPayload(
                                pos.immutable(),
                                furnace.getItem(0).copy(),
                                furnace.getItem(1).copy(),
                                furnace.getItem(2).copy()
                        ));
                    }
                }

                int chunkX = center.getX() >> 4;
                int chunkZ = center.getZ() >> 4;
                boolean slime = SlimeChunkUtil.isSlimeChunk(level.getSeed(), chunkX, chunkZ);
                GameInfoNetwork.sendToPlayer(player, new SlimeChunkSyncPayload(chunkX, chunkZ, slime));
            }
        });
    }

    private static void sendDamageNumber(LivingEntity entity, float damage) {
        if (!(entity.level() instanceof ServerLevel level)) return;

        double x = entity.getX() + (level.getRandom().nextDouble() - 0.5) * 0.3;
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ() + (level.getRandom().nextDouble() - 0.5) * 0.3;
        DamageNumberPayload payload = new DamageNumberPayload(x, y, z, damage);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= 1024.0) {
                GameInfoNetwork.sendToPlayer(player, payload);
            }
        }
    }
}
