package com.example.armorcraft.mixin;

import net.minecraft.item.ItemStack;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TradeOffer.class)
public abstract class TradeOfferMixin {

    @Shadow
    private int specialPrice;

    @Shadow
    private int demandBonus;

    @Inject(method = "setSpecialPrice", at = @At("TAIL"))
    private void villagerfix$noNegativeSpecialPrice(int specialPrice, CallbackInfo ci) {
        if (this.specialPrice < 0) {
            this.specialPrice = 0;
        }
    }

    @Inject(method = "increaseSpecialPrice", at = @At("TAIL"))
    private void villagerfix$clampIncreasedPrice(int increment, CallbackInfo ci) {
        if (this.specialPrice < 0) {
            this.specialPrice = 0;
        }
    }

    @Inject(method = "updateDemandBonus", at = @At("TAIL"))
    private void villagerfix$noNegativeDemandBonus(CallbackInfo ci) {
        if (this.demandBonus < 0) {
            this.demandBonus = 0;
        }
    }

    @Inject(method = "getAdjustedFirstBuyItem", at = @At("HEAD"))
    private void villagerfix$ensureNoDiscountsBeforeCalc(CallbackInfoReturnable<ItemStack> cir) {
        if (this.specialPrice < 0) {
            this.specialPrice = 0;
        }
        if (this.demandBonus < 0) {
            this.demandBonus = 0;
        }
    }
}
