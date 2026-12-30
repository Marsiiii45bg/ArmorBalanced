package com.example.armorcraft.mixin;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {

    @Unique
    private static final DecimalFormat STAT_FORMAT = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    @Shadow
    public abstract Item getItem();

    @Shadow
    public abstract boolean hasNbt();

    @Shadow
    @Nullable
    public abstract NbtCompound getNbt();

    @Inject(method = "getTooltip", at = @At("RETURN"))
    private void armorcraft$addCustomTooltips(@Nullable PlayerEntity player, TooltipContext context, CallbackInfoReturnable<List<Text>> cir) {
        List<Text> tooltip = cir.getReturnValue();

        if (this.hasNbt()) {
            NbtCompound nbt = this.getNbt();
            if (nbt != null && nbt.contains("armorcraft_total_dmg") && nbt.contains("armorcraft_total_spd")) {
                double totalDmg = nbt.getDouble("armorcraft_total_dmg");
                double dmgDelta = nbt.getDouble("armorcraft_dmg_delta");
                double totalSpd = nbt.getDouble("armorcraft_total_spd");
                double spdDelta = nbt.getDouble("armorcraft_spd_delta");

                int insertIndex = -1;
                for (int i = 0; i < tooltip.size(); i++) {
                    if (tooltip.get(i).getContent() instanceof TranslatableTextContent tc
                            && tc.getKey().startsWith("item.modifiers.")) {
                        insertIndex = i + 1;
                        break;
                    }
                }

                tooltip.removeIf(line -> line.getContent() instanceof TranslatableTextContent tc
                        && tc.getKey().startsWith("attribute.modifier."));

                if (insertIndex >= 0 && insertIndex <= tooltip.size()) {
                    tooltip.add(insertIndex, armorcraft$formatStatLine(totalDmg, dmgDelta, "Урон при атаке"));
                    tooltip.add(insertIndex + 1, armorcraft$formatStatLine(totalSpd, spdDelta, "Скорость атаки"));
                }
            }
        }

        if (!(this.getItem() instanceof ArmorItem armor)) return;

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

    @Unique
    private static Text armorcraft$formatStatLine(double total, double delta, String name) {
        MutableText line = Text.literal(" " + STAT_FORMAT.format(total) + " " + name).formatted(Formatting.DARK_GREEN);
        if (delta > 0.0001) {
            line.append(Text.literal(" (+" + STAT_FORMAT.format(delta) + ")").formatted(Formatting.GREEN));
        } else if (delta < -0.0001) {
            line.append(Text.literal(" (" + STAT_FORMAT.format(delta) + ")").formatted(Formatting.RED));
        }
        return line;
    }
}
