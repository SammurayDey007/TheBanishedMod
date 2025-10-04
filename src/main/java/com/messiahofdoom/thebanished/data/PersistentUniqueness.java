package com.messiahofdoom.thebanished.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.HashMap;

public class PersistentUniqueness extends PersistentState {

    private HashMap<Identifier, Integer> numCrafted = new HashMap<>();

    private static final String PERSISTENCE_ID = "thebanished:persistent_uniqueness";

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        for(Identifier id: numCrafted.keySet()) {
            nbt.putInt(id.toString(), numCrafted.get(id));
        }
        return nbt;
    }

    public static PersistentUniqueness createFromNbt(NbtCompound nbt) {
        PersistentUniqueness out = new PersistentUniqueness();
        for(String s: nbt.getKeys()) {
            if(s.matches("^.+:.+$")) {
                out.numCrafted.put(new Identifier(s), nbt.getInt(s));
            }
        }
        return out;
    }

    public static PersistentUniqueness getServerUniqueness(MinecraftServer server) {
        ServerWorld world = server.getWorld(World.OVERWORLD);
        if(world == null) return new PersistentUniqueness();

        return world.getPersistentStateManager().getOrCreate(PersistentUniqueness::createFromNbt, PersistentUniqueness::new, PERSISTENCE_ID);
    }

    public void increaseNumCrafted(Identifier id) {
        numCrafted.put(id, numCrafted.getOrDefault(id, 0) + 1);
        markDirty();
    }

    public boolean canCraft(Identifier id, int maxCrafts) {
        return numCrafted.getOrDefault(id, 0).intValue() < maxCrafts;
    }

}
