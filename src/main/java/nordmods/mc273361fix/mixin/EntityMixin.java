package nordmods.mc273361fix.mixin;

import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Set;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    @Nullable
    public abstract MinecraftServer getServer();

    @Shadow
    public abstract Level level();

    @Shadow
    public abstract double getX();

    @Shadow
    public abstract double getY();

    @Shadow
    public abstract double getZ();

    @Shadow
    private Level level;

    @Inject(method = "teleportTo(DDD)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;teleportPassengers()V"))
    private void sendPositionPacket(double p_19887_, double p_19888_, double p_19889_, CallbackInfo ci) {
        broadcastTeleportPacket();
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;teleportPassengers()V"))
    private void sendPositionPacket(ServerLevel p_265257_, double p_265407_, double p_265727_, double p_265410_, Set<RelativeMovement> p_265083_, float p_265573_, float p_265094_, CallbackInfoReturnable<Boolean> cir) {
        broadcastTeleportPacket();
    }

    @Unique
    private void broadcastTeleportPacket() {
        if (getServer() == null) return;

        ClientboundTeleportEntityPacket packet = new ClientboundTeleportEntityPacket((Entity) (Object)this);
        if (getServer() instanceof DedicatedServer dedicatedServer) {
            dedicatedServer.getPlayerList().broadcast(null, getX(), getY(), getZ(), dedicatedServer.getProperties().viewDistance * 16, level().dimension(), packet);
        } else getServer().getPlayerList().broadcastAll(packet, level().dimension());

    }
}
