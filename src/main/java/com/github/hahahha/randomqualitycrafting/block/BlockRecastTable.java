package com.github.hahahha.randomqualitycrafting.block;

import com.github.hahahha.randomqualitycrafting.container.ContainerRecastTable;
import com.github.hahahha.randomqualitycrafting.network.S2COpenRecastTable;
import net.minecraft.*;

import java.lang.reflect.Field;

public class BlockRecastTable extends BlockDirectional {
    private Icon iconTop;
    private Icon iconBottom;
    private Icon iconSide;
    private Icon iconFront;

    public BlockRecastTable(int id, Material material) {
        super(id, material, new BlockConstants());
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(0.1f);
        setResistance(10.0f);
        setStepSound(Block.soundMetalFootstep);
        setUnlocalizedName("recastTable");
        setTextureName("randomqualitycrafting:recast_table/front");
    }

    @Override
    public void registerIcons(IconRegister register) {
        this.iconTop = register.registerIcon("randomqualitycrafting:recast_table/top");
        this.iconBottom = register.registerIcon("randomqualitycrafting:recast_table/bottom");
        this.iconSide = register.registerIcon("randomqualitycrafting:recast_table/side");
        this.iconFront = register.registerIcon("randomqualitycrafting:recast_table/front");
    }

    @Override
    public Icon getIcon(int side, int metadata) {
        if (side == 1) return iconTop;
        if (side == 0) return iconBottom;
        return side == metadata ? iconFront : iconSide;
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return this.getDirectionFacingStandard6(metadata, false);
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        if (direction == EnumDirection.NORTH) return 2;
        if (direction == EnumDirection.SOUTH) return 3;
        if (direction == EnumDirection.WEST) return 4;
        if (direction == EnumDirection.EAST) return 5;
        return -1;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        if (world.isRemote) return true;
        if (!(player instanceof ServerPlayer)) return false;

        ServerPlayer serverPlayer = (ServerPlayer) player;
        try {
            Field field = ServerPlayer.class.getDeclaredField("currentWindowId");
            field.setAccessible(true);
            int windowId = field.getInt(serverPlayer);
            int newWindowId = windowId + 1;
            field.setInt(serverPlayer, newWindowId);

            ContainerRecastTable container = new ContainerRecastTable(serverPlayer, x, y, z);
            container.windowId = newWindowId;
            serverPlayer.openContainer = container;
            moddedmite.rustedironcore.network.Network.sendToClient(serverPlayer, new S2COpenRecastTable(newWindowId, x, y, z));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 0;
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 2 && metadata <= 5;
    }
}