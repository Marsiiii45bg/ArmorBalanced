package com.example.armorcraft.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    @Unique
    private static final UUID ARMORCRAFT_SPEED_UUID = UUID.fromString("8a4f2c10-5b3d-4e9a-9c12-112233445566");
    @Unique
    private static final UUID ARMORCRAFT_DAMAGE_UUID = UUID.fromString("9b5e3d21-6c4e-5f0b-0d23-665544332211");

    @Shadow
    public abstract ItemStack getEquippedStack(EquipmentSlot slot);

    @Shadow
    public abstract boolean addStatusEffect(StatusEffectInstance effect);

    @Shadow
    @Nullable
    public abstract EntityAttributeInstance getAttributeInstance(net.minecraft.entity.attribute.EntityAttribute attribute);

    public LivingEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Unique
    private int armorcraft$countMaterial(ArmorMaterials target) {
        int count = 0;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) {
            ItemStack stack = this.getEquippedStack(slot);
            if (stack.getItem() instanceof ArmorItem armor && armor.getMaterial() == target) {
                count++;
            }
        }
        return count;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void armorcraft$applyArmorEffects(CallbackInfo ci) {
        if (this.getWorld().isClient) return;

        int leather = this.armorcraft$countMaterial(ArmorMaterials.LEATHER);
        int iron = this.armorcraft$countMaterial(ArmorMaterials.IRON);
        int gold = this.armorcraft$countMaterial(ArmorMaterials.GOLD);
        int netherite = this.armorcraft$countMaterial(ArmorMaterials.NETHERITE);

        EntityAttributeInstance speedAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(ARMORCRAFT_SPEED_UUID);
            double speedMod = 0.0;
            if (leather == 4) {
                speedMod += 0.20;
            }
            if (iron > 0) {
                speedMod -= 0.0375 * iron;
            }
            if (netherite > 0) {
                speedMod -= 0.0375 * netherite;
            }
            if (Math.abs(speedMod) > 0.0001) {
                speedAttr.addTemporaryModifier(new EntityAttributeModifier(
                        ARMORCRAFT_SPEED_UUID,
                        "ArmorCraft speed modifier",
                        speedMod,
                        EntityAttributeModifier.Operation.MULTIPLY_TOTAL
                ));
            }
        }

        EntityAttributeInstance damageAttr = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (damageAttr != null) {
            damageAttr.removeModifier(ARMORCRAFT_DAMAGE_UUID);
            if (netherite == 4) {
                damageAttr.addTemporaryModifier(new EntityAttributeModifier(
                        ARMORCRAFT_DAMAGE_UUID,
                        "Netherite set bonus damage",
                        3.0,
                        EntityAttributeModifier.Operation.ADDITION
                ));
            }
        }

        if (gold == 4 && this.age % 20 == 0) {
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, 1, true, false, true));
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0, true, false, true));
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false, true));
        }
    }

    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
    private float armorcraft$modifyIncomingDamage(float amount, DamageSource source) {
        int leather = this.armorcraft$countMaterial(ArmorMaterials.LEATHER);
        int chain = this.armorcraft$countMaterial(ArmorMaterials.CHAIN);
        int diamond = this.armorcraft$countMaterial(ArmorMaterials.DIAMOND);
        int netherite = this.armorcraft$countMaterial(ArmorMaterials.NETHERITE);

        if (source.isIn(DamageTypeTags.IS_FALL)) {
            if (leather == 4) {
                amount *= 0.88f;
            }
            if (diamond > 0) {
                amount *= (1.0f + 0.025f * diamond);
            }
        }

        if (source.isIn(DamageTypeTags.IS_FIRE) && netherite == 4) {
            amount *= 0.20f;
        }

        if (chain == 4 && source.getAttacker() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandStack();
            if (weapon.getItem() instanceof SwordItem || weapon.getItem() instanceof AxeItem) {
                amount *= 0.70f;
            }
        }

        return amount;
    }

    @Inject(method = "getAttackDistanceScalingFactor", at = @At("RETURN"), cancellable = true)
    private void armorcraft$diamondDetectionRange(@Nullable Entity entity, CallbackInfoReturnable<Double> cir) {
        int diamond = this.armorcraft$countMaterial(ArmorMaterials.DIAMOND);
        if (diamond > 0) {
            cir.setReturnValue(cir.getReturnValue() + (0.125 * diamond));
        }
    }
}
