package com.stal111.forbidden_arcanus.client.codex;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;

public record CodexEntry(ResourceLocation id, String category, ItemStack icon, Component title, Set<Item> lookupItems, List<Page> pages, int order) {

    public sealed interface Page permits TextPage, CraftingPage, RitualPage, MultiblockPage, ImagePage, ItemNotesPage {
    }

    public record TextPage(Component text) implements Page {
    }

    public record CraftingPage(Item result, @org.jetbrains.annotations.Nullable net.minecraft.resources.ResourceLocation recipe) implements Page {

        public CraftingPage(Item result) {
            this(result, null);
        }
    }

    public record RitualPage(ResourceLocation ritual) implements Page {
    }

    public record MultiblockPage(String structure) implements Page {
    }

    public record ItemNotesPage(List<Note> notes) implements Page {
        public record Note(Item item, Component text) {
        }
    }

    public record ImagePage(ResourceLocation texture, int width, int height) implements Page {
    }
}
