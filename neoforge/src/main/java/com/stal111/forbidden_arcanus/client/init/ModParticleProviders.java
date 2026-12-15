package com.stal111.forbidden_arcanus.client.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.particle.*;
import com.stal111.forbidden_arcanus.core.init.ModParticles;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.valhelsia.valhelsia_core.api.client.registry.helper.ParticleProviderRegistryHelper;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;

import java.util.function.Supplier;

public class ModParticleProviders {

    public static final ParticleProviderRegistryHelper HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.PARTICLE_PROVIDER);

    public static final Supplier<ParticleProvider<SimpleParticleType>> SOUL = register(ModParticles.SOUL, SoulParticle.Factory::new);
    public static final Supplier<ParticleProvider<SimpleParticleType>> AUREAL_MOTE = register(ModParticles.AUREAL_MOTE, AurealMoteParticle.Factory::new);
    public static final Supplier<ParticleProvider<SimpleParticleType>> MAGIC_EXPLOSION = register(ModParticles.MAGIC_EXPLOSION, HugeExplosionParticle.Provider::new);
    public static final Supplier<ParticleProvider<SimpleParticleType>> HUGE_MAGIC_EXPLOSION = HELPER.register(ModParticles.HUGE_MAGIC_EXPLOSION, new HugeMagicExplosionParticle.Factory());
    public static final Supplier<ParticleProvider<SimpleParticleType>> MAGNETIC_GLOW = register(ModParticles.MAGNETIC_GLOW, MagneticGlowProvider::new);
    public static final Supplier<ParticleProvider<EssenceDropParticleOption>> AUREAL_DROP = register(ModParticles.AUREAL_DROP, EssenceDropParticle.Provider::new);
    public static final Supplier<ParticleProvider<EssenceDropParticleOption>> ECTOPLASM_DROP = register(ModParticles.ECTOPLASM_DROP, EssenceDropParticle.Provider::new);
    public static final Supplier<ParticleProvider<EssenceDropParticleOption>> BLOOD_DROP = register(ModParticles.BLOOD_DROP, EssenceDropParticle.Provider::new);
    public static final Supplier<ParticleProvider<EssenceDropParticleOption>> EXPERIENCE_DROP = register(ModParticles.EXPERIENCE_DROP, EssenceDropParticle.Provider::new);
    public static final Supplier<ParticleProvider<SimpleParticleType>> MAGIC_GLINT = register(ModParticles.MAGIC_GLINT, sprites -> new OpaqueAnimatedParticle.Factory(sprites, 9));
    public static final Supplier<ParticleProvider<SimpleParticleType>> MAGIC_HIT = register(ModParticles.MAGIC_HIT, sprites -> new OpaqueAnimatedParticle.Factory(sprites, 4));
    public static final Supplier<ParticleProvider<ColorParticleOption>> SPELL_EXPLOSION = register(ModParticles.SPELL_EXPLOSION, SpellExplosionProvider::new);

    public static <O extends ParticleOptions> RegistryEntry<ParticleProvider<?>, ParticleProvider<O>> register(
            RegistryEntry<ParticleType<?>, ? extends ParticleType<O>> particleType,
            ParticleResources.SpriteParticleRegistration<O> registration
    ) {
        return HELPER.register(particleType, () -> ParticleResources.instantiateSpriteParticleRegistration(particleType.get(), registration));
    }
}
