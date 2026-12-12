package com.cultivate.cropsnhanalyzer.waila;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.cultivate.cropsnhanalyzer.config.BreedingConfig;
import com.cultivate.cropsnhanalyzer.config.LineMode;
import com.gtnewhorizon.cropsnh.tileentity.TileEntityCropSticks;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;

/**
 * Adds growth stats to the Waila tooltip of a CropsNH crop stick. Which lines show, and whether only while Waila's
 * "Expand Tooltip" key is held, is up to the mod options (see {@link CropTooltip}).
 *
 * <p>
 * Runs on the client only, after CropsNH's own provider, so its lines come after CropsNH's.
 * </p>
 */
public class CropGrowthProvider implements IWailaDataProvider {

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currentTip;
    }

    @Override
    public List<String> getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        CropReading crop = CropReading.of(accessor);
        if (accessor.getTileEntity() instanceof TileEntityCropSticks te && accessor.getNBTData() != null) {
            CropTooltip.colorSoilLine(te, accessor.getNBTData(), currentTip);
        }
        if (crop != null) {
            CropTooltip.colorStatsLine(crop, currentTip);
            currentTip.addAll(CropTooltip.lines(crop, LineMode.ALWAYS));
        }
        BreedingReading breeding = breeding(accessor);
        if (breeding != null) {
            currentTip.addAll(BreedingTooltip.lines(breeding, LineMode.ALWAYS));
        }
        return currentTip;
    }

    @Override
    public boolean hasWailaAdvancedBody(ItemStack itemStack, IWailaDataAccessor accessor, IWailaConfigHandler config) {
        CropReading crop = CropReading.of(accessor);
        BreedingReading breeding = breeding(accessor);
        return crop != null && !CropTooltip.lines(crop, LineMode.SHIFT)
            .isEmpty() || breeding != null
                && !BreedingTooltip.lines(breeding, LineMode.SHIFT)
                    .isEmpty();
    }

    @Override
    public List<String> getWailaAdvancedBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        CropReading crop = CropReading.of(accessor);
        if (crop != null) {
            currentTip.addAll(CropTooltip.lines(crop, LineMode.SHIFT));
        }
        BreedingReading breeding = breeding(accessor);
        if (breeding != null) {
            currentTip.addAll(BreedingTooltip.lines(breeding, LineMode.SHIFT));
        }
        return currentTip;
    }

    /** The breeding prediction for an empty cross crop stick, unless it's turned off. */
    private static BreedingReading breeding(IWailaDataAccessor accessor) {
        return BreedingConfig.showBreeding ? BreedingReading.of(accessor) : null;
    }

    @Override
    public List<String> getWailaTail(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currentTip;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, int x,
        int y, int z) {
        return tag;
    }
}
