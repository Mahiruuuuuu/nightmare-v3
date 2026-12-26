package com.nightmare;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class Nightmare implements ModInitializer {
	public static final String ID = "nightmare";
	public static EntityType<HollowEntity> HOLLOW;

	public static final SoundEvent THEME = sound("theme");
	public static final SoundEvent APPEAR = sound("appear");
	public static final SoundEvent WHISPER = sound("whisper");
	public static final SoundEvent STEPS = sound("steps");
	public static final SoundEvent STRIKE = sound("strike");
	public static final SoundEvent SCARE = sound("scare");
	public static final SoundEvent VANISH = sound("vanish");
	public static final SoundEvent HEARTBEAT = sound("heartbeat");

	public static EntityType<MutantEntity> MUTANT;
	public static final SoundEvent SCREECH = sound("screech");
	public static final SoundEvent CRUNCH = sound("crunch");
	public static final SoundEvent GURGLE = sound("gurgle");

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	private static SoundEvent sound(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id(name), SoundEvent.createVariableRangeEvent(id(name)));
	}

	@Override
	public void onInitialize() {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id("hollow"));
		HOLLOW = EntityType.Builder.<HollowEntity>of(HollowEntity::new, MobCategory.MONSTER)
				.sized(0.7F, 2.9F)
				.clientTrackingRange(10)
				.build(key);
		Registry.register(BuiltInRegistries.ENTITY_TYPE, key, HOLLOW);
		FabricDefaultAttributeRegistry.register(HOLLOW, HollowEntity.attributes());

		ResourceKey<EntityType<?>> mutantKey = ResourceKey.create(Registries.ENTITY_TYPE, id("mutant"));
		MUTANT = EntityType.Builder.<MutantEntity>of(MutantEntity::new, MobCategory.MONSTER)
				.sized(0.7F, 1.95F)
				.clientTrackingRange(10)
				.build(mutantKey);
		Registry.register(BuiltInRegistries.ENTITY_TYPE, mutantKey, MUTANT);
		FabricDefaultAttributeRegistry.register(MUTANT, MutantEntity.attributes());

		ServerTickEvents.END_SERVER_TICK.register(new Director()::tick);
		ServerTickEvents.END_SERVER_TICK.register(Hauntings::tick);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> Hauntings.clearAll());
	}
}
