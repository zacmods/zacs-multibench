package com.zacmods.multibench.client;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

import com.zacmods.multibench.MultibenchMod;

final class RecipeId {
	static final ResourceKey<Recipe<?>> ID = ResourceKey.create(Registries.RECIPE, MultibenchMod.id("multibench"));
}
