package com.mathterror;

import com.mathterror.entity.WendigoEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MathTerror.MOD_ID);

    // Hitbox do tamanho de um jogador (passa por portas e túneis de 2 blocos).
    public static final RegistryObject<EntityType<WendigoEntity>> WENDIGO = ENTITY_TYPES.register("wendigo",
            () -> EntityType.Builder.of(WendigoEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build("wendigo"));

    private ModEntities() {}
}
