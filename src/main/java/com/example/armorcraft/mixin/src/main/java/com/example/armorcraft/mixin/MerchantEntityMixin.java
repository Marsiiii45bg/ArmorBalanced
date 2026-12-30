package com.example.armorcraft.mixin;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(MerchantEntity.class)
public abstract class MerchantEntityMixin {

    @Inject(method = "getOffers", at = @At("RETURN"))
    private void villagerfix$filterAndNerfOffers(CallbackInfoReturnable<TradeOfferList> cir) {
        TradeOfferList offers = cir.getReturnValue();
        if (offers == null || offers.isEmpty()) return;

        offers.removeIf(this::villagerfix$isBannedTrade);

        for (TradeOffer offer : offers) {
            ItemStack sellItem = offer.getSellItem();
            if (sellItem.isOf(Items.ENCHANTED_BOOK)) {
                Map<Enchantment, Integer> enchants = EnchantmentHelper.get(sellItem);
                boolean modified = false;
                Map<Enchantment, Integer> cappedEnchants = new LinkedHashMap<>();

                for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
                    Enchantment enchant = entry.getKey();
                    int level = entry.getValue();

                    if (enchant.getMaxLevel() >= 4 && level > 3) {
                        level = 3;
                        modified = true;
                    }
                    cappedEnchants.put(enchant, level);
                }

                if (modified) {
                    EnchantmentHelper.set(cappedEnchants, sellItem);
                }
            }
        }
    }

    @Unique
    private boolean villagerfix$isBannedTrade(TradeOffer offer) {
        ItemStack sellItem = offer.getSellItem();
        Item item = sellItem.getItem();

        if (item == Items.DIAMOND_HELMET
                || item == Items.DIAMOND_CHESTPLATE
                || item == Items.DIAMOND_LEGGINGS
                || item == Items.DIAMOND_BOOTS) {
            return true;
        }

        if (item == Items.ENCHANTED_BOOK) {
            Map<Enchantment, Integer> enchants = EnchantmentHelper.get(sellItem);
            if (enchants.containsKey(Enchantments.MENDING)) {
                return true;
            }
        }

        return false;
    }
}
