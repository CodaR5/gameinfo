package com.codar5.gameinfo;

import com.codar5.gameinfo.network.DamageNumberPayload;
import com.codar5.gameinfo.network.FurnaceDataPayload;
import com.codar5.gameinfo.network.GameInfoNetwork;
import com.codar5.gameinfo.network.SlimeChunkSyncPayload;
import com.codar5.gameinfo.util.SlimeChunkUtil;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

public class Gameinfo implements ModInitializer {

    @Override
    public void onInitialize() {
        GameInfoNetwork.registerPayloads();

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
            if (blocked || damage <= 0.0f) return;
            if (!(entity.level() instanceof ServerLevel level)) return;

            double x = entity.getX() + (level.getRandom().nextDouble() - 0.5) * 0.3;
            double y = entity.getY() + entity.getBbHeight() * 0.5;
            double z = entity.getZ() + (level.getRandom().nextDouble() - 0.5) * 0.3;
            DamageNumberPayload payload = new DamageNumberPayload(x, y, z, damage);
            for (ServerPlayer sp : level.players()) {
                if (sp.distanceToSqr(x, y, z) <= 1024.0) {
                    GameInfoNetwork.sendToPlayer(sp, payload);
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                if (!(sp.level() instanceof ServerLevel level)) continue;

                BlockPos center = sp.blockPosition();
                BlockPos min = center.offset(-6, -3, -6);
                BlockPos max = center.offset(6, 3, 6);
                for (BlockPos p : BlockPos.betweenClosed(min, max)) {
                    BlockEntity be = level.getBlockEntity(p);
                    if (be instanceof AbstractFurnaceBlockEntity f) {
                        GameInfoNetwork.sendToPlayer(sp, new FurnaceDataPayload(
                                p.immutable(),
                                f.getItem(0).copy(),
                                f.getItem(1).copy(),
                                f.getItem(2).copy()
                        ));
                    }
                }

                if (sp.tickCount % 10 == 0) {
                    BlockPos bp = sp.blockPosition();
                    int cx = bp.getX() >> 4;
                    int cz = bp.getZ() >> 4;
                    long seed = level.getSeed();
                    boolean isSlime = SlimeChunkUtil.isSlimeChunk(seed, cx, cz);
                    GameInfoNetwork.sendToPlayer(sp,
                            new SlimeChunkSyncPayload(cx, cz, isSlime));
                }
            }
        });
    }
}