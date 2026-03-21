package com.github.hahahha.randomqualitycrafting.network;

import com.github.hahahha.randomqualitycrafting.container.ContainerRecastTable;
import com.github.hahahha.randomqualitycrafting.container.ContainerRefineTable;
import com.github.hahahha.randomqualitycrafting.gui.GuiRecastTable;
import com.github.hahahha.randomqualitycrafting.gui.GuiRefineTable;
import net.minecraft.Minecraft;
import net.minecraft.Packet100OpenWindow;
import net.minecraft.ServerPlayer;

public class PacketHandler {
    public static final String RECAST_WINDOW_TITLE = "RQC.RecastTable";
    public static final String REFINE_WINDOW_TITLE = "RQC.RefineTable";

    public static void sendOpenRecastTablePacket(ServerPlayer player, int windowId, int x, int y, int z) {
        sendOpenTablePacket(player, windowId, RECAST_WINDOW_TITLE, x, y, z);
    }

    public static boolean handleOpenRecastTablePacket(Packet100OpenWindow packet) {
        return handleOpenWorkbenchPacket(packet);
    }

    public static void sendOpenRefineTablePacket(ServerPlayer player, int windowId, int x, int y, int z) {
        sendOpenTablePacket(player, windowId, REFINE_WINDOW_TITLE, x, y, z);
    }

    public static boolean handleOpenWorkbenchPacket(Packet100OpenWindow packet) {
        if (packet == null) {
            return false;
        }
        if (packet.inventoryType != Packet100OpenWindow.TYPE_WORKBENCH) {
            return false;
        }
        if (!RECAST_WINDOW_TITLE.equals(packet.windowTitle) && !REFINE_WINDOW_TITLE.equals(packet.windowTitle)) {
            return false;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return false;
        }

        return openClientTable(mc, packet);
    }

    private static void sendOpenTablePacket(ServerPlayer player, int windowId, String title, int x, int y, int z) {
        Packet100OpenWindow packet = new Packet100OpenWindow(
                windowId,
                Packet100OpenWindow.TYPE_WORKBENCH,
                title,
                9,
                true
        ).setCoords(x, y, z);
        player.playerNetServerHandler.sendPacketToPlayer(packet);
    }

    private static boolean openClientTable(Minecraft mc, Packet100OpenWindow packet) {
        if (RECAST_WINDOW_TITLE.equals(packet.windowTitle)) {
            ContainerRecastTable container = new ContainerRecastTable(mc.thePlayer, packet.x, packet.y, packet.z);
            container.windowId = packet.windowId;
            mc.thePlayer.openContainer = container;
            mc.displayGuiScreen(new GuiRecastTable(container));
            return true;
        }
        if (REFINE_WINDOW_TITLE.equals(packet.windowTitle)) {
            ContainerRefineTable container = new ContainerRefineTable(mc.thePlayer, packet.x, packet.y, packet.z);
            container.windowId = packet.windowId;
            mc.thePlayer.openContainer = container;
            mc.displayGuiScreen(new GuiRefineTable(container));
            return true;
        }
        return false;
    }
}
