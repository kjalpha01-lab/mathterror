package com.mathterror;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MathTerror.MOD_ID);

    public static final RegistryObject<SoundEvent> WENDIGO_AMBIENT = reg("wendigo_ambient");
    public static final RegistryObject<SoundEvent> WENDIGO_HURT = reg("wendigo_hurt");
    public static final RegistryObject<SoundEvent> WENDIGO_DEATH = reg("wendigo_death");
    public static final RegistryObject<SoundEvent> WENDIGO_ATTACK = reg("wendigo_attack");
    public static final RegistryObject<SoundEvent> WENDIGO_STEP = reg("wendigo_step");
    public static final RegistryObject<SoundEvent> WENDIGO_SCREAM = reg("wendigo_scream");
    public static final RegistryObject<SoundEvent> WENDIGO_HEARTBEAT = reg("wendigo_heartbeat");

    private ModSounds() {}

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(MathTerror.id(name)));
    }
}
