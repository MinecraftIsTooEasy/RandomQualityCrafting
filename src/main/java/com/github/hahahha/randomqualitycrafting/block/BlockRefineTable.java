package com.github.hahahha.randomqualitycrafting.block;

import com.github.hahahha.randomqualitycrafting.container.ContainerRefineTable;
import com.github.hahahha.randomqualitycrafting.network.PacketHandler;
import net.minecraft.Container;
import net.minecraft.Material;
import net.minecraft.ServerPlayer;

public class BlockRefineTable extends AbstractRqcTableBlock {

    public BlockRefineTable(int id, Material material) {
        super(id, material, "refineTable", "refine_table");
    }

    @Override
    protected Container createContainer(ServerPlayer player, int x, int y, int z) {
        return new ContainerRefineTable(player, x, y, z);
    }

    @Override
    protected void sendOpenPacket(ServerPlayer serverPlayer, int windowId, int x, int y, int z) {
        PacketHandler.sendOpenRefineTablePacket(serverPlayer, windowId, x, y, z);
    }
}
