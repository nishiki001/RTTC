package io.github.nishiki001.rttc.multiblock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModTriggers;
import java.util.Optional;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;

/** For advancements: a player opened a finished multiblock. Vanilla's triggers can't tell whether it is complete. */
public final class MultiblockTrigger extends SimpleCriterionTrigger<MultiblockTrigger.Instance> {
    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, Block controller) {
        trigger(player, controller, 0);
    }

    public void trigger(ServerPlayer player, Block controller, int size) {
        trigger(player, instance -> instance.controller == controller && instance.size == size);
    }

    public static Criterion<Instance> finished(Block controller) {
        return finished(controller, 0);
    }

    public static Criterion<Instance> finished(Block controller, int size) {
        return ModTriggers.MULTIBLOCK.get().createCriterion(new Instance(Optional.empty(), controller, size));
    }

    public record Instance(Optional<ContextAwarePredicate> player, Block controller, int size) implements SimpleInstance {
        static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("controller").forGetter(Instance::controller),
                Codec.INT.optionalFieldOf("size", 0).forGetter(Instance::size)).apply(i, Instance::new));
    }
}
