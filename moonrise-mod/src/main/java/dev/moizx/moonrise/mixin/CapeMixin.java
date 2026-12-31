package dev.moizx.moonrise.mixin;

import dev.moizx.moonrise.Config;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void moonrise$cape(CallbackInfoReturnable<SkinTextures> info) {
        if (Config.cape == 0 || (Object) this != MinecraftClient.getInstance().player) return;
        // points at assets/moonrise/textures/cape/<name>.png
        AssetInfo.TextureAssetInfo cape = new AssetInfo.TextureAssetInfo(
                Identifier.of("moonrise", "cape/" + Config.CAPES[Config.cape]));
        info.setReturnValue(info.getReturnValue().withOverride(SkinTextures.SkinOverride.create(
                Optional.empty(), Optional.of(cape), Optional.of(cape), Optional.empty())));
    }
}
