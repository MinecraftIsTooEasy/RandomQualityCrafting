package com.github.hahahha.randomqualitycrafting.block;

import com.github.hahahha.randomqualitycrafting.FeatureGate;
import com.github.hahahha.randomqualitycrafting.util.WindowIdAllocator;
import net.minecraft.Block;
import net.minecraft.BlockDirectional;
import net.minecraft.BlockConstants;
import net.minecraft.Container;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumDirection;
import net.minecraft.EnumFace;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Material;
import net.minecraft.ServerPlayer;
import net.minecraft.World;

public abstract class AbstractRqcTableBlock extends BlockDirectional {
    private Icon iconTop;
    private Icon iconBottom;
    private Icon iconSide;
    private Icon iconFront;
    private final String textureFolder;

    protected AbstractRqcTableBlock(int id, Material material, String unlocalizedName, String textureFolder) {
        super(id, material, new BlockConstants());
        this.textureFolder = textureFolder;
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(0.1f);
        setResistance(10.0f);
        setStepSound(Block.soundMetalFootstep);
        setUnlocalizedName(unlocalizedName);
        setTextureName("randomqualitycrafting:" + textureFolder + "/front");
    }

    @Override
    public void registerIcons(IconRegister register) {
        String prefix = "randomqualitycrafting:" + this.textureFolder;
        this.iconTop = register.registerIcon(prefix + "/top");
        this.iconBottom = register.registerIcon(prefix + "/bottom");
        this.iconSide = register.registerIcon(prefix + "/side");
        this.iconFront = register.registerIcon(prefix + "/front");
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
        if (!FeatureGate.isRecastEnabled()) return false;
        if (player.isDead) return false;
        if (!(player instanceof ServerPlayer)) return false;

        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (serverPlayer.openContainer != serverPlayer.inventoryContainer) {
            serverPlayer.closeScreen();
        }

        int windowId = WindowIdAllocator.allocate(serverPlayer);
        if (windowId <= 0) return false;

        Container container = createContainer(serverPlayer, x, y, z);
        if (container == null) return false;

        container.windowId = windowId;
        serverPlayer.openContainer = container;
        sendOpenPacket(serverPlayer, windowId, x, y, z);
        container.addCraftingToCrafters(serverPlayer);
        return true;
    }

    protected abstract Container createContainer(ServerPlayer player, int x, int y, int z);

    protected abstract void sendOpenPacket(ServerPlayer player, int windowId, int x, int y, int z);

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
