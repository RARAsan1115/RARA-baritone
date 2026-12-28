/*
 * This file is part of Baritone.
 *
 * Baritone is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Baritone is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Baritone.  If not, see <https://www.gnu.org/licenses/>.
 */

package baritone.launch.mixins;

import baritone.Baritone;
import baritone.utils.SilentFireworks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drops the launch sound of rockets lit by Baritone's elytra flight when {@code elytraSilentFireworks} is on.
 * Only the sound the server sends for the local player is touched; rockets the player lights by hand, and
 * other players' rockets, still play normally.
 */
@Mixin(ClientLevel.class)
public class MixinClientLevel {

    @Inject(
            method = "playSeededSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void baritone$silenceElytraFireworkLaunch(Entity except, double x, double y, double z, Holder<SoundEvent> sound,
                                                       SoundSource source, float volume, float pitch, long seed, CallbackInfo ci) {
        if (sound.value() != SoundEvents.FIREWORK_ROCKET_LAUNCH || !Baritone.settings().elytraSilentFireworks.value) {
            return;
        }
        final Minecraft minecraft = Minecraft.getInstance();
        final LocalPlayer player = minecraft.player;
        // ClientLevel only plays this overload for the local player (the server's sound packet passes them as
        // except). The client-side rocket tick also lands here with a null except and plays nothing; do not let
        // it spend the pending launch meant for the real sound packet.
        if (player == null || except != player) {
            return;
        }
        if (player.distanceToSqr(x, y, z) > 16.0 * 16.0) {
            return;
        }
        if (SilentFireworks.silenceNextLaunch()) {
            ci.cancel();
        }
    }
}
