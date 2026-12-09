package io.github.masyumero.emextras.mixin;

import com.jerry.mekanism_extras.common.tile.transmitter.ExtraTileEntityTransmitter;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.masyumero.emextras.api.IEMExtraAlloyInteraction;
import io.github.masyumero.emextras.common.capabilities.EMExtraCapabilities;
import mekanism.api.tier.AlloyTier;
import mekanism.common.item.ItemAlloy;
import mekanism.common.util.CapabilityUtils;
import mekanism.common.util.MekanismUtils;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.util.LazyOptional;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemAlloy.class)
public class MixinItemAlloy {

    @Shadow
    @Final
    private AlloyTier tier;

    @Inject(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/util/LazyOptional;isPresent()Z"), cancellable = true)
    private void useOnInject(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir, @Local(name = "tile") BlockEntity tile, @Local(name = "player") Player player, @Local(name = "world") Level world) {
        if (tile instanceof ExtraTileEntityTransmitter) {
            LazyOptional<IEMExtraAlloyInteraction> capability = CapabilityUtils.getCapability(tile, EMExtraCapabilities.EMEXTRA_ALLOY_INTERACTION, context.getClickedFace());
            if (capability.isPresent()) {
                if (!world.isClientSide()) {
                    capability.orElseThrow(MekanismUtils.MISSING_CAP_ERROR).onEMExtraAlloyInteraction(player, context.getItemInHand(), null, tier);
                }
                cir.setReturnValue(InteractionResult.sidedSuccess(world.isClientSide));
            }
        }
    }
}
