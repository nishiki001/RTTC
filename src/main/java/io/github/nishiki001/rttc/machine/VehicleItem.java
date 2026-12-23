package io.github.nishiki001.rttc.machine;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Puts down something to drive, as vanilla's boats are: where one looks, and pointing there. */
public class VehicleItem<T extends Entity> extends Item {
    private final Supplier<EntityType<T>> type;
    private final ClipContext.Fluid fluids;

    /** fluids: whether it goes on top of water. */
    public VehicleItem(Supplier<EntityType<T>> type, ClipContext.Fluid fluids, Properties properties) {
        super(properties.stacksTo(1));
        this.type = type;
        this.fluids = fluids;
    }

    public static <T extends Entity> T at(EntityType<T> type, Level level, Vec3 place, float yaw) {
        T vehicle = type.create(level);
        vehicle.setPos(place);
        vehicle.setYRot(yaw);
        vehicle.setOldPosAndRot();
        return vehicle;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, this.fluids);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        T vehicle = at(this.type.get(), level, hit.getLocation(), player.getYRot());
        if (!level.noCollision(vehicle, vehicle.getBoundingBox())) {
            if (level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.rttc.vehicle.no_room", (int) Math.ceil(vehicle.getBbWidth()), (int) Math.ceil(vehicle.getBbHeight())), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel server) {
            EntityType.<T>createDefaultStackConfig(server, stack, player).accept(vehicle); // its name and what it kept
            level.addFreshEntity(vehicle);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, hit.getLocation());
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
