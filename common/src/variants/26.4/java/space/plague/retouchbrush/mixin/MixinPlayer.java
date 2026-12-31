package space.plague.retouchbrush.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import space.plague.retouchbrush.Main;
import space.plague.retouchbrush.config.ModConfig;
import space.plague.retouchbrush.util.PaintingCycleUtil;

@Mixin(Player.class)
public abstract class MixinPlayer {

    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void retouchbrush$interactOn(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {

        if (!((Object) this instanceof ServerPlayer player) || !(entity instanceof Painting painting)) {
            return;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.BRUSH) || player.isSpectator()) {
            return;
        }

        ModConfig config = Main.getConfig();
        if (!config.isEnableMod() || !config.isEnableUseBehavior()) {
            return;
        }

        if (!player.mayBuild() || !player.level().mayInteract(player, painting.blockPosition())) {
            return;
        }

        PaintingCycleUtil.CycleTo mode;
        try {
            mode = PaintingCycleUtil.CycleTo.valueOf(config.getCycleToUse());
        } catch (IllegalArgumentException e) {
            Main.LOGGER.warn("[" + Main.MOD_NAME + "] Invalid painting use cycle to: " + config.getCycleToUse());
            Main.LOGGER.info("[" + Main.MOD_NAME + "] Setting painting use cycle to: " + PaintingCycleUtil.CycleTo.SEQUENTIAL.getCode());
            config.setCycleToUse(PaintingCycleUtil.CycleTo.SEQUENTIAL.getCode());
            mode = PaintingCycleUtil.CycleTo.SEQUENTIAL;
        }

        if (!PaintingCycleUtil.cyclePainting(painting, player.level(), mode, config.isKeepSizeUse())) {
            return;
        }

        if (!player.isCreative() && config.isEnableUseDamage()) {
            if (hand == InteractionHand.MAIN_HAND) {
                stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
            else {
                stack.hurtAndBreak(1, player, EquipmentSlot.OFFHAND);
            }
        }

        cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
    }

}
