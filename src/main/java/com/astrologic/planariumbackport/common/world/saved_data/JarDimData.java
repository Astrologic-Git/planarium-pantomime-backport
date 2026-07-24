package com.astrologic.planariumbackport.common.world.saved_data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec2;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JarDimData extends SavedData {
    private Map<UUID, RotPos> enteredFrom = new HashMap<>();
    private BlockPos spawnPos = new BlockPos(7, 2, 7);


    public void setEnteredFrom(UUID uuid, GlobalPos pos, Vec2 rot) {
        enteredFrom.put(uuid, new RotPos(pos, rot));
        setDirty();
    }

    public @Nullable RotPos getEnteredFrom(UUID uuid) {
        return enteredFrom.get(uuid);
    }

    public void setSpawnPos(BlockPos pos) {
        this.spawnPos = pos;
        setDirty();
    }

    public BlockPos getSpawnPos() {
        return spawnPos;
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag) {
        ListTag entries = new ListTag();
        for (var entry : enteredFrom.entrySet()) {
            CompoundTag value = new CompoundTag();
            value.putUUID("uuid", entry.getKey());
            value.putString("dimension", entry.getValue().pos().dimension().location().toString());
            value.putLong("pos", entry.getValue().pos().pos().asLong());
            value.putFloat("xRot", entry.getValue().rot().x);
            value.putFloat("yRot", entry.getValue().rot().y);
            entries.add(value);
        }
        compoundTag.put("enteredFrom", entries);
        compoundTag.putLong("spawnPos", spawnPos.asLong());
        return compoundTag;
    }

    public static JarDimData load(CompoundTag compoundTag) {
        JarDimData data = new JarDimData();
        ListTag entries = compoundTag.getList("enteredFrom", 10);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag value = entries.getCompound(i);
            ResourceKey<Level> dimension = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, new ResourceLocation(value.getString("dimension")));
            data.enteredFrom.put(value.getUUID("uuid"), new RotPos(GlobalPos.of(dimension, BlockPos.of(value.getLong("pos"))), new Vec2(value.getFloat("xRot"), value.getFloat("yRot"))));
        }
        if (compoundTag.contains("spawnPos")) {
            data.spawnPos = BlockPos.of(compoundTag.getLong("spawnPos"));
        }
        return data;
    }

    public static JarDimData from(ServerLevel level) {
        return level.getDataStorage()
                .computeIfAbsent(JarDimData::load, JarDimData::new, "jar_data");
    }

    public record RotPos(GlobalPos pos, Vec2 rot) {

    }

}
