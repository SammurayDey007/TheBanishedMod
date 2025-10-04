package com.messiahofdoom.thebanished.block.entity;

import com.messiahofdoom.thebanished.block.TheBanishedBlocks;
import com.messiahofdoom.thebanished.recipe.ForgeRecipe;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.CommandBossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Supplier;

public class ForgeOfDestinyBlockEntity extends BlockEntity {

    public static final int MAX_STACK_COUNT = 9;
    public DefaultedList<ItemStack> stacks = DefaultedList.ofSize(MAX_STACK_COUNT, ItemStack.EMPTY);
    private static final Identifier PROGRESS_BAR_ID = new Identifier("thebanished", "forge_timer");

    public ItemStack craftResult = ItemStack.EMPTY;
    public int maxCraftTime = -1;
    public int craftTime = -1;
    private CommandBossBar progressBar = null;

    private boolean isBreaking = false;

    public ForgeOfDestinyBlockEntity(BlockPos pos, BlockState state) {
        super(TheBanishedBlocks.FORGE_ENTITY, pos, state);
    }

    public int firstEmptySlot() {
        for(int i = 0; i < MAX_STACK_COUNT; ++i) {
            if(stacks.get(i).isEmpty()) return i;
        }
        return -1;
    }

    public int stackCount() {
        for(int i = 0; i < MAX_STACK_COUNT; ++i) {
            if(stacks.get(i).isEmpty()) return i;
        }
        return MAX_STACK_COUNT;
    }

    public boolean insertItem(Supplier<ItemStack> supplier) {
        int i = firstEmptySlot();
        if(i >= 0) {
            stacks.set(i, supplier.get());
            markDirty();
            world.updateListeners(pos, world.getBlockState(pos), world.getBlockState(pos), 0);
            return true;
        }
        return false;
    }

    public void onEntityCollided(World world, BlockPos pos, BlockState state, Entity entity) {
        if(!isActive()){
            if(entity instanceof ItemEntity item) {
                insertItem(() -> {
                    ItemStack stack = item.getStack().copy();
                    item.getStack().setCount(stack.getCount() - 1);
                    if(item.getStack().isEmpty()) item.discard();
                    stack.setCount(1);
                    return stack;
                });
            }
        }
    }

    public void removeLastStack(World world, double x, double y, double z) {
        if (!isActive()){
            for(int i = MAX_STACK_COUNT - 1; i >= 0; --i){
                if(stacks.get(i).isEmpty())continue;
                ItemStack stack = removeStack(i, 1);
                world.spawnEntity(new ItemEntity(world, x, y, z, stack));
                markDirty();
                world.updateListeners(pos, world.getBlockState(pos), world.getBlockState(pos), 0);
                break;
            }
        }
    }

    public void readNbt(NbtCompound nbt){
        super.readNbt(nbt);
        this.stacks = DefaultedList.ofSize(MAX_STACK_COUNT, ItemStack.EMPTY);
        Inventories.readNbt(nbt, this.stacks);
        if(nbt.contains("max_craft_time")) maxCraftTime = nbt.getInt("max_craft_time");
        if(nbt.contains("craft_time")) craftTime = nbt.getInt("craft_time");
        if(nbt.contains("result_stack")) craftResult = ItemStack.fromNbt(nbt.getCompound("result_stack"));
    }


    protected void writeNbt (NbtCompound nbt){
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, this.stacks);
        nbt.putInt("max_craft_time", maxCraftTime);
        nbt.putInt("craft_time", craftTime);
        NbtCompound result = new NbtCompound();
        craftResult.writeNbt(result);
        nbt.put("result_stack", result);
    }

    public ItemStack removeStack(int slot, int amount) {
        if(amount > 0 && slot >= 0 && slot < MAX_STACK_COUNT && !stacks.get(slot).isEmpty()) {
            return stacks.get(slot).copyAndEmpty();
        }
        return ItemStack.EMPTY;
    }

    @Override
    public @Nullable Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    public boolean tryStartCraft() {
        if(!hasWorld() || world.isClient) return false;

        SimpleInventory inv = new SimpleInventory(MAX_STACK_COUNT);
        for(int i = 0; i < MAX_STACK_COUNT; ++i) {
            if(!stacks.get(i).isEmpty())inv.setStack(i, stacks.get(i));
        }

        Optional<ForgeRecipe> match = getWorld().getRecipeManager().getFirstMatch(ForgeRecipe.ForgeRecipeType.INSTANCE, inv, world);

        if(match.isPresent()) {
            ForgeRecipe r = match.get();
            maxCraftTime = r.craftTime;
            craftResult = r.craft(null, null);
            craftTime = 0;
            MinecraftServer server = world.getServer();
            if(server != null) {
                progressBar = server.getBossBarManager().add(PROGRESS_BAR_ID, Text.literal("Crafting ").append(craftResult.getName()).append(Text.literal(" - " + maxCraftTime / 20 + "s left")));
                progressBar.setColor(BossBar.Color.PURPLE);
                progressBar.setStyle(BossBar.Style.PROGRESS);
                for(ServerPlayerEntity player: server.getPlayerManager().getPlayerList()) {
                    progressBar.addPlayer(player);
                }
            }
            markDirty();
            world.updateListeners(pos, world.getBlockState(pos), world.getBlockState(pos), 0);
            r.increaseNumCrafted(world);
            return true;
        }

        return false;
    }

    public boolean isActive(){
        return craftTime >= 0;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ForgeOfDestinyBlockEntity entity) {
        if(world.isClient) return;
        MinecraftServer server = world.getServer();
        if(entity.isActive()) {
            entity.craftTime++;
            if(entity.craftTime >= entity.maxCraftTime) {
                if(server != null) server.getPlayerManager().broadcast(Text.literal("The crafting of the legendary ").append(entity.craftResult.getName()).append(Text.literal(" has finished.")), false);
                world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.BLOCKS, 1.0F, 1.0F);
                ItemEntity item = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 2.5, pos.getZ() + 0.5, entity.craftResult.copyAndEmpty(), 0, 0, 0);
                item.setNoGravity(true);
                world.spawnEntity(item);
                entity.craftTime = -1;
                entity.maxCraftTime = -1;
                for(int i = 0; i < MAX_STACK_COUNT; ++i) {
                    entity.removeStack(i, 1);
                }
                if(entity.progressBar != null) {
                    entity.resetBar(server, entity.progressBar);
                    entity.progressBar = null;
                }
                entity.markDirty();
                world.updateListeners(pos, world.getBlockState(pos), world.getBlockState(pos), 0);

            }
            else {
                if(entity.progressBar != null) {
                    if(entity.craftTime % 20 == 0) {
                        entity.progressBar.setName(Text.literal("Crafting ").append(entity.craftResult.getName()).append(Text.literal(" - " + (entity.maxCraftTime - entity.craftTime) / 20 + "s left")));
                    }
                    entity.progressBar.setPercent((float)entity.craftTime / entity.maxCraftTime);
                }
            }

            if (world.getTime() % 80L == 0L) {
                world.playSound(null, pos, SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    private void resetBar(MinecraftServer server, CommandBossBar bar) {
        if(bar != null) {
            bar.clearPlayers();
            server.getBossBarManager().remove(bar);
        }
    }

    public void onBreak(World world, BlockPos pos) {
        if(isBreaking) return;
        isBreaking = true;
        for(int x = -1; x <= 1; ++x) {
            for(int y = 0; y <= 1; ++y) {
                for(int z = -1; z <= 1; ++z) {
                    world.setBlockState(pos.add(x, y, z), Blocks.AIR.getDefaultState());
                }
            }
        }
    }

}
