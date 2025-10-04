package com.messiahofdoom.thebanished.block.block;


import com.messiahofdoom.thebanished.block.TheBanishedBlocks;
import com.messiahofdoom.thebanished.block.entity.ForgeOfDestinyBlockEntity;
import com.messiahofdoom.thebanished.item.SmithingHammerItem;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Optional;

public class ForgeOfDestinyBlock extends BlockWithEntity {
    public ForgeOfDestinyBlock(Settings settings) {
        super(settings);
    }

    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    public ForgeOfDestinyBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ForgeOfDestinyBlockEntity(pos, state);
    }

    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof ForgeOfDestinyBlockEntity forgeEntity) {
            ItemStack stack = player.getStackInHand(hand);
            if(stack.isEmpty()) {
                forgeEntity.removeLastStack(world, player.getX(), player.getY(), player.getZ());
                return ActionResult.SUCCESS;
            }
            if (stack.getItem() instanceof SmithingHammerItem) {
                if (forgeEntity.tryStartCraft()) {
                    world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    if(player.getServer() != null) {
                        player.getServer().getPlayerManager().broadcast(Text.literal("The crafting of the legendary ").append(forgeEntity.craftResult.getName()).append(" has begun."), false);
                    }
                } else {
                    player.sendMessage(Text.literal("Please look at the recipes and try again if you are sure you have the right items. \uD83D\uDC80 \uD83D\uDC80 \uD83D\uDC80"), false);
                }
            }
        }
        return ActionResult.PASS;
    }

    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if(world.isClient())return;
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof ForgeOfDestinyBlockEntity forgeEntity) {
            forgeEntity.onEntityCollided(world, pos, state, entity);
        }
    }


    @Override
    public boolean isShapeFullCube(BlockState state, BlockView world, BlockPos pos) {
        return false;
    }

    @Override
    public boolean isCullingShapeFullCube(BlockState state, BlockView world, BlockPos pos) {
        return false;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        super.randomDisplayTick(state, world, pos, random);

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof ForgeOfDestinyBlockEntity forgeEntity) {
            if (!forgeEntity.isActive()) return;
        }
        else return;

        Vec3d center = Vec3d.ofCenter(pos);


        double blocks = 10;
        double offsetRad = Math.toRadians(360 / blocks);
        int numSpirals = 4;
        double helixRad = Math.toRadians(360.0 / numSpirals);
        for(int i = 0; i < numSpirals; ++i) {
            for(double d = 0; d < 100; d += 0.25) {
                double offsetY = 1.5 + d;

                double offsetX = Math.sin(d * offsetRad + helixRad * i);
                double offsetZ = Math.cos(d * offsetRad + helixRad * i);

                world.addParticle(
                        new DustParticleEffect(new Vector3f(1, 1, 1), 1.0f),
                        center.x + offsetX,
                        center.y + offsetY,
                        center.z + offsetZ,
                        0,
                        0,
                        0
                );
            }
        }

        int count = 20 + random.nextInt(30);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            double radius = 0.5 + random.nextDouble() * 1.5;
            double speed = 0.01 + random.nextDouble() * 0.05;

            double offsetX = Math.cos(angle) * radius;
            double offsetZ = Math.sin(angle) * radius;
            double offsetY = random.nextDouble() * 2;

            double motionX = -offsetX * speed;
            double motionZ = -offsetZ * speed;

            float r, g, b;
            if (random.nextBoolean()) {
                r = 0.6f; g = 0.1f; b = 0.7f;
            } else {
                r = 1.0f; g = 0.84f; b = 0.0f;
            }

            world.addParticle(
                    new DustParticleEffect(new Vector3f(r, g, b), 1.0f),
                    center.x + offsetX,
                    center.y + offsetY,
                    center.z + offsetZ,
                    motionX,
                    0,
                    motionZ
            );
        }
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, TheBanishedBlocks.FORGE_ENTITY, ForgeOfDestinyBlockEntity::tick);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof ForgeOfDestinyBlockEntity forgeEntity) {
            forgeEntity.onBreak(world, pos);
        }
        super.onBreak(world, pos, state, player);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        for(int x = -1; x <= 1; ++x) {
            for(int y = 0; y <= 1; ++y) {
                for(int z = -1; z <= 1; ++z) {
                    if(x == 0 && y == 0 && z == 0) continue;
                    world.setBlockState(pos.add(x, y, z), TheBanishedBlocks.FORGE_OF_DESTINY_DUMMY.getDefaultState().with(ForgeOfDestinyDummyBlock.xOff, x + 1).with(ForgeOfDestinyDummyBlock.yOff, y).with(ForgeOfDestinyDummyBlock.zOff, z + 1));
                }
            }
        }
    }

    public static class ForgeOfDestinyDummyBlock extends Block {

        public static final IntProperty xOff = IntProperty.of("x_off", 0, 2);
        public static final IntProperty yOff = IntProperty.of("y_off", 0, 1);
        public static final IntProperty zOff = IntProperty.of("z_off", 0, 2);

        private static final VoxelShape SHAPE = createCuboidShape(0.1, 0.1, 0.1, 15.9, 15.9, 15.9);

        //3 * 2 * 3
        private static final VoxelShape[][][] SHAPES = new VoxelShape[3][][];


        public ForgeOfDestinyDummyBlock(Settings settings) {
            super(settings);
            setDefaultState(getDefaultState().with(xOff, 0).with(yOff, 0).with(zOff, 0));
            for(int x = 0; x < 3; ++x) {
                SHAPES[x] = new VoxelShape[2][];
                for(int y = 0; y < 2; ++y) {
                    SHAPES[x][y] = new VoxelShape[3];
                    for(int z = 0; z < 3; ++z) {
                        double minX = x == 0 ? 12 : 0;
                        double maxX = x == 2 ? 4 : 16;
                        double maxY = y == 0 ? 16 : 8;
                        double minZ = z == 0 && y == 0 ? 8 : z == 0 ? 0.1 : 0;
                        double maxZ = z == 2 && y == 0 ? 8 : 15.9;
                        SHAPES[x][y][z] = createCuboidShape(minX, 0, minZ, maxX, maxY, maxZ);
                    }
                }
            }
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(xOff, yOff, zOff);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            Optional<Integer> propX = state.getOrEmpty(xOff);
            Optional<Integer> propY = state.getOrEmpty(yOff);
            Optional<Integer> propZ = state.getOrEmpty(zOff);
            return SHAPES[propX.orElse(1)][propY.orElse(0)][propZ.orElse(1)];
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            Optional<Integer> propX = state.getOrEmpty(xOff);
            Optional<Integer> propY = state.getOrEmpty(yOff);
            Optional<Integer> propZ = state.getOrEmpty(zOff);
            return SHAPES[propX.orElse(1)][propY.orElse(0)][propZ.orElse(1)];
        }



        @Override
        public boolean isShapeFullCube(BlockState state, BlockView world, BlockPos pos) {
            return false;
        }

        @Override
        public boolean isCullingShapeFullCube(BlockState state, BlockView world, BlockPos pos) {
            return false;
        }

        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if(world.isClient())return;

            Optional<Integer> propX = state.getOrEmpty(xOff);
            Optional<Integer> propY = state.getOrEmpty(yOff);
            Optional<Integer> propZ = state.getOrEmpty(zOff);

            if(propX.isPresent() && propY.isPresent() && propZ.isPresent()) {
                BlockPos newPos = pos.add(-propX.get() + 1, -propY.get(), -propZ.get() + 1);
                BlockState newState = world.getBlockState(newPos);
                if(newState.getBlock() instanceof ForgeOfDestinyBlock forge) {
                    forge.onEntityCollision(newState, world, newPos, entity);
                }
            }
        }

        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }

        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (world.isClient) return ActionResult.SUCCESS;

            Optional<Integer> propX = state.getOrEmpty(xOff);
            Optional<Integer> propY = state.getOrEmpty(yOff);
            Optional<Integer> propZ = state.getOrEmpty(zOff);

            if(propX.isPresent() && propY.isPresent() && propZ.isPresent()) {
                BlockPos newPos = pos.add(-propX.get() + 1, -propY.get(), -propZ.get() + 1);
                BlockState newState = world.getBlockState(newPos);
                if(newState.getBlock() instanceof ForgeOfDestinyBlock forge) {
                    BlockHitResult newHit = new BlockHitResult(hit.getPos(), hit.getSide(), newPos, hit.isInsideBlock());
                    return forge.onUse(newState, world, newPos, player, hand, newHit);
                }
            }
            return ActionResult.PASS;
        }

        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            Optional<Integer> propX = state.getOrEmpty(xOff);
            Optional<Integer> propY = state.getOrEmpty(yOff);
            Optional<Integer> propZ = state.getOrEmpty(zOff);

            if(propX.isPresent() && propY.isPresent() && propZ.isPresent()) {
                BlockPos newPos = pos.add(-propX.get() + 1, -propY.get(), -propZ.get() + 1);
                BlockEntity entity = world.getBlockEntity(newPos);
                if (entity instanceof ForgeOfDestinyBlockEntity forgeEntity) {
                    forgeEntity.onBreak(world, newPos);
                }
            }
            super.onBreak(world, pos, state, player);
        }
    }

}


