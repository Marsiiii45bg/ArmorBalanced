package com.example.armorcraft.mixin;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {

    @Shadow
    public abstract Item getItem();

    @Inject(method = "getTooltip", at = @At("RETURN"))
    private void armorcraft$addArmorLore(@Nullable PlayerEntity player, TooltipContext context, CallbackInfoReturnable<List<Text>> cir) {
        if (!(this.getItem() instanceof ArmorItem armor)) return;
        List<Text> tooltip = cir.getReturnValue();

        if (armor.getMaterial() == ArmorMaterials.LEATHER) {
            tooltip.add(Text.literal("Бонус полного сета:").formatted(Formatting.GOLD));
            tooltip.add(Text.literal(" • +20% скорости (Скорость I)").formatted(Formatting.GREEN));
            tooltip.add(Text.literal(" • -12% урона от падения (Невесомость I)").formatted(Formatting.GREEN));
        } else if (armor.getMaterial() == ArmorMaterials.IRON) {
            tooltip.add(Text.literal("Штраф за каждую часть:").formatted(Formatting.RED));
            tooltip.add(Text.literal(" • -3.75% скорости (-15% / Замедление I за сет)").formatted(Formatting.GRAY));
        } else if (armor.getMaterial() == ArmorMaterials.CHAIN) {
            tooltip.add(Text.literal("Бонус полного сета:").formatted(Formatting.GOLD));
            tooltip.add(Text.literal(" • -30% урона от мечей и топоров").formatted(Formatting.GREEN));
        } else if (armor.getMaterial() == ArmorMaterials.GOLD) {
            tooltip.add(Text.literal("Эффекты полного сета:").formatted(Formatting.GOLD));
            tooltip.add(Text.literal(" • Сила II, Скорость I, Ночное зрение").formatted(Formatting.YELLOW));
        } else if (armor.getMaterial() == ArmorMaterials.DIAMOND) {
            tooltip.add(Text.literal("Свойства за каждую часть:").formatted(Formatting.AQUA));
            tooltip.add(Text.literal(" • +2 блока к радиусу обнаружения мобами").formatted(Formatting.RED));
            tooltip.add(Text.literal(" • +2.5% урона от падения (+10% за сет)").formatted(Formatting.RED));
        } else if (armor.getMaterial() == ArmorMaterials.NETHERITE) {
            tooltip.add(Text.literal("Бонус полного сета:").formatted(Formatting.DARK_PURPLE));
            tooltip.add(Text.literal(" • +3 к урону и 80% защиты от огня").formatted(Formatting.GREEN));
            tooltip.add(Text.literal("Штраф за каждую часть:").formatted(Formatting.RED));
            tooltip.add(Text.literal(" • -3.75% скорости (-15% / Замедление I за сет)").formatted(Formatting.GRAY));
        }
    }
}
