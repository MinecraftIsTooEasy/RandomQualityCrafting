package com.github.hahahha.randomqualitycrafting.block;

import com.github.hahahha.randomqualitycrafting.container.ContainerRecastTable;
import com.github.hahahha.randomqualitycrafting.network.PacketHandler;
import net.minecraft.Container;
import net.minecraft.Material;
import net.minecraft.ServerPlayer;

public class BlockRecastTable extends AbstractRqcTableBlock {

    public BlockRecastTable(int id, Material material) {
        super(id, material, "recastTable", "recast_table");
    }

    @Override
    protected Container createContainer(ServerPlayer player, int x, int y, int z) {
        return new ContainerRecastTable(player, x, y, z);
    }

    @Override
    protected void sendOpenPacket(ServerPlayer serverPlayer, int windowId, int x, int y, int z) {
        PacketHandler.sendOpenRecastTablePacket(serverPlayer, windowId, x, y, z);
    }
}
