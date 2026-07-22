package net.fabricmc.example.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public class ExampleMixin {
    @Inject(method = "drawSlot", at = @At("TAIL"))
    private void onDrawSlot(DrawContext context, Slot slot, CallbackInfo ci) {
        HandledScreen<?> screen = (HandledScreen<?>)(Object)this;
        String title = screen.getTitle().getString().toLowerCase();

        // Проверяем, что открыт аукцион
        if (title.contains("аукцион") || title.contains("рынок") || title.contains("ah") || title.contains("подтверждение")) {
            ItemStack stack = slot.getStack();
            if (stack.isEmpty()) return;

            String name = stack.getItem().toString();
            // Проверяем незеритовую броню
            if (name.contains("netherite_helmet") || name.contains("netherite_chestplate") || 
                name.contains("netherite_leggings") || name.contains("netherite_boots")) {
                
                int color = getHighlightColor(stack);
                if (color != 0) {
                    // Рисуем полупрозрачную подсветку поверх слота
                    context.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, color);
                }
            }
        }
    }

    private int getHighlightColor(ItemStack stack) {
        boolean hasProt5 = false;
        boolean hasUnb = false;
        boolean hasMending = false;
        boolean hasThorns = false;

        // Читаем описание предмета (Lore)
        var loreComponent = stack.get(DataComponentTypes.LORE);
        StringBuilder loreText = new StringBuilder();
        
        if (loreComponent != null) {
            for (net.minecraft.text.Text line : loreComponent.lines()) {
                loreText.append(line.getString().toLowerCase()).append(" ");
            }
        }
        String lore = loreText.toString();

        // 1. Проверяем Защиту 5
        if (lore.contains("защита v") || lore.contains("защита 5") || lore.contains("protection v") || lore.contains("protection 5")) {
            hasProt5 = true;
        }
        // 2. Проверяем Прочность
        if (lore.contains("прочность") || lore.contains("unbreaking")) {
            hasUnb = true;
        }
        // 3. Проверяем Починку
        if (lore.contains("починка") || lore.contains("mending")) {
            hasMending = true;
        }
        // 4. Проверяем Шипы
        if (lore.contains("шипы") || lore.contains("thorns")) {
            hasThorns = true;
        }

        // Логика подсветки:
        if (hasProt5) {
            // КРАСНЫЙ: Есть шипы (любого уровня)
            if (hasThorns) {
                return 0x55FF0000; 
            }
            // ЗЕЛЁНЫЙ: Защита 5 + Прочность + Починка
            if (hasMending) {
                return 0x5500FF00; 
            }
            // ОРАНЖЕВЫЙ: Только Защита 5 + Прочность (Анпочинка)
            return 0x55FFA500; 
        }

        return 0; // Обычные вещи не подсвечиваем
    }
}
