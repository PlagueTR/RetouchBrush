package space.plague.retouchbrush.mixin;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import space.plague.retouchbrush.registry.DispenserBehavior;

import java.util.ArrayList;
import java.util.List;

@Mixin(DispenserBlock.class)
public abstract class MixinDispenserBlock {

    @Inject(method = "getDispenseMethods", at = @At("RETURN"), cancellable = true)
    private void retouchbrush$getDispenseMethods(ServerLevel level, ItemStack stack, CallbackInfoReturnable<List<DispenseBehavior>> cir) {

        if (!stack.is(Items.BRUSH)) {
            return;
        }

        List<DispenseBehavior> behaviors = new ArrayList<>(cir.getReturnValue().size() + 1);
        behaviors.add(DispenserBehavior.INSTANCE);
        behaviors.addAll(cir.getReturnValue());
        cir.setReturnValue(behaviors);
    }

}
