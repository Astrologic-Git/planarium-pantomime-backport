package com.astrologic.planariumbackport.common.block.tile;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.astrologic.planariumbackport.PlanariumBackport;
import com.hollingsworth.arsnouveau.common.block.tile.ModdedTile;
import com.astrologic.planariumbackport.client.renderer.PlanariumRenderingWorld;
import com.astrologic.planariumbackport.client.renderer.world.CulledStatePos;
import com.astrologic.planariumbackport.common.block.DimBoundary;
import com.hollingsworth.arsnouveau.common.block.ITickable;
import com.hollingsworth.arsnouveau.common.mixin.structure.StructureTemplateAccessor;
import com.astrologic.planariumbackport.common.network.Networking;
import com.astrologic.planariumbackport.common.network.PacketClientRequestDim;
import com.astrologic.planariumbackport.common.network.PacketUpdateDimTile;
import com.hollingsworth.arsnouveau.common.util.WorldUtil;
import com.astrologic.planariumbackport.common.world.dimension.PlanariumChunkGenerator;
import com.astrologic.planariumbackport.common.world.saved_data.DimMappingData;
import com.astrologic.planariumbackport.common.world.saved_data.JarDimData;
import com.astrologic.planariumbackport.setup.config.ServerConfig;
import com.astrologic.planariumbackport.setup.registry.BlockRegistry;
import commoble.infiniverse.api.InfiniverseAPI;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Tuple;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.common.world.ForgeChunkManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.concurrent.ConcurrentHashMap;

public class PlanariumTile extends ModdedTile implements ITickable, Nameable {

    public static DimManager dimManager = new DimManager();
    public static Map<ResourceKey<Level>, ClientDimEntry> clientTemplates = new ConcurrentHashMap<>();

    public ResourceKey<Level> key;
    public long lastUpdated = 0;
    boolean playersNearby = true;
    public Component name;


    public PlanariumTile(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
    }

    public PlanariumTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.PLANARIUM_TILE.get(), pos, state);
    }

    @Override
    public void tick() {
        if (key == null)
            return;

        if (level instanceof ServerLevel serverLevel) {
            if (level.getGameTime() % 200 == 0) {
                playersNearby = false;
                for (ServerPlayer serverPlayer : serverLevel.players()) {
                    if (worldPosition.distSqr(serverPlayer.blockPosition()) < 64 * 64) {
                        playersNearby = true;
                        break;
                    }
                }
            }
            if (!playersNearby) {
                return;
            }
            if (level.getGameTime() % ServerConfig.PLANARIUM_UPDATE_RATE.get() == 0) {
                DimManager.Entry entry1 = dimManager.getOrCreateTemplate(serverLevel, worldPosition, key);
                if (entry1 != null) {
                    // Notifies nearby players if the dimension has changed
                    if (entry1.lastUpdated > lastUpdated) {
                        lastUpdated = entry1.lastUpdated;
                        StructureTemplate template = dimManager.getTemplate(key);
                        if (template != null) {
                            Networking.sendToNearbyClient((ServerLevel) level, worldPosition, new PacketUpdateDimTile(worldPosition, template));
                        }
                    }
                }
            }
        }
    }

    public void setTemplateClientSide(StructureTemplate template) {
        if (level.isClientSide && key != null) {
            ArrayList<CulledStatePos> statePos = new ArrayList<>();
            var palette = ((StructureTemplateAccessor) template).getPalettes().get(0);
            for (StructureTemplate.StructureBlockInfo blockInfo : palette.blocks()) {
                statePos.add(new CulledStatePos(blockInfo.state(), blockInfo.pos(), blockInfo.nbt()));
            }
            PlanariumTile.clientTemplates.put(key, new ClientDimEntry(template, statePos, level.getGameTime(), new PlanariumRenderingWorld(this.level, statePos)));
            this.lastUpdated = level.getGameTime();
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateBlock();
    }


    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        // Checks if the client is up to date with this template compared to
        if (level.isClientSide) {
            if (key != null && (!clientTemplates.containsKey(key) || clientTemplates.get(key).lastUpdated < lastUpdated)) {
                Networking.sendToServer(new PacketClientRequestDim(worldPosition));
            }
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (key != null) {
            tag.putString("key", key.location().toString());
        }
        if (name != null) {
            tag.putString("name", name.getString());
        }

        tag.putLong("lastUpdated", lastUpdated);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("key"))
            key = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("key")));
        if (tag.contains("name")) {
            this.name = Component.literal(tag.getString("name"));
        }
        lastUpdated = tag.getLong("lastUpdated");
    }

    public @Nullable StructureTemplate getTemplate() {
        if (key == null) {
            return null;
        }
        if (level.isClientSide) {
            var entry = PlanariumTile.clientTemplates.get(key);
            return entry == null ? null : entry.template();
        } else {
            return PlanariumTile.dimManager.getTemplate(key);
        }
    }

    public void setName(Component name) {
        this.name = name;
        if (level instanceof ServerLevel serverLevel) {
            if (name == null) {
                this.key = null;
                this.lastUpdated = serverLevel.getGameTime();
                updateBlock();
            } else {
                this.setDimension(name.getString(), serverLevel);
            }
        }
    }

    @Override
    public @Nullable Component getCustomName() {
        return name;
    }


    public ServerLevel setDimension(String dimName, ServerLevel serverLevel) {
        Tuple<ServerLevel, DimManager.Entry> dimension = dimManager.getOrCreateLevel(dimName, serverLevel, worldPosition);
        DimMappingData.Entry dimData = DimMappingData.from(serverLevel).getOrCreateByName(dimName);
        this.key = ResourceKey.create(Registries.DIMENSION, dimData.key());
        this.name = Component.literal(dimName);
        var managerEntry = dimension.getB();
        if (managerEntry != null) {
            lastUpdated = managerEntry.lastUpdated;
        } else {
            lastUpdated = serverLevel.getGameTime();
        }
        updateBlock();
        if (managerEntry != null) {
            Networking.sendToNearbyClient((ServerLevel) level, worldPosition, new PacketUpdateDimTile(worldPosition, managerEntry.template));
        }
        return dimension.getA();
    }

    public void sendEntityTo(Entity entity) {
        if (key != null && level instanceof ServerLevel serverLevel) {
            ServerLevel dimLevel = level.getServer().getLevel(key);
            if (dimLevel == null) {
                return;
            }
            // Ensure we are not already in another jar dimension, preventing players from getting trapped between two jars
            DimMappingData dimMappingData = DimMappingData.from(serverLevel);
            JarDimData jarData = JarDimData.from(dimLevel);
            if (entity instanceof ServerPlayer && dimMappingData.getByKey(level.dimension().location()) == null) {
                jarData.setEnteredFrom(entity.getUUID(), GlobalPos.of(level.dimension(), entity.blockPosition()), entity.getRotationVector());
            }
            BlockPos spawnPos = jarData.getSpawnPos();
            if (entity instanceof ServerPlayer player) {
                if (ModList.get().isLoaded("immersive_portals")
                        && PlanariumTeleportCoordinator.begin(player, dimLevel, spawnPos, entity.getYRot(), entity.getXRot())) {
                    return;
                }
                player.teleportTo(dimLevel, spawnPos.getX() + 0.5, spawnPos.getY() + 1, spawnPos.getZ() + 0.5, entity.getYRot(), entity.getXRot());
            } else {
                entity.changeDimension(dimLevel, new ITeleporter() {
                    @Override
                    public Entity placeEntity(Entity moved, ServerLevel currentWorld, ServerLevel destinationWorld, float yaw, Function<Boolean, Entity> repositionEntity) {
                        Entity placed = repositionEntity.apply(false);
                        placed.teleportTo(spawnPos.getX() + 0.5, spawnPos.getY() + 1, spawnPos.getZ() + 0.5);
                        return placed;
                    }
                });
            }
        }
    }

    @Override
    public Component getName() {
        return name == null ? Component.translatable("block.planarium_backport.planarium") : name;
    }

    public static class ClientDimEntry {
        private final StructureTemplate template;
        private List<CulledStatePos> statePosList;
        private final long lastUpdated;
        private final PlanariumRenderingWorld fakeRenderingWorld;
        private boolean needsCulled;

        public ClientDimEntry(StructureTemplate template, List<CulledStatePos> statePosList, long lastUpdated, PlanariumRenderingWorld fakeRenderingWorld) {
            this.template = template;
            this.statePosList = statePosList == null ? null : List.copyOf(statePosList);
            this.lastUpdated = lastUpdated;
            this.fakeRenderingWorld = fakeRenderingWorld;
            needsCulled = true;
        }

        // Record-like accessors for compatibility
        public StructureTemplate template() {
            return template;
        }

        public List<CulledStatePos> statePosList() {
            return statePosList;
        }

        public long lastUpdated() {
            return lastUpdated;
        }

        public PlanariumRenderingWorld fakeRenderingWorld() {
            return fakeRenderingWorld;
        }

        public boolean needsCulled() {
            return needsCulled;
        }

        public void setCulledStates(List<CulledStatePos> culledStates) {
            needsCulled = false;
            this.statePosList = culledStates;
        }
    }

    public static class DimManager {
        public Map<ResourceKey<Level>, Entry> entries = new ConcurrentHashMap<>();

        public static void onBlockBroken(BlockEvent.BreakEvent event) {
            if (event.getLevel() instanceof ServerLevel level && WorldUtil.isOfWorldType(level, PlanariumBackport.DIMENSION_TYPE_KEY)) {
                boolean insideJar = PlanariumChunkGenerator.innerBox.contains(event.getPos().getX() + 0.5, event.getPos().getY(), event.getPos().getZ() + 0.5);
                if (insideJar) {
                    PlanariumTile.dimManager.markDirty(level.dimension());
                }
                if (event.getState().getBlock() instanceof DimBoundary && !insideJar) {
                    DimBoundary.playerAttemptedBreak(level, event.getPlayer());
                    event.setCanceled(true);
                }
            }
        }

        public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
            if (event.getLevel() instanceof ServerLevel level && WorldUtil.isOfWorldType(level, PlanariumBackport.DIMENSION_TYPE_KEY)) {
                PlanariumTile.dimManager.markDirty(level.dimension());
            }
        }

        public Tuple<ServerLevel, Entry> getOrCreateLevel(String dimName, ServerLevel serverLevel, BlockPos ownerPos) {
            DimMappingData.Entry dimEntry = DimMappingData.from(serverLevel.getServer().overworld()).getOrCreateByName(dimName);
            var dimKey = ResourceKey.create(Registries.DIMENSION, dimEntry.key());
            return getOrCreateLevel(serverLevel, dimKey, ownerPos);
        }

        public Tuple<ServerLevel, Entry> getOrCreateLevel(ServerLevel serverLevel, ResourceKey<Level> key, BlockPos ownerPos) {
            var newLevel = InfiniverseAPI.get().getOrCreateLevel(serverLevel.getServer(), key, () -> {
                return createDimension(serverLevel.getServer());
            });
            var entry = getOrCreateTemplate(serverLevel, ownerPos, key);

            return new Tuple<>(newLevel, entry);
        }

        public static LevelStem createDimension(MinecraftServer server) {
            return new LevelStem(getDimensionTypeHolder(server), new PlanariumChunkGenerator(server));
        }

        public static Holder<DimensionType> getDimensionTypeHolder(MinecraftServer server) {
            return server.registryAccess() // get dynamic registries
                    .registryOrThrow(Registries.DIMENSION_TYPE)
                    .getHolderOrThrow(PlanariumBackport.DIMENSION_TYPE_KEY);
        }

        public StructureTemplate getTemplate(ResourceKey<Level> key) {
            var entry = entries.get(key);
            if (entry == null) {
                return null;
            }
            return entry.template;
        }

        public Entry getOrCreateTemplate(ServerLevel serverLevel, BlockPos worldPosition, ResourceKey<Level> key) {
            Entry entry = entries.get(key);
            if (entry == null) {
                StructureTemplate template = loadTemplate(serverLevel, worldPosition, key);
                if (template == null) {
                    return null;
                }
                entries.put(key, new Entry(template, false, serverLevel.getGameTime()));
                return entries.get(key);
            }

            if (!entry.dirty && entry.template != null) {
                return entry;
            }
            StructureTemplate template = loadTemplate(serverLevel, worldPosition, key);
            if (template == null) {
                return null;
            }
            entries.put(key, new Entry(template, false, serverLevel.getGameTime()));
            return entries.get(key);
        }

        private StructureTemplate loadTemplate(ServerLevel serverLevel, BlockPos worldPosition, ResourceKey<Level> key) {
            ServerLevel dimLevel = serverLevel.getServer().getLevel(key);
            if (dimLevel == null) {
                return null;
            }
            BlockPos pos = new BlockPos(0, 1, 0);
            Vec3i size = new Vec3i(32, 31, 32);
            forceTemplateChunks(dimLevel, worldPosition, true);
            try {
                StructureTemplate template = new StructureTemplate();
                template.fillFromWorld(dimLevel, pos, size, true, Blocks.AIR);
                return template;
            } finally {
                forceTemplateChunks(dimLevel, worldPosition, false);
            }
        }

        private void forceTemplateChunks(ServerLevel dimLevel, BlockPos worldPosition, boolean load) {
            for (int x = 0; x <= 1; x++) {
                for (int z = 0; z <= 1; z++) {
                    ForgeChunkManager.forceChunk(dimLevel, PlanariumBackport.MOD_ID, worldPosition, x, z, load, false);
                }
            }
        }

        public void markDirty(ResourceKey<Level> key) {
            if (entries.containsKey(key)) {
                entries.put(key, new Entry(entries.get(key).template, true));
            }
        }

        public record Entry(StructureTemplate template, boolean dirty, long lastUpdated) {
            public Entry(StructureTemplate template, boolean dirty) {
                this(template, dirty, 0L);
            }
        }
    }
}
