package com.github.hahahha.randomqualitycrafting.network;

import com.github.hahahha.randomqualitycrafting.RandomQualityCrafting;
import com.github.hahahha.randomqualitycrafting.container.ContainerRecastTable;
import com.github.hahahha.randomqualitycrafting.gui.GuiRecastTable;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.EntityPlayer;
import net.minecraft.Minecraft;
import net.minecraft.ResourceLocation;

public class S2COpenRecastTable implements Packet {
    public static final ResourceLocation CHANNEL = new ResourceLocation(RandomQualityCrafting.MOD_ID, "open_recast");
    private final int windowId, x, y, z;

    public S2COpenRecastTable(int windowId, int x, int y, int z) {
        this.windowId = windowId;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public S2COpenRecastTable(PacketByteBuf buf) {
        this(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeInt(windowId);
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
    }

    @Override
    public void apply(EntityPlayer player) {
        Minecraft mc = Minecraft.getMinecraft();
        ContainerRecastTable container = new ContainerRecastTable(mc.thePlayer, x, y, z);
        container.windowId = windowId;
        mc.displayGuiScreen(new GuiRecastTable(container));
        mc.thePlayer.openContainer = container;
    }

    @Override
    public ResourceLocation getChannel() {
        return CHANNEL;
    }
}