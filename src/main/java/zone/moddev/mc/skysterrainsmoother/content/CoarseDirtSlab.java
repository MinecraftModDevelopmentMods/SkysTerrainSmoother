package zone.moddev.mc.skysterrainsmoother.content;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.ModList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import zone.moddev.mc.skysbuildingpieces.api.BuildingPiecesApi;
import zone.moddev.mc.skysterrainsmoother.SkysTerrainSmoother;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import zone.moddev.mc.skysgrassslabs.init.ModBlocks;
import zone.moddev.mc.skysgrassslabs.item.ShovelSupport;

/** Retains the old coarse-soil slab without turning it into spreading dirt. */
public final class CoarseDirtSlab extends SlabBlock {
    private static final String ADDON = "skysterrainsmootherbop";
    public static final String BLOCK_ID = ADDON + ":dirt_slab_00";
    private static final Identifier SAVED_BLOCK = Identifier.parse(BLOCK_ID);
    private static final Identifier SAVED_ITEM = Identifier.fromNamespaceAndPath(ADDON, "coarse_dirt_slab");
    private static final DefaultArtifactVersion TRANSFER_VERSION = new DefaultArtifactVersion("0.1.4.2603002");
    private static CoarseDirtSlab slab;
    private static Item item;

    private static boolean oldAddonOwnsSlab() {
        // Allow players to update Terrain Smoother before updating the optional add-on.
        return ModList.get().getModContainerById(ADDON)
                .map(mod -> mod.getModInfo().getVersion().compareTo(TRANSFER_VERSION) < 0)
                .orElse(false);
    }

    public static SlabBlock registeredBlock() {
        Block block = BuiltInRegistries.BLOCK.getValue(SAVED_BLOCK);
        if (!(block instanceof SlabBlock registered)) {
            throw new IllegalStateException("Missing the saved coarse dirt slab: " + SAVED_BLOCK);
        }
        return registered;
    }

    public static void register(RegisterEvent event) {
        if (oldAddonOwnsSlab()) {
            return;
        }
        event.register(Registries.BLOCK, registry -> {
            slab = new CoarseDirtSlab();
            registry.register(SAVED_BLOCK, slab);
        });
        event.register(Registries.ITEM, registry -> {
            registry.register(SAVED_BLOCK, new BlockItem(slab, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, SAVED_BLOCK))));
            item = new BlockItem(slab, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, SAVED_ITEM))) {
                @Override
                public Component getName(ItemStack stack) {
                    return Component.translatable("pieces.skysterrainsmootherbop.slab",
                            Component.translatable(Blocks.COARSE_DIRT.getDescriptionId()));
                }
            };
            registry.register(SAVED_ITEM, item);
            BuildingPiecesApi.registerStateItems(slab, state -> item);
        });
    }

    public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (item != null && CreativeModeTabs.BUILDING_BLOCKS.equals(event.getTabKey())) {
            event.accept(item);
        }
    }

    CoarseDirtSlab() {
        this(Properties.of().mapColor(MapColor.DIRT).strength(.5f).sound(SoundType.GRAVEL)
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.parse(BLOCK_ID)))
                .noOcclusion().randomTicks());
    }

    private CoarseDirtSlab(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.SNOWY, false));
    }

    public static void flatten(PlayerInteractEvent.RightClickBlock event) {
        ItemStack shovel = event.getItemStack();
        if (!ShovelSupport.isShovel(shovel) || event.getFace() == Direction.DOWN) {
            return;
        }

        var world = event.getLevel();
        BlockPos position = event.getPos();
        BlockState state = world.getBlockState(position);
        if (slab == null || !state.is(slab) || state.getValue(WATERLOGGED) || !world.isEmptyBlock(position.above())) {
            return;
        }

        var player = event.getEntity();
        if (!world.mayInteract(player, position) || !player.mayUseItemAt(position, event.getFace(), shovel)
                || event.getHand() == InteractionHand.MAIN_HAND
                        && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS)
                        && !player.isSecondaryUseActive()) {
            return;
        }

        BlockState path = state.getValue(TYPE) == SlabType.DOUBLE
                ? Blocks.DIRT_PATH.defaultBlockState()
                : ModBlocks.PATH_SLAB.get().defaultBlockState()
                        .setValue(TYPE, state.getValue(TYPE)).setValue(WATERLOGGED, false);
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, position, shovel);
        }
        shovel.hurtAndBreak(1, player, event.getHand().asEquipmentSlot());
        world.setBlock(position, path, Block.UPDATE_ALL_IMMEDIATE);
        world.playSound(player, position, SoundEvents.SHOVEL_FLATTEN.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        world.gameEvent(GameEvent.BLOCK_CHANGE, position, GameEvent.Context.of(player, path));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @Override
    public Item asItem() {
        // Registry reloads can otherwise select the old palette's hidden recovery item.
        // Placement, picking and drops must keep using the playable coarse-dirt slab.
        return item == null ? super.asItem() : item;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.SNOWY);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        if (state.getValue(TYPE) == SlabType.DOUBLE) {
            return Blocks.COARSE_DIRT.defaultBlockState();
        }
        return state.setValue(BlockStateProperties.SNOWY, snowy(context.getLevel(), context.getClickedPos()));
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks,
            BlockPos position, Direction facing, BlockPos neighbourPosition, BlockState neighbour,
            RandomSource random) {
        return super.updateShape(state, world, ticks, position, facing, neighbourPosition, neighbour, random)
                .setValue(BlockStateProperties.SNOWY, snowy(world, position));
    }

    @Override
    public void randomTick(BlockState state, ServerLevel world, BlockPos position, RandomSource random) {
        tick(state, world, position, random);
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos position, RandomSource random) {
        if (!world.isClientSide()) {
            BlockState updated = state.setValue(BlockStateProperties.SNOWY, snowy(world, position));
            if (updated != state) {
                world.setBlock(position, updated, 2 | 16);
            }
        }
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos position, Direction face,
            BlockState plant) {
        if (state.getValue(WATERLOGGED) || state.getValue(TYPE) != SlabType.TOP || face != Direction.UP) {
            return TriState.FALSE;
        }
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        TriState support = coarseDirt.canSustainPlant(world, position, face, plant);
        if (!support.isDefault() || !(world instanceof LevelReader level)) {
            return support;
        }
        // Let the plant check the original soil without replacing the slab in the world.
        LevelReader soil = new PlantSoilView(level, position, coarseDirt);
        return plant.canSurvive(soil, position.above()) ? TriState.TRUE : TriState.FALSE;
    }

    private static boolean snowy(BlockGetter world, BlockPos position) {
        if (readState(world, position.above()).is(net.minecraft.tags.BlockTags.SNOW)) {
            return true;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbour = position.relative(direction);
            BlockState state = readState(world, neighbour);
            if (state.is(net.minecraft.tags.BlockTags.SNOW) || state.isCollisionShapeFullBlock(world, neighbour)
                    && readState(world, neighbour.above()).is(net.minecraft.tags.BlockTags.SNOW)) {
                return true;
            }
        }
        return world instanceof LevelReader reader
                && reader.getBiome(position).value().coldEnoughToSnow(position, reader.getSeaLevel())
                && reader.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                        position.getX(), position.getZ()) <= position.getY() + 1
                && reader.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, position.above()) < 10;
    }

    private static BlockState readState(BlockGetter world, BlockPos position) {
        if (world instanceof LevelReader reader && !reader.hasChunk(position.getX() >> 4, position.getZ() >> 4)) {
            return Blocks.AIR.defaultBlockState();
        }
        return world.getBlockState(position);
    }
}
