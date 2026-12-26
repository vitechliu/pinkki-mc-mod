package io.github.vitech.pinkkicore.neoforge.structure;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.vitech.pinkkicore.core.ModInfo;
import java.util.Arrays;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ReviewedStructure extends Structure {
    enum Site implements StringRepresentable {
        SURFACE, SHORE, CAVE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private static final com.mojang.serialization.MapCodec<ReviewedStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        settingsCodec(instance),
        ResourceLocation.CODEC.fieldOf("template").forGetter(s -> s.template),
        StringRepresentable.fromEnum(Site::values).fieldOf("site").forGetter(s -> s.site),
        Codec.intRange(0, 128).fieldOf("ground_layer").forGetter(s -> s.groundLayer),
        Codec.intRange(0, 32).optionalFieldOf("max_relief", 4).forGetter(s -> s.maxRelief)
    ).apply(instance, ReviewedStructure::new));

    private static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, ModInfo.ID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, ModInfo.ID);
    private static final Supplier<StructureType<ReviewedStructure>> TYPE = TYPES.register("reviewed", () -> () -> CODEC);
    static final Supplier<StructurePieceType> PIECE = PIECES.register("reviewed", () -> ReviewedPiece::new);

    private final ResourceLocation template;
    private final Site site;
    private final int groundLayer;
    private final int maxRelief;

    private ReviewedStructure(StructureSettings settings, ResourceLocation template, Site site, int groundLayer, int maxRelief) {
        super(settings);
        this.template = template;
        this.site = site;
        this.groundLayer = groundLayer;
        this.maxRelief = maxRelief;
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        PIECES.register(bus);
        ReviewedPiece.register(bus);
    }

    @Override
    public StructureType<?> type() {
        return TYPE.get();
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        // Biome tags alone also match custom dimensions that reuse Overworld biomes.
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.overworld() == null || server.overworld().getChunkSource().randomState() != ctx.randomState()) {
            return Optional.empty();
        }
        BlockPos center = ctx.chunkPos().getMiddleBlockPosition(0);
        if (site == Site.SURFACE && !canMatchSurfaceBiome(ctx, center)) return Optional.empty();
        var asset = ctx.structureTemplateManager().get(template);
        if (asset.isEmpty()) return Optional.empty();
        Vec3i size = asset.get().getSize();
        var rotations = Rotation.getShuffled(ctx.random());
        for (Rotation rotation : rotations) {
            BlockPos origin = center.subtract(new BlockPos(size.getX() / 2, 0, size.getZ() / 2).rotate(rotation));
            OptionalInt floor = switch (site) {
                case SURFACE -> surface(ctx, origin, rotation, size);
                case SHORE -> shore(ctx, origin, rotation);
                case CAVE -> cave(ctx, origin, rotation, size);
            };
            if (floor.isPresent()) {
                var start = origin.atY(floor.getAsInt() - groundLayer);
                if (start.getY() >= ctx.heightAccessor().getMinBuildHeight()
                    && start.getY() + size.getY() <= ctx.heightAccessor().getMaxBuildHeight()) {
                    return Optional.of(new GenerationStub(center.atY(floor.getAsInt() + 1), pieces ->
                        pieces.addPiece(new ReviewedPiece(ctx.structureTemplateManager(), template, start, rotation))));
                }
            }
            if (site == Site.SURFACE) break;
        }
        return Optional.empty();
    }

    private static BlockPos point(BlockPos origin, Rotation rotation, int x, int z) {
        return origin.offset(new BlockPos(x, 0, z).rotate(rotation));
    }

    private static int terrain(GenerationContext ctx, BlockPos sample, Heightmap.Types map) {
        return ctx.chunkGenerator().getBaseHeight(sample.getX(), sample.getZ(), map, ctx.heightAccessor(), ctx.randomState()) - 1;
    }

    private static NoiseColumn column(GenerationContext ctx, BlockPos sample) {
        return ctx.chunkGenerator().getBaseColumn(sample.getX(), sample.getZ(), ctx.heightAccessor(), ctx.randomState());
    }

    // The center is one of the nine samples. A valid median must lie within maxRelief
    // of it. Check every biome cell in that interval before sampling the whole footprint.
    private boolean canMatchSurfaceBiome(GenerationContext ctx, BlockPos center) {
        int y = terrain(ctx, center, Heightmap.Types.WORLD_SURFACE_WG) + 1;
        int x = QuartPos.fromBlock(center.getX());
        int z = QuartPos.fromBlock(center.getZ());
        for (int cell = QuartPos.fromBlock(y - maxRelief); cell <= QuartPos.fromBlock(y + maxRelief); cell++) {
            if (ctx.validBiome().test(ctx.biomeSource().getNoiseBiome(x, cell, z, ctx.randomState().sampler()))) return true;
        }
        return false;
    }

    private OptionalInt surface(GenerationContext ctx, BlockPos origin, Rotation rotation, Vec3i size) {
        int[] heights = new int[9];
        int i = 0;
        for (int x : new int[]{0, size.getX() / 2, size.getX() - 1}) {
            for (int z : new int[]{0, size.getZ() / 2, size.getZ() - 1}) {
                BlockPos sample = point(origin, rotation, x, z);
                int top = terrain(ctx, sample, Heightmap.Types.WORLD_SURFACE_WG);
                if (top != terrain(ctx, sample, Heightmap.Types.OCEAN_FLOOR_WG)) return OptionalInt.empty();
                heights[i++] = top;
            }
        }
        Arrays.sort(heights);
        return heights[8] - heights[0] <= maxRelief ? OptionalInt.of(heights[4]) : OptionalInt.empty();
    }

    // Sample the shore end and open-water end of p8's deck in template coordinates.
    private OptionalInt shore(GenerationContext ctx, BlockPos origin, Rotation rotation) {
        BlockPos land = point(origin, rotation, 1, 16);
        BlockPos water = point(origin, rotation, 29, 5);
        int bank = terrain(ctx, land, Heightmap.Types.WORLD_SURFACE_WG);
        int surface = terrain(ctx, water, Heightmap.Types.WORLD_SURFACE_WG);
        if (bank != terrain(ctx, land, Heightmap.Types.OCEAN_FLOOR_WG)
            || !column(ctx, water).getBlock(surface).getFluidState().is(FluidTags.WATER)
            || Math.abs(bank - surface) > 3) return OptionalInt.empty();
        return OptionalInt.of(Math.max(bank, surface + 1));
    }

    private OptionalInt cave(GenerationContext ctx, BlockPos origin, Rotation rotation, Vec3i size) {
        int lowestSurface = terrain(ctx, point(origin, rotation, size.getX() / 2, size.getZ() / 2), Heightmap.Types.OCEAN_FLOOR_WG);
        for (int x : new int[]{0, size.getX() - 1}) {
            for (int z : new int[]{0, size.getZ() - 1}) {
                lowestSurface = Math.min(lowestSurface, terrain(ctx, point(origin, rotation, x, z), Heightmap.Types.OCEAN_FLOOR_WG));
            }
        }
        // Check a continuous dry passage straddling the existing opening at local (0,3,7).
        NoiseColumn[] passage = new NoiseColumn[7];
        for (int i = 0; i < passage.length; i++) passage[i] = column(ctx, point(origin, rotation, 1 - i, 7));
        int limit = Math.min(32, lowestSurface - size.getY() + groundLayer - 5);
        for (int floor = limit; floor >= ctx.heightAccessor().getMinBuildHeight() + groundLayer + 4; floor--) {
            if (!passage[2].getBlock(floor).isSolid() || !passage[6].getBlock(floor).isSolid()) continue;
            boolean clear = true;
            for (NoiseColumn c : passage) {
                if (!c.getBlock(floor + 1).isAir() || !c.getBlock(floor + 2).isAir()) {
                    clear = false;
                    break;
                }
            }
            if (clear) {
                // A buried entrance needs an overhead rock ceiling, excluding open ravines.
                for (int roof = floor + 3; roof <= lowestSurface - 2; roof++) {
                    if (passage[2].getBlock(roof).isSolid() && passage[6].getBlock(roof).isSolid()) return OptionalInt.of(floor);
                }
            }
        }
        return OptionalInt.empty();
    }
}
