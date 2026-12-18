package brineflare;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

final class FlareSeal extends Item {
    FlareSeal() {
        super(new Settings().maxCount(1));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!(world instanceof ServerWorld server)) {
            return TypedActionResult.success(stack);
        }

        Power power = PlayerPowers.get(server).powerOf(player.getUuid());
        if (power == null) {
            player.sendMessage(Text.translatable("message.brineflare.no_power"), true);
            return TypedActionResult.fail(stack);
        }

        boolean alternate = player.isSneaking();
        int cooldown = power.cast(server, player, alternate);
        if (cooldown == 0) {
            return TypedActionResult.fail(stack);
        }

        player.getItemCooldownManager().set(this, cooldown);
        player.sendMessage(Text.translatable(power.moveKey(alternate)), true);
        return TypedActionResult.consume(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.brineflare.seal").formatted(Formatting.GRAY));
    }
}
