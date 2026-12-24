package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.content.party.ConfettiItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Something to play with that remembers its best players. */
public abstract class GameBlockEntity extends BlockEntity implements Reading.Source {
    private final BestList best;

    protected GameBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, BestList best) {
        super(type, pos, state);
        this.best = best;
    }

    BestList best() {
        return this.best;
    }

    /** A game is over. Confetti for a new record. */
    protected void finish(Player player, int score) {
        if (score > 0 && this.best.add(player, score) == 0 && this.level instanceof ServerLevel server) {
            ConfettiItem.burst(server, Vec3.atCenterOf(this.worldPosition), new Vec3(0, 0.7, 0), SoundSource.BLOCKS);
        }
        setChanged();
    }

    void tell(Player player) {
        if (this.best.entries().isEmpty()) {
            player.displayClientMessage(Component.translatable("message.rttc.games.nobody"), true);
        } else {
            this.best.tell(player, getBlockState().getBlock().getName(), Integer::toString);
        }
    }

    @Override
    public Reading reading() {
        if (this.best.entries().isEmpty()) {
            return new Reading(0, "--", Component.translatable("message.rttc.games.nobody"));
        }
        BestList.Entry first = this.best.entries().getFirst();
        return this.best.reading(Component.translatable("message.rttc.games.best", first.name(), first.score()), Integer::toString);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("best", this.best.save());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.best.load(tag, "best");
    }
}
