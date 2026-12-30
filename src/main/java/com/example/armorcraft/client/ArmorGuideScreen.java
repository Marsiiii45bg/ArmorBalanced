package com.example.armorcraft.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ArmorGuideScreen extends Screen {

    private final Screen parent;
    private int tab = 0; // 0 = Крафты, 1 = Характеристики брони
    private final List<RecipeDisplay> recipes = new ArrayList<>();

    public ArmorGuideScreen(Screen parent) {
        super(Text.literal("Крафты и характеристики брони"));
        this.parent = parent;
        this.initRecipes();
    }

    private void initRecipes() {
        Item d = Items.DIAMOND;
        Item i = Items.IRON_INGOT;
        Item air = Items.AIR;

        recipes.add(new RecipeDisplay("Алмазный шлем", new ItemStack(Items.DIAMOND_HELMET), new Item[]{
                d, Items.ENCHANTED_GOLDEN_APPLE, d,
                d, air, d,
                air, air, air
        }));
        recipes.add(new RecipeDisplay("Алмазный нагрудник", new ItemStack(Items.DIAMOND_CHESTPLATE), new Item[]{
                d, air, d,
                d, Items.HEART_OF_THE_SEA, d,
                d, d, d
        }));
        recipes.add(new RecipeDisplay("Алмазные поножи", new ItemStack(Items.DIAMOND_LEGGINGS), new Item[]{
                d, Items.END_CRYSTAL, d,
                d, air, d,
                d, air, d
        }));
        recipes.add(new RecipeDisplay("Алмазные ботинки", new ItemStack(Items.DIAMOND_BOOTS), new Item[]{
                d, Items.LODESTONE, d,
                d, air, d,
                air, air, air
        }));

        recipes.add(new RecipeDisplay("Железный шлем", new ItemStack(Items.IRON_HELMET), new Item[]{
                i, Items.RED_MUSHROOM, i,
                i, air, i,
                air, air, air
        }));
        recipes.add(new RecipeDisplay("Железный нагрудник", new ItemStack(Items.IRON_CHESTPLATE), new Item[]{
                i, air, i,
                i, Items.AMETHYST_SHARD, i,
                i, i, i
        }));
        recipes.add(new RecipeDisplay("Железные поножи", new ItemStack(Items.IRON_LEGGINGS), new Item[]{
                i, Items.BLUE_ORCHID, i,
                i, air, i,
                i, air, i
        }));
        recipes.add(new RecipeDisplay("Железные ботинки", new ItemStack(Items.IRON_BOOTS), new Item[]{
                i, Items.ALLIUM, i,
                i, air, i,
                air, air, air
        }));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Рецепты крафта"), b -> this.tab = 0)
                .dimensions(centerX - 155, 10, 145, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Бонусы брони"), b -> this.tab = 1)
                .dimensions(centerX + 10, 10, 145, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Назад в инвентарь"), b -> this.close())
                .dimensions(centerX - 75, this.height - 26, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, this.width, this.height, 0xD0101010, 0xE0101010);
        super.render(context, mouseX, mouseY, delta);

        if (this.tab == 0) {
            this.renderRecipesTab(context, mouseX, mouseY);
        } else {
            this.renderStatsTab(context);
        }
    }

    private void renderRecipesTab(DrawContext context, int mouseX, int mouseY) {
        int cols = 4;
        int cardW = 105;
        int cardH = 88;
        int startX = (this.width - (cols * cardW)) / 2 + 5;
        int startY = 38;
        ItemStack hoveredStack = ItemStack.EMPTY;

        for (int idx = 0; idx < recipes.size(); idx++) {
            RecipeDisplay r = recipes.get(idx);
            int col = idx % cols;
            int row = idx / cols;
            int x = startX + col * cardW;
            int y = startY + row * cardH;

            context.fill(x, y, x + cardW - 6, y + cardH - 6, 0x882B2B2B);
            context.drawTextWithShadow(this.textRenderer, r.title, x + 4, y + 4, 0xFFFFAA);

            int gridX = x + 6;
            int gridY = y + 18;
            for (int slot = 0; slot < 9; slot++) {
                int sx = gridX + (slot % 3) * 18;
                int sy = gridY + (slot / 3) * 18;
                context.fill(sx, sy, sx + 16, sy + 16, 0xFF555555);
                ItemStack stack = r.grid[slot];
                if (!stack.isEmpty()) {
                    context.drawItem(stack, sx, sy);
                    if (mouseX >= sx && mouseX < sx + 16 && mouseY >= sy && mouseY < sy + 16) {
                        hoveredStack = stack;
                    }
                }
            }

            int resX = gridX + 66;
            int resY = gridY + 18;
            context.drawTextWithShadow(this.textRenderer, "→", gridX + 55, resY + 4, 0xFFFFFF);
            context.fill(resX - 1, resY - 1, resX + 17, resY + 17, 0xFF777777);
            context.drawItem(r.result, resX, resY);
            if (mouseX >= resX && mouseX < resX + 16 && mouseY >= resY && mouseY < resY + 16) {
                hoveredStack = r.result;
            }
        }

        if (!hoveredStack.isEmpty()) {
            context.drawItemTooltip(this.textRenderer, hoveredStack, mouseX, mouseY);
        }
    }

    private void renderStatsTab(DrawContext context) {
        int x = Math.max(20, this.width / 2 - 210);
        int y = 40;
        int line = 11;

        context.drawTextWithShadow(this.textRenderer, "§61. Кожаная броня (полный сет):", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §a+20% скорости (Скорость I) и -12% урона от падения (Невесомость I)", x, y, 0xFFFFFF); y += line + 3;

        context.drawTextWithShadow(this.textRenderer, "§72. Железная броня (за каждую часть):", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §c-3.75% скорости (-15% / Замедление I за полный сет)", x, y, 0xFFFFFF); y += line + 3;

        context.drawTextWithShadow(this.textRenderer, "§83. Кольчуга (полный сет):", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §aЗащита от урона мечами и топорами на 30%", x, y, 0xFFFFFF); y += line + 3;

        context.drawTextWithShadow(this.textRenderer, "§e4. Золотая броня (полный сет):", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §aПостоянные эффекты: Сила II, Скорость I, Ночное зрение", x, y, 0xFFFFFF); y += line + 3;

        context.drawTextWithShadow(this.textRenderer, "§b5. Алмазная броня (за каждую часть):", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §cМобы замечают на +2 блока дальше (+8 за сет), урон от падения +2.5% (+10%)", x, y, 0xFFFFFF); y += line + 3;

        context.drawTextWithShadow(this.textRenderer, "§56. Незеритовая броня:", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §aПолный сет: +3 доп. урона и 80% сопротивления огню", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §cЗа каждую часть: -3.75% скорости (-15% / Замедление I за сет)", x, y, 0xFFFFFF); y += line + 4;

        context.drawTextWithShadow(this.textRenderer, "§dРандом при крафте оружия и инструментов:", x, y, 0xFFFFFF); y += line;
        context.drawTextWithShadow(this.textRenderer, "   §fУрон при крафте плавает от -1.0 до +1.0 (шаг 0.5), скорость атаки ±0.15", x, y, 0xFFFFFF);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private static class RecipeDisplay {
        final String title;
        final ItemStack result;
        final ItemStack[] grid = new ItemStack[9];

        RecipeDisplay(String title, ItemStack result, Item[] items) {
            this.title = title;
            this.result = result;
            for (int i = 0; i < 9; i++) {
                this.grid[i] = new ItemStack(items[i]);
            }
        }
    }
}
