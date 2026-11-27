package net.satisfy.griffins_and_roosts.core.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;

public class DoubleSaddleItem extends Item {
    public DoubleSaddleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof Griffin griffin && griffin.isAlive() && griffin.isSaddleable() && !griffin.isSaddled()) {
            if (!player.level().isClientSide) {
                griffin.equipSaddle(stack.split(1), SoundSource.NEUTRAL);
                griffin.level().gameEvent(griffin, GameEvent.EQUIP, griffin.position());
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.PASS;
    }
}
