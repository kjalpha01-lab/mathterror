package com.mathterror;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Sorteia uma recompensa OP quando você acerta. */
public final class Rewards {
    private record E(Enchantment enchantment, int level) {}

    private Rewards() {}

    private static E e(Enchantment enchantment, int level) {
        return new E(enchantment, level);
    }

    private static ItemStack gear(Item item, E... enchants) {
        ItemStack stack = new ItemStack(item);
        for (E en : enchants) {
            stack.enchant(en.enchantment(), en.level());
        }
        return stack;
    }

    public static List<ItemStack> roll(ServerPlayer player) {
        List<ItemStack> out = new ArrayList<>();

        switch (player.getRandom().nextInt(15)) {
            case 0 -> out.add(gear(Items.NETHERITE_SWORD,
                    e(Enchantments.SHARPNESS, 5), e(Enchantments.MOB_LOOTING, 3), e(Enchantments.FIRE_ASPECT, 2),
                    e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 1 -> out.add(gear(Items.NETHERITE_PICKAXE,
                    e(Enchantments.BLOCK_EFFICIENCY, 5), e(Enchantments.BLOCK_FORTUNE, 3),
                    e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 2 -> out.add(gear(Items.NETHERITE_AXE,
                    e(Enchantments.SHARPNESS, 5), e(Enchantments.BLOCK_EFFICIENCY, 5),
                    e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 3 -> out.add(gear(Items.NETHERITE_CHESTPLATE,
                    e(Enchantments.ALL_DAMAGE_PROTECTION, 4), e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 4 -> out.add(gear(Items.NETHERITE_LEGGINGS,
                    e(Enchantments.ALL_DAMAGE_PROTECTION, 4), e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 5 -> out.add(gear(Items.NETHERITE_BOOTS,
                    e(Enchantments.ALL_DAMAGE_PROTECTION, 4), e(Enchantments.FALL_PROTECTION, 4),
                    e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 6 -> {
                out.add(gear(Items.BOW,
                        e(Enchantments.POWER_ARROWS, 5), e(Enchantments.FLAMING_ARROWS, 1),
                        e(Enchantments.INFINITY_ARROWS, 1), e(Enchantments.UNBREAKING, 3)));
                out.add(new ItemStack(Items.ARROW, 1));
            }
            case 7 -> {
                out.add(gear(Items.ELYTRA, e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
                out.add(new ItemStack(Items.FIREWORK_ROCKET, 64));
            }
            case 8 -> out.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 8));
            case 9 -> out.add(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
            case 10 -> {
                out.add(new ItemStack(Items.NETHERITE_INGOT, 8));
                out.add(new ItemStack(Items.DIAMOND, 16));
            }
            case 11 -> out.add(gear(Items.NETHERITE_HELMET,
                    e(Enchantments.ALL_DAMAGE_PROTECTION, 4), e(Enchantments.RESPIRATION, 3),
                    e(Enchantments.AQUA_AFFINITY, 1), e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 12 -> out.add(gear(Items.TRIDENT,
                    e(Enchantments.IMPALING, 5), e(Enchantments.LOYALTY, 3),
                    e(Enchantments.UNBREAKING, 3), e(Enchantments.MENDING, 1)));
            case 13 -> {
                out.add(new ItemStack(Items.ENDER_PEARL, 16));
                out.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 64));
            }
            default -> out.add(new ItemStack(Items.DIAMOND_BLOCK, 4));
        }
        return out;
    }
}
