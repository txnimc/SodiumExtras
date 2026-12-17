package toni.sodiumextras.feature;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import toni.sodiumextras.ExtrasConfig;

/** Entities and block entities further away than the configured distance are not rendered, unless whitelisted. */
public final class Culling {
    private static final Map<Object, Boolean> WHITELISTED = new IdentityHashMap<>();
    private static int revision = -1;

    private Culling() {
    }

    /** "namespace:path" or "namespace:*" entries. */
    public static boolean matches(List<String> list, String namespace, String path) {
        for (String item : list) {
            int colon = item.indexOf(':');
            if (colon != namespace.length() || !item.startsWith(namespace)) continue;
            String rest = item.substring(colon + 1);
            if (rest.equals("*") || rest.equals(path)) return true;
        }
        return false;
    }

    private static boolean whitelisted(Object type, boolean entity) {
        if (revision != ExtrasConfig.revision) {
            WHITELISTED.clear();
            revision = ExtrasConfig.revision;
        }
        Boolean known = WHITELISTED.get(type);
        if (known != null) return known;
        boolean result = false;
        if (entity) {
            var key = BuiltInRegistries.ENTITY_TYPE.getKey((net.minecraft.world.entity.EntityType<?>) type);
            result = key != null && matches(ExtrasConfig.entityWhitelist.get(), key.getNamespace(), key.getPath());
        } else {
            var key = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey((net.minecraft.world.level.block.entity.BlockEntityType<?>) type);
            result = key != null && matches(ExtrasConfig.tileEntityWhitelist.get(), key.getNamespace(), key.getPath());
        }
        WHITELISTED.put(type, result);
        return result;
    }

    private static boolean within(double dx, double dy, double dz, int maxHeight, int maxDistanceSquared) {
        return Math.abs(dy - 4) < maxHeight && dx * dx + dz * dz < maxDistanceSquared;
    }

    /** True: do not render this entity. */
    public static boolean cullEntity(Entity entity, double cameraX, double cameraY, double cameraZ) {
        if (!ExtrasConfig.entityDistanceCulling.get() || entity == null) return false;
        if (within(entity.getX() - cameraX, cameraY - entity.getY(), entity.getZ() - cameraZ,
            ExtrasConfig.entityCullingDistanceY.get(), ExtrasConfig.entityCullingDistanceX.get())) return false;
        if (whitelisted(entity.getType(), true)) return false;
        Stats.count("entity_culled");
        return true;
    }

    /** True: do not render this block entity. */
    public static boolean cullBlockEntity(BlockEntity blockEntity, Vec3 camera) {
        if (!ExtrasConfig.tileEntityDistanceCulling.get() || blockEntity == null || camera == null) return false;
        var pos = blockEntity.getBlockPos();
        if (within(pos.getX() - camera.x, camera.y - pos.getY(), pos.getZ() - camera.z,
            ExtrasConfig.tileEntityCullingDistanceY.get(), ExtrasConfig.tileEntityCullingDistanceX.get())) return false;
        // beacon and end gateway beams are meant to be seen from far away
        if (blockEntity instanceof net.minecraft.world.level.block.entity.BeaconBlockEntity
            || blockEntity instanceof net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity) {
            Stats.count("beam_kept");
            return false;
        }
        if (whitelisted(blockEntity.getType(), false)) return false;
        Stats.count("block_entity_culled");
        return true;
    }
}
