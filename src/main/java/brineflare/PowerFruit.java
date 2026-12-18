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
        ItemStack result = super.finishUsing(stack, world, user);
        if (world instanceof ServerWorld server && user instanceof PlayerEntity player) {
            PlayerPowers state = PlayerPowers.get(server);
            if (state.powerOf(player.getUuid()) != null) {
                player.kill();
                return result;
            }
            state.choose(player.getUuid(), power);
            player.sendMessage(Text.translatable("message.brineflare.awakened", power.nameText()), true);
        }
        return result;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        if (power.logia) {
            tooltip.add(Text.translatable("tooltip.brineflare.logia").formatted(Formatting.GOLD));
        }
        for (String move : Power.MOVES) {
            tooltip.add(Text.keybind("key.brineflare." + move).formatted(Formatting.AQUA)
                    .append("  ").append(Text.translatable(power.moveKey(move))));
        }
        tooltip.add(Text.translatable("tooltip.brineflare.fruit").formatted(Formatting.RED));
    }
}
