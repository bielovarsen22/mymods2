package ua.epicmeteor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.AnimationManager.AnimationRegistryEvent;
import yesman.epicfight.api.animation.property.AnimationProperty.ActionAnimationProperty;
import yesman.epicfight.api.animation.types.ActionAnimation;
import yesman.epicfight.gameasset.Armatures;

@Mod(EpicMeteor.MODID)
public class EpicMeteor {
    public static final String MODID = "epicmeteor";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<EntityType<MeteorEntity>> METEOR = ENTITIES.register("meteor",
            () -> EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                    .sized(MeteorEntity.SIZE, MeteorEntity.SIZE)
                    .clientTrackingRange(8)
                    .updateInterval(20)
                    .noSave()
                    .noSummon()
                    .build(id("meteor").toString()));

    public static AnimationAccessor<ActionAnimation> CAST_ANIMATION;

    public EpicMeteor() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        bus.addListener(this::registerAnimations);
        Network.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    private void registerAnimations(AnimationRegistryEvent event) {
        event.newBuilder(MODID, builder -> CAST_ANIMATION = builder.nextAccessor("biped/skill/meteor_cast",
                accessor -> new ActionAnimation(0.2F, accessor, Armatures.BIPED)
                        .addProperty(ActionAnimationProperty.STOP_MOVEMENT, true)));
    }
}
