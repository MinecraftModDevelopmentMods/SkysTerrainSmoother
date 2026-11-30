package zone.moddev.mc.skysterrainsmoother.internal;

import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import zone.moddev.mc.skysbuildingpieces.api.BuildingPiecesApi;
import zone.moddev.mc.skysgrassslabs.init.ModBlocks;
import zone.moddev.mc.skysterrainsmoother.SkysTerrainSmoother;
import zone.moddev.mc.skysterrainsmoother.api.*;

/** Registers known natural surfaces without treating ores or decorative blocks as terrain. */
public final class BuiltInMaterials {
    private static final String[] ROCKS = { "basalt", "rhyolite", "basaltic_glass", "scoria", "tuff", "pumice",
            "pegmatite", "diabase", "gabbro", "peridotite", "shale", "conglomerate", "dolomite", "limestone",
            "siltstone", "rock_salt", "chert", "gypsum", "chalk", "marble", "slate", "schist", "gneiss", "phyllite",
            "amphibolite", "hornfels", "quartzite", "novaculite" };

    private BuiltInMaterials() {
    }

    public static void register() {
        vanilla("grass", Blocks.GRASS.getDefaultState(), true, ModBlocks.GRASS_SLAB.getDefaultState());
        vanilla("dirt", Blocks.DIRT.getStateFromMeta(0), false, ModBlocks.DIRT_SLAB.getDefaultState());
        vanilla("dirt_coarse", Blocks.DIRT.getStateFromMeta(1), false, null);
        vanilla("dirt_podzol", Blocks.DIRT.getStateFromMeta(2), false, null);
        vanilla("dirt_mycelium", Blocks.MYCELIUM.getDefaultState(), false, null);
        vanilla("clay", Blocks.CLAY.getDefaultState(), false, null);
        vanilla("ice", Blocks.ICE.getDefaultState(), false, null);
        for (net.minecraft.item.EnumDyeColor colour : net.minecraft.item.EnumDyeColor.values()) {
            vanilla("stained_hardened_clay_" + colour.getName(),
                    Blocks.STAINED_HARDENED_CLAY.getStateFromMeta(colour.getMetadata()), false, null);
        }
        vanilla("stone", Blocks.STONE.getStateFromMeta(0), false, null);
        vanilla("granite", Blocks.STONE.getStateFromMeta(1), false, null);
        vanilla("diorite", Blocks.STONE.getStateFromMeta(3), false, null);
        vanilla("andesite", Blocks.STONE.getStateFromMeta(5), false, null);
        vanilla("sandstone", Blocks.SANDSTONE.getStateFromMeta(0), false, null);
        vanilla("red_sandstone", Blocks.RED_SANDSTONE.getStateFromMeta(0), false, null);
        vanilla("hardened_clay", Blocks.HARDENED_CLAY.getDefaultState(), false, null);

        vanilla("snow", Blocks.SNOW.getDefaultState(), false, null);
        vanilla("packed_ice", Blocks.PACKED_ICE.getDefaultState(), false, null);
        TerrainSmoothingApi.registerMaterial(new TerrainMaterial(new ResourceLocation("minecraft", "gravel"),
                Collections.singleton(Blocks.GRAVEL.getDefaultState()),
                zone.moddev.mc.skysterrainsmoother.content.SandContent.gravelSlab.getDefaultState(),
                null, null, false, null));

        for (int variant = 0; variant < 2; variant++) {
            TerrainSmoothingApi.registerMaterial(new TerrainMaterial(
                    new ResourceLocation("minecraft", variant == 0 ? "sand" : "red_sand"),
                    Collections.singleton(Blocks.SAND.getStateFromMeta(variant)),
                    zone.moddev.mc.skysterrainsmoother.content.SandContent.slab.getStateFromMeta(variant * 2 + 1), null,
                    null, false, null));
        }
        if (!SkysTerrainSmoother.mineralogy || !Loader.isModLoaded("mineralogy")) {
            return;
        }

        int count = 0;
        int missing = 0;

        for (String rock : ROCKS) {
            ResourceLocation fullId = new ResourceLocation("mineralogy", rock);
            ResourceLocation slabId = new ResourceLocation("mineralogy", rock + "_slab");

            if (!Block.REGISTRY.containsKey(fullId) || !Block.REGISTRY.containsKey(slabId)) {
                ++missing;
                continue;
            }

            IBlockState slab = bottom(Block.REGISTRY.getObject(slabId).getDefaultState());

            TerrainSmoothingApi.registerMaterial(new TerrainMaterial(fullId,
                    Collections.singleton(Block.REGISTRY.getObject(fullId).getDefaultState()), slab,
                    mineralogyShapes(fullId.toString(), BuildingPiecesApi.TerrainShape.STEP),
                    mineralogyShapes(fullId.toString(), BuildingPiecesApi.TerrainShape.CORNER), false,
                    null));
            ++count;
        }

        SkysTerrainSmoother.logger.info(
                "Mineralogy smoothing: {} natural rocks available, {} unavailable slab forms skipped", count, missing);
    }

    private static void vanilla(String name, IBlockState source, boolean grass, IBlockState slab) {
        String material = "minecraft:" + name;

        if (slab == null) {
            slab = BuildingPiecesApi.bottomPiece(material, BuildingPiecesApi.TerrainShape.SLAB, EnumFacing.NORTH);
        }

        IBlockState[] steps = new IBlockState[4];
        IBlockState[] corners = new IBlockState[4];

        EnumFacing[] directions = { EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST };

        for (int directionIndex = 0; directionIndex < 4; ++directionIndex) {
            steps[directionIndex] = BuildingPiecesApi.bottomPiece(material, BuildingPiecesApi.TerrainShape.STEP,
                    directions[directionIndex]);
            corners[directionIndex] = BuildingPiecesApi.bottomPiece(material, BuildingPiecesApi.TerrainShape.CORNER,
                    directions[directionIndex]);
        }

        TerrainSmoothingApi
                .registerMaterial(new TerrainMaterial(new ResourceLocation(material), Collections.singleton(source),
                        slab, steps, corners, grass, grass ? Blocks.DIRT.getDefaultState() : null));
    }

    private static IBlockState[] mineralogyShapes(String material, BuildingPiecesApi.TerrainShape shape) {
        EnumFacing[] directions = { EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST };
        IBlockState[] pieces = new IBlockState[directions.length];
        for (int direction = 0; direction < directions.length; direction++) {
            pieces[direction] = BuildingPiecesApi.bottomPiece(material, shape, directions[direction]);
            if (pieces[direction] == null) {
                // A missing optional form still falls back to the native slab.
                return null;
            }
        }
        return pieces;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static IBlockState bottom(IBlockState state) {
        for (IProperty property : state.getPropertyKeys()) {
            if (property.getName().equals("facing") && property.getAllowedValues().contains(EnumFacing.UP)) {
                return state.withProperty(property, EnumFacing.UP);
            }
        }

        throw new IllegalStateException("Unsupported Mineralogy slab orientation property: " + state);
    }
}
