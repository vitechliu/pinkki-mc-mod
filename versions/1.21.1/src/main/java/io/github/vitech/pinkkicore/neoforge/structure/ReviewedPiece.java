package io.github.vitech.pinkkicore.neoforge.structure;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

final class ReviewedPiece extends TemplateStructurePiece {
    private static final HangingAnchor ANCHOR = new HangingAnchor();
    private static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
        DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, ModInfo.ID);
    private static final Supplier<StructureProcessorType<HangingAnchor>> ANCHOR_TYPE =
        PROCESSORS.register("hanging_anchor", () -> () -> com.mojang.serialization.MapCodec.unit(ANCHOR));

    static void register(IEventBus bus) {
        PROCESSORS.register(bus);
    }

    ReviewedPiece(StructureTemplateManager manager, ResourceLocation id, BlockPos pos, Rotation rotation) {
        super(ReviewedStructure.PIECE.get(), 0, manager, id, id.toString(), settings(rotation), pos);
    }

    ReviewedPiece(StructurePieceSerializationContext ctx, CompoundTag nbt) {
        super(ReviewedStructure.PIECE.get(), nbt, ctx.structureTemplateManager(),
            id -> settings(Rotation.valueOf(nbt.getString("Rotation"))));
    }

    private static StructurePlaceSettings settings(Rotation rotation) {
        return new StructurePlaceSettings().setRotation(rotation).setLiquidSettings(net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings.IGNORE_WATERLOGGING).setKnownShape(true)
            .setIgnoreEntities(false).addProcessor(ANCHOR);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag nbt) {
        super.addAdditionalSaveData(ctx, nbt);
        nbt.putString("Rotation", placeSettings.getRotation().name());
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox bounds) {
        // These templates have no structure-block data markers.
    }

    private static final class HangingAnchor extends StructureProcessor {
        @Override
        public StructureTemplate.StructureEntityInfo processEntity(LevelReader level, BlockPos origin,
                StructureTemplate.StructureEntityInfo local, StructureTemplate.StructureEntityInfo placed,
                StructurePlaceSettings settings, StructureTemplate template) {
            if (!placed.nbt.contains("TileX")) return placed;
            CompoundTag nbt = placed.nbt.copy();
            BlockPos attachment = placed.blockPos;
            nbt.putInt("TileX", attachment.getX());
            nbt.putInt("TileY", attachment.getY());
            nbt.putInt("TileZ", attachment.getZ());
            return new StructureTemplate.StructureEntityInfo(Vec3.atCenterOf(attachment), attachment, nbt);
        }

        @Override
        protected StructureProcessorType<?> getType() {
            return ANCHOR_TYPE.get();
        }
    }
}
