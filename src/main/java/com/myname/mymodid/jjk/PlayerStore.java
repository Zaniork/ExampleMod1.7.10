package com.myname.mymodid.jjk;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/**
 * Guarda o progresso de cada jogador no save do mundo (por UUID).
 * Nao depende de ExtendedEntityProperties: sobrevive a morte, logout,
 * viagem de dimensao e reinicio do servidor.
 */
public class PlayerStore extends WorldSavedData {

    public static final String ID = "jjk_player_store";

    private final HashMap<String, PlayerData> players = new HashMap<String, PlayerData>();

    public PlayerStore() {
        super(ID);
    }

    public PlayerStore(String name) {
        super(name);
    }

    public static PlayerStore get(World world) {
        if (world == null) return null;
        PlayerStore store = (PlayerStore) world.mapStorage.loadData(PlayerStore.class, ID);
        if (store == null) {
            store = new PlayerStore();
            world.mapStorage.setData(ID, store);
        }
        return store;
    }

    public PlayerData find(String uuid) {
        return players.get(uuid);
    }

    public PlayerData getOrCreate(String uuid) {
        PlayerData d = players.get(uuid);
        if (d == null) {
            d = new PlayerData(null);
            players.put(uuid, d);
            markDirty();
        }
        return d;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        players.clear();
        int count = nbt.getInteger("count");
        for (int i = 0; i < count; i++) {
            String key = "p" + i;
            if (!nbt.hasKey(key)) continue;
            NBTTagCompound tag = nbt.getCompoundTag(key);
            String uuid = tag.getString("uuid");
            if (uuid == null || uuid.length() == 0) continue;
            PlayerData d = new PlayerData(null);
            d.loadNBTData(tag);
            players.put(uuid, d);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger("count", players.size());
        int i = 0;
        Iterator<Map.Entry<String, PlayerData>> it = players.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, PlayerData> entry = it.next();
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("uuid", entry.getKey());
            entry.getValue().saveNBTData(tag);
            nbt.setTag("p" + i, tag);
            i++;
        }
    }
}
