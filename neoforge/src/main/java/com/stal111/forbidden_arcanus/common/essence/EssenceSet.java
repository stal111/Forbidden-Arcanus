package com.stal111.forbidden_arcanus.common.essence;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * An immutable class that defines the amounts of the four different essence types. <br>
 *
 * @author stal111
 * @since 2023-01-04
 */
public record EssenceSet(int aureal, int ectoplasm, int blood, int experience) {

    public static final EssenceSet EMPTY = new EssenceSet(0, 0, 0, 0);

    public static final Codec<EssenceSet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("aureal", 0).forGetter(EssenceSet::aureal),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("ectoplasm", 0).forGetter(EssenceSet::ectoplasm),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("blood", 0).forGetter(EssenceSet::blood),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("experience", 0).forGetter(EssenceSet::experience)
    ).apply(instance, EssenceSet::new));

    public static EssenceSet of(int aureal, int ectoplasm, int blood, int experience) {
        return new EssenceSet(aureal, ectoplasm, blood, experience);
    }

    public int get(EssenceType type) {
        return switch (type) {
            case AUREAL -> this.aureal;
            case ECTOPLASM -> this.ectoplasm;
            case BLOOD -> this.blood;
            case EXPERIENCE -> this.experience;
        };
    }

    public EssenceSet set(EssenceType type, int amount) {
        return switch (type) {
            case AUREAL -> new EssenceSet(amount, this.ectoplasm, this.blood, this.experience);
            case ECTOPLASM -> new EssenceSet(this.aureal, amount, this.blood, this.experience);
            case BLOOD -> new EssenceSet(this.aureal, this.ectoplasm, amount, this.experience);
            case EXPERIENCE -> new EssenceSet(this.aureal, this.ectoplasm, this.blood, amount);
        };
    }

    public EssenceSet clamp(EssenceSet limits) {
        return new EssenceSet(
                Math.clamp(this.aureal, 0, limits.aureal),
                Math.clamp(this.ectoplasm, 0, limits.ectoplasm),
                Math.clamp(this.blood, 0, limits.blood),
                Math.clamp(this.experience, 0, limits.experience)
        );
    }

    public void forEach(BiConsumer<EssenceType, Integer> consumer) {
        for (EssenceType type : EssenceType.values()) {
            consumer.accept(type, this.get(type));
        }
    }

    public boolean hasMoreThan(EssenceSet definition) {
        for (EssenceType type : EssenceType.values()) {
            if (this.get(type) < definition.get(type)) {
                return false;
            }
        }
        return true;
    }

    public EssenceSet applyModifiers(List<EssenceModifier> modifiers, LootContext context) {
        if (modifiers.isEmpty()) {
            return this;
        }

        Map<EssenceType, Integer> values = new EnumMap<>(EssenceType.class);

        values.put(EssenceType.AUREAL, this.aureal);
        values.put(EssenceType.ECTOPLASM, this.ectoplasm);
        values.put(EssenceType.BLOOD, this.blood);
        values.put(EssenceType.EXPERIENCE, this.experience);

        List<EssenceModifier> sorted = modifiers.stream()
                .sorted(Comparator.comparingInt(EssenceModifier::getPriority))
                .toList();

        for (EssenceModifier modifier : sorted) {
            for (EssenceType type : EssenceType.values()) {
                if (modifier.matches(type)) {
                    values.computeIfPresent(type, (k, v) -> Math.max(0, modifier.modify(v, context)));
                }
            }
        }

        return EssenceSet.of(
                values.get(EssenceType.AUREAL),
                values.get(EssenceType.ECTOPLASM),
                values.get(EssenceType.BLOOD),
                values.get(EssenceType.EXPERIENCE)
        );
    }

    @Override
    public String toString() {
        return "EssencesDefinition{" +
                "aureal=" + this.aureal +
                ", ectoplasm=" + this.ectoplasm +
                ", blood=" + this.blood +
                ", experience=" + this.experience +
                '}';
    }
}
