package space.plague.retouchbrush.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.NotNull;
import space.plague.retouchbrush.Main;
import space.plague.retouchbrush.config.ModConfig;
import space.plague.retouchbrush.util.PaintingCycleUtil;

import java.util.List;

public class DispenserBehavior implements DispenseBehavior {

    public static final DispenserBehavior INSTANCE = new DispenserBehavior();
    public static final MapCodec<DispenserBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private DispenserBehavior() {
    }

    public static void register() {
    }

    @Override
    public @NotNull DispenseResult execute(BlockSource source, ItemStack stack) {

        if (!cyclePainting(source)) {
            return DispenseResult.failure();
        }

        if (Main.getConfig().isEnableDispenserDamage()) {
            stack.hurtAndBreak(1, source.level(), (ServerPlayer)null, (item) -> {});
        }

        return DispenseResult.success(stack);
    }

    @Override
    public @NotNull MapCodec<DispenserBehavior> codec() {
        return MAP_CODEC;
    }

    private static boolean cyclePainting(BlockSource source) {

        ModConfig config = Main.getConfig();

        if (!config.isEnableMod() || !config.isEnableDispenserBehavior()) {
            return false;
        }

        ServerLevel level = source.level();

        Direction direction = source.state().getValue(DispenserBlock.FACING);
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
