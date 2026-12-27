package pigcart.puddleflood;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import pigcart.puddleflood.duck.BlockTickDuck;

import java.io.IOException;
import java.io.InputStream;

import static pigcart.puddleflood.PuddleFlood.PUDDLE_BLOCK;
import static pigcart.puddleflood.config.ConfigManager.config;

public class ClientBlockPlacementUtil extends BlockPlacementUtil {

    static NativeImage puddleMap;
    static {
        try {
            puddleMap = loadTexture(VersionUtil.getId("textures/puddles.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /// Positions sampled per visited chunk. Every changed block makes its section re-mesh, so samples
    /// are saved up and spent on one chunk at a time instead of being scattered over many chunks.
    private static final int BATCH_SIZE = 32;
    /// How far from the player indoor puddles (from drips, potions etc.) are evaporated
    private static final int INDOOR_RANGE = 32;

    private static final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private static int pendingCollection = 0;
    private static int pendingEvaporation = 0;

    public static void tick(Level level) {
        if (level.isRaining()) {
            pendingEvaporation = 0;
            pendingCollection += Math.max(0, config.collectionSpeed);
            for (; pendingCollection >= BATCH_SIZE; pendingCollection -= BATCH_SIZE) {
                collectInRandomChunk(level);
            }
        } else {
            pendingCollection = 0;
            pendingEvaporation += Math.max(0, config.evaporationSpeed);
            for (; pendingEvaporation >= BATCH_SIZE; pendingEvaporation -= BATCH_SIZE) {
                evaporateInRandomChunk(level);
                evaporateInRandomSection(level);
            }
        }
    }

    private static void collectInRandomChunk(Level level) {
        Position center = net.minecraft.client.Minecraft.getInstance().player.position();
        int chunkX = randomSectionCoord(level, center.x(), config.range);
        int chunkZ = randomSectionCoord(level, center.z(), config.range);
        if (!level.hasChunk(chunkX, chunkZ)) return;
        for (int i = 0; i < BATCH_SIZE; i++) {
            if (moveToRandomSurface(level, chunkX, chunkZ).isAir() && shouldCollectAt(level, pos)) {
                level.setBlock(pos, PUDDLE_BLOCK.getStateAt(pos, level), 0);
            }
        }
    }

    private static void evaporateInRandomChunk(Level level) {
        Position center = net.minecraft.client.Minecraft.getInstance().player.position();
        int chunkX = randomSectionCoord(level, center.x(), config.range);
        int chunkZ = randomSectionCoord(level, center.z(), config.range);
        if (!level.hasChunk(chunkX, chunkZ)) return;
        for (int i = 0; i < BATCH_SIZE; i++) {
            ((BlockTickDuck) moveToRandomSurface(level, chunkX, chunkZ)).puddleflood_clientRandomTick(level, pos);
        }
    }

    private static void evaporateInRandomSection(Level level) {
        Position center = net.minecraft.client.Minecraft.getInstance().player.position();
        int sectionX = randomSectionCoord(level, center.x(), INDOOR_RANGE);
        int sectionY = randomSectionCoord(level, center.y(), INDOOR_RANGE);
        int sectionZ = randomSectionCoord(level, center.z(), INDOOR_RANGE);
        int minY = sectionY << 4;
        if (level.isOutsideBuildHeight(minY) || !level.hasChunk(sectionX, sectionZ)) return;
        LevelChunk chunk = level.getChunk(sectionX, sectionZ);
        // only checks the section's palette, so sections without puddles cost next to nothing
        if (!chunk.getSection(chunk.getSectionIndex(minY)).maybeHas(state -> state.is(PUDDLE_BLOCK))) return;
        for (int i = 0; i < BATCH_SIZE; i++) {
            pos.set((sectionX << 4) + level.random.nextInt(16),
                    minY + level.random.nextInt(16),
                    (sectionZ << 4) + level.random.nextInt(16));
            ((BlockTickDuck) level.getBlockState(pos)).puddleflood_clientRandomTick(level, pos);
        }
    }

    private static int randomSectionCoord(Level level, double center, int range) {
        return Mth.floor(level.random.triangle(center, range)) >> 4;
    }

    /// moves `pos` to just above the highest block of a random column in the chunk
    private static BlockState moveToRandomSurface(Level level, int chunkX, int chunkZ) {
        int x = (chunkX << 4) + level.random.nextInt(16);
        int z = (chunkZ << 4) + level.random.nextInt(16);
        pos.set(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        return level.getBlockState(pos);
    }

    /// expects an air block on top of the heightmap. Ordered so the biome lookup comes after the cheap checks
    private static boolean shouldCollectAt(Level level, BlockPos pos) {
        boolean rainPuddle = config.doRainPuddles && withinPuddleThreshold(level, pos);
        if (!rainPuddle && !(config.doFloods && pos.getY() == level.getSeaLevel())) return false;
        if (!isFlatSurface(level, pos)) return false;
        Holder<Biome> biome = level.getBiome(pos);
        return VersionUtil.getPrecipitationAt(level, biome, pos) == Biome.Precipitation.RAIN
                && (rainPuddle || !biome.is(Biomes.BEACH));
    }

    public static boolean withinPuddleThreshold(Level level, BlockPos pos) {
        int x = Mth.abs(pos.getX() % puddleMap.getWidth());
        int z = Mth.abs(pos.getZ() % puddleMap.getHeight());
        int puddleLevel = VersionUtil.getBlue(VersionUtil.getPixel(puddleMap, x, z));
        return puddleLevel < (level.isThundering() ? config.stormLevel : config.rainLevel);
    }

    public static NativeImage loadTexture(ResourceLocation location) throws IOException {
        return loadTexture(net.minecraft.client.Minecraft.getInstance().getResourceManager().getResourceOrThrow(location));
    }

    public static NativeImage loadTexture(Resource resource) throws IOException {
        InputStream inputStream = resource.open();
        NativeImage nativeImage;
        try {
            nativeImage = NativeImage.read(inputStream);
        } catch (Throwable owo) {
            try {
                inputStream.close();
            } catch (Throwable uwu) {
                owo.addSuppressed(uwu);
            }
            throw owo;
        }
        inputStream.close();
        return nativeImage;
    }
}
