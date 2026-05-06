package koff.clickignoring.mixin.client;

import koff.clickignoring.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.regex.Pattern;

@Mixin(Minecraft.class)
public abstract class ItemUseMixin {

    @Shadow public HitResult hitResult;
    @Shadow public LocalPlayer player;
    @Shadow public ClientLevel level;

    @Inject(method = "startUseItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private void clickignoring$switchCrosshairTarget(CallbackInfo ci) {
        Config.isDyeOnSign = false;
        if (hitResult == null || player == null || level == null) return;

        if (hitResult.getType() == HitResult.Type.ENTITY
                && ((EntityHitResult) hitResult).getEntity() instanceof ItemFrame frame) {
            BlockPos attachedPos = frame.getPos().relative(frame.getDirection().getOpposite());
            if (!player.isShiftKeyDown() && isClickableBlockAt(attachedPos)) {
                this.hitResult = new BlockHitResult(hitResult.getLocation(), frame.getDirection(), attachedPos, false);
            }
            return;
        }

        if (hitResult.getType() != HitResult.Type.BLOCK) return;
        BlockHitResult bhr = (BlockHitResult) hitResult;
        BlockPos blockPos = bhr.getBlockPos();
        BlockState state = level.getBlockState(blockPos);

        if (state.getBlock() instanceof WallSignBlock) {
            BlockPos attachedPos = blockPos.relative(state.getValue(HorizontalDirectionalBlock.FACING).getOpposite());
            if (!isClickableBlockAt(attachedPos)) return;
            BlockEntity entity = level.getBlockEntity(blockPos);
            if (!(entity instanceof SignBlockEntity sign)) return;

            for (int i = 0; i < 4; i++) {
                Pattern pattern = Config.getIgnorePattern(i);
                if (pattern != null) {
                    String text = getSignRowText(sign, i);
                    if (pattern.matcher(text).matches()) return;
                }
            }

            if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof DyeItem) {
                if (Config.sneakToDyeSigns()) {
                    Config.isDyeOnSign = true;
                    if (!player.isShiftKeyDown()) {
                        this.hitResult = new BlockHitResult(hitResult.getLocation(), bhr.getDirection(), attachedPos, false);
                    }
                }
            } else if (!player.isShiftKeyDown()) {
                this.hitResult = new BlockHitResult(hitResult.getLocation(), bhr.getDirection(), attachedPos, false);
            }
        } else if (state.getBlock() instanceof WallBannerBlock) {
            BlockPos attachedPos = blockPos.relative(state.getValue(HorizontalDirectionalBlock.FACING).getOpposite());
            if (isClickableBlockAt(attachedPos)) {
                this.hitResult = new BlockHitResult(hitResult.getLocation(), bhr.getDirection(), attachedPos, false);
            }
        }
    }


    private boolean isClickableBlockAt(BlockPos pos) {
        if (!Config.onlyToContainers()) return true;
        BlockEntity entity = level.getBlockEntity(pos);
        return entity instanceof BaseContainerBlockEntity;
    }

    private static String getSignRowText(SignBlockEntity sign, int row) {
        return sign.getFrontText().getMessage(row, false).getString();
    }
}
