package com.example.armorcraft.mixin;

import com.google.common.collect.Multimap;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(Item.class)
public abstract class ItemMixin {

    @Shadow
    @Final
    protected static UUID ATTACK_DAMAGE_MODIFIER_ID;

    @Shadow
    @Final
    protected static UUID ATTACK_SPEED_MODIFIER_ID;

    @Inject(method = "onCraft", at = @At("TAIL"))
    private void armorcraft$randomizeWeaponStats(ItemStack stack, World world, PlayerEntity player, CallbackInfo ci) {
        if (world.isClient) return;
        if (!(stack.getItem() instanceof ToolItem)) return;
        if (stack.hasNbt() && stack.getNbt().contains("AttributeModifiers", 9)) return;

        Multimap<EntityAttribute, EntityAttributeModifier> defaults = stack.getItem().getAttributeModifiers(EquipmentSlot.MAINHAND);
        double baseDamage = 0.0;
        double baseSpeed = 0.0;

        for (EntityAttributeModifier mod : defaults.get(EntityAttributes.GENERIC_ATTACK_DAMAGE)) {
            baseDamage += mod.getValue();
        }
        for (EntityAttributeModifier mod : defaults.get(EntityAttributes.GENERIC_ATTACK_SPEED)) {
            baseSpeed += mod.getValue();
        }

        int damageStep = world.random.nextInt(5) - 2; // -2, -1, 0, +1, +2 -> шаг 0.5 (от -1.0 до +1.0)
        double finalDamage = Math.max(0.5, baseDamage + damageStep * 0.5);

        int speedStep = world.random.nextInt(7) - 3; // шаг 0.05 (от -0.15 до +0.15)
        double finalSpeed = baseSpeed + speedStep * 0.05;

        stack.addAttributeModifier(
                EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, "Weapon modifier", finalDamage, EntityAttributeModifier.Operation.ADDITION),
                EquipmentSlot.MAINHAND
        );
        stack.addAttributeModifier(
                EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(ATTACK_SPEED_MODIFIER_ID, "Weapon modifier", finalSpeed, EntityAttributeModifier.Operation.ADDITION),
                EquipmentSlot.MAINHAND
        );
    }
}
