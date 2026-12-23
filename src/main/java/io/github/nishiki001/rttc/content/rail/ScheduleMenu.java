package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModMenus;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The schedule in somebody's hand while they write it. The screen sends all of it after each change. */
public class ScheduleMenu extends AbstractContainerMenu {
    /** To the server: what the schedule says now. */
    public record Write(Schedule schedule) implements CustomPacketPayload {
        public static final Type<Write> TYPE = new Type<>(RTTC.id("schedule"));
        static final StreamCodec<ByteBuf, Write> CODEC = Schedule.STREAM_CODEC.map(Write::new, Write::schedule);

        @Override
        public Type<Write> type() {
            return TYPE;
        }
    }

    private final ItemStack stack;
    /** Of all stations that have one. */
    public final List<String> names;
    /** What it said when it was opened. */
    public final Schedule schedule;

    public ScheduleMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, ItemStack.EMPTY, ScheduleItem.NAMES.decode(buffer), Schedule.STREAM_CODEC.decode(buffer));
    }

    ScheduleMenu(int containerId, Inventory inventory, ItemStack stack, List<String> names, Schedule schedule) {
        super(ModMenus.SCHEDULE.get(), containerId);
        this.stack = stack;
        this.names = names;
        this.schedule = schedule;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Write.TYPE, Write.CODEC, (write, context) -> {
            if (context.player().containerMenu instanceof ScheduleMenu menu && menu.stillValid(context.player())) {
                menu.write(write.schedule);
            }
        });
    }

    void write(Schedule schedule) {
        if (schedule.stops().stream().noneMatch(stop -> stop.station().isBlank())) {
            this.stack.set(ModDataComponents.SCHEDULE, schedule);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().isClientSide || this.stack.is(ModItems.TRAIN_SCHEDULE) && (player.getMainHandItem() == this.stack || player.getOffhandItem() == this.stack);
    }
}
