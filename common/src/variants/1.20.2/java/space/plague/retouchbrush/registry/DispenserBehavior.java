package space.plague.retouchbrush.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.NotNull;
import space.plague.retouchbrush.Main;
import space.plague.retouchbrush.config.ModConfig;
import space.plague.retouchbrush.mixin.DispenserBlockAccessor;
import space.plague.retouchbrush.util.PaintingCycleUtil;

import java.util.List;

public class DispenserBehavior {

    public static void register() {

        DispenseItemBehavior registered = DispenserBlockAccessor.retouchbrush$getDispenserRegistry().get(Items.BRUSH);
        DispenseItemBehavior previous = registered != null ? registered : new DefaultDispenseItemBehavior();

        OptionalDispenseItemBehavior cycled = new OptionalDispenseItemBehavior() {
            @Override
            protected @NotNull ItemStack execute(BlockSource source, ItemStack stack) {
                if (Main.getConfig().isEnableDispenserDamage()) {
                    stack.hurt(1, source.level().random, null);
                    if (stack.getDamageValue() >= stack.getMaxDamage()) {
                        stack.shrink(1);
                    }
                }

                this.setSuccess(true);
                return stack;
            }
        };

        DispenserBlock.registerBehavior(Items.BRUSH, (source, stack) -> {
            if (!cyclePainting(source)) {
                return previous.dispense(source, stack);
            }
            return cycled.dispense(source, stack);
        });

    }

    private static boolean cyclePainting(BlockSource source) {

        ModConfig config = Main.getConfig();

        if (!config.isEnableMod() || !config.isEnableDispenserBehavior()) {
            return false;
        }

        Level level = source.level();

        Direction direction = source.blockEntity().getBlockState().getValue(DispenserBlock.FACING);
        BlockPos targetPos = source.pos().relative(direction);

        List<Painting> paintings = level.getEntitiesOfClass(Painting.class, new AABB(targetPos));

        if (paintings.isEmpty()) {
            return false;
        }

        PaintingCycleUtil.CycleTo mode;
        try {
            mode = PaintingCycleUtil.CycleTo.valueOf(config.getCycleToDispenser());
        }
        catch (IllegalArgumentException e) {
            Main.LOGGER.warn("[" + Main.MOD_NAME + "] Invalid painting dispenser cycle to: " + config.getCycleToDispenser());
            Main.LOGGER.info("[" + Main.MOD_NAME + "] Setting painting dispenser cycle to: " + PaintingCycleUtil.CycleTo.SEQUENTIAL.getCode());
            config.setCycleToDispenser(PaintingCycleUtil.CycleTo.SEQUENTIAL.getCode());
            mode = PaintingCycleUtil.CycleTo.SEQUENTIAL;
        }

        return PaintingCycleUtil.cyclePainting(paintings.get(0), level, mode, config.isKeepSizeDispenser());
    }

}
