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
import org.spongepowered.asm.mixin.Unique;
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

    @Unique
    private static final double[] DAMAGE_DELTAS = {-1.0, -0.5, 0.0, 0.5, 1.0};

    @Unique
    private static final double[] SPEED_DELTAS = {-0.2, -0.15, -0.1, -0.05, 0.0, 0.05, 0.1, 0.15, 0.2};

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

        double damageDelta = DAMAGE_DELTAS[world.random.nextInt(DAMAGE_DELTAS.length)];
        double finalDamage = Math.max(0.5, baseDamage + damageDelta);

        double speedDelta = SPEED_DELTAS[world.random.nextInt(SPEED_DELTAS.length)];
        double finalSpeed = baseSpeed + speedDelta;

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
