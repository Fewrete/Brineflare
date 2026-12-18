package brineflare;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

final class PowerFruit extends Item {
    private final Power power;

    PowerFruit(Power power) {
        super(new Settings().maxCount(1)
                .food(new FoodComponent.Builder().hunger(2).saturationModifier(0.3f).alwaysEdible().build()));
        this.power = power;
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (world instanceof ServerWorld server && user instanceof PlayerEntity player) {
            PlayerPowers.get(server).choose(player.getUuid(), power);
            player.sendMessage(Text.translatable("message.brineflare.awakened", power.nameText()), true);
        }
        return super.finishUsing(stack, world, user);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable(power.moveKey(false)).formatted(Formatting.AQUA));
        tooltip.add(Text.translatable(power.moveKey(true)).formatted(Formatting.AQUA));
        if (power.logia) {
            tooltip.add(Text.translatable("tooltip.brineflare.logia").formatted(Formatting.GOLD));
        }
        tooltip.add(Text.translatable("tooltip.brineflare.controls", Text.keybind("key.brineflare.primary"),
                Text.keybind("key.brineflare.alternate")).formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.brineflare.fruit").formatted(Formatting.GRAY));
    }
}
