package com.stal111.forbidden_arcanus.client.codex;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class CodexData {

    public static final List<String> CATEGORIES = List.of("nature", "items", "blocks", "equipment", "rituals");

    private static Map<ResourceLocation, CodexEntry> entries;

    private CodexData() {
    }

    public static void invalidate() {
        entries = null;
    }

    public static Map<ResourceLocation, CodexEntry> entries() {
        if (entries == null) {
            entries = load();
        }
        return entries;
    }

    public static List<CodexEntry> entriesIn(String category) {
        return entries().values().stream().filter(entry -> entry.category().equals(category)).toList();
    }

    public static List<String> usedCategories() {
        List<String> used = new ArrayList<>();
        for (String category : CATEGORIES) {
            if (!entriesIn(category).isEmpty()) {
                used.add(category);
            }
        }
        entries().values().stream().map(CodexEntry::category).filter(c -> !used.contains(c)).distinct().forEach(used::add);
        return used;
    }

    public static Optional<CodexEntry> findEntry(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return entries().values().stream().filter(entry -> entry.lookupItems().contains(stack.getItem())).findFirst();
    }

    private static Map<ResourceLocation, CodexEntry> load() {
        List<CodexEntry> loaded = new ArrayList<>();

        Minecraft.getInstance().getResourceManager().listResources("forbiddenmicon", path -> path.getPath().endsWith(".json")).forEach((location, resource) -> {
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                String path = location.getPath();
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), path.substring("forbiddenmicon/".length(), path.length() - ".json".length()));
                parse(id, json).ifPresent(loaded::add);
            } catch (Exception e) {
                ForbiddenArcanus.LOGGER.warn("Could not read Forbiddenmicon entry {}", location, e);
            }
        });
        loaded.sort(Comparator.comparingInt(CodexEntry::order).thenComparing((CodexEntry entry) -> entry.title().getString()));

        Map<ResourceLocation, CodexEntry> map = new LinkedHashMap<>();
        loaded.forEach(entry -> map.put(entry.id(), entry));
        return map;
    }

    private static Optional<Item> item(String id) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).filter(item -> item != Items.AIR);
    }

    private static Optional<CodexEntry> parse(ResourceLocation id, JsonObject json) {
        String iconId = json.has("icon") ? json.get("icon").getAsString() : json.getAsJsonObject("topic").get("item").getAsString();
        Optional<Item> icon = item(iconId);
        if (icon.isEmpty()) {
            return Optional.empty();
        }
        String category = json.has("category") ? json.get("category").getAsString().toLowerCase() : "items";
        Component title = json.has("title") ? Component.translatableWithFallback(json.get("title").getAsString(), json.get("title").getAsString()) : new ItemStack(icon.get()).getHoverName();

        Set<Item> lookup = new LinkedHashSet<>();
        lookup.add(icon.get());
        if (json.has("items")) {
            for (JsonElement element : json.getAsJsonArray("items")) {
                item(element.getAsString()).ifPresent(lookup::add);
            }
        }

        List<CodexEntry.Page> pages = new ArrayList<>();
        if (json.has("description")) {
            pages.add(new CodexEntry.TextPage(text(json.get("description").getAsString())));
            pages.add(new CodexEntry.CraftingPage(icon.get()));
        }
        JsonArray pageArray = json.has("pages") ? json.getAsJsonArray("pages") : new JsonArray();
        for (JsonElement element : pageArray) {
            JsonObject page = element.getAsJsonObject();
            switch (page.get("type").getAsString()) {
                case "text" -> pages.add(new CodexEntry.TextPage(text(page.get("text").getAsString())));
                case "items" -> {
                    List<CodexEntry.ItemNotesPage.Note> notes = new ArrayList<>();
                    for (JsonElement note : page.getAsJsonArray("notes")) {
                        JsonObject object = note.getAsJsonObject();
                        item(object.get("item").getAsString()).ifPresent(item -> notes.add(new CodexEntry.ItemNotesPage.Note(item, text(object.get("text").getAsString()))));
                    }
                    pages.add(new CodexEntry.ItemNotesPage(notes));
                }
                case "image" -> pages.add(new CodexEntry.ImagePage(ResourceLocation.parse(page.get("texture").getAsString()), page.get("width").getAsInt(), page.get("height").getAsInt()));
                case "multiblock" -> pages.add(new CodexEntry.MultiblockPage(page.get("structure").getAsString()));
                case "ritual" -> pages.add(new CodexEntry.RitualPage(ResourceLocation.parse(page.get("ritual").getAsString())));
                case "crafting" -> item(page.has("item") ? page.get("item").getAsString() : iconId).ifPresent(item -> pages.add(new CodexEntry.CraftingPage(item,
                        page.has("recipe") ? ResourceLocation.parse(page.get("recipe").getAsString()) : null)));
                default -> ForbiddenArcanus.LOGGER.warn("Unknown Forbiddenmicon page type in {}: {}", id, page.get("type"));
            }
        }
        int order = json.has("order") ? json.get("order").getAsInt() : 1000;
        return Optional.of(new CodexEntry(id, category, new ItemStack(icon.get()), title, lookup, pages, order));
    }

    private static final Pattern LINK = Pattern.compile("\\[([^\\]]+)]\\(([a-z0-9_.-]+:[a-z0-9_/.-]+)\\)");
    public static final int LINK_COLOR = 0x8A5200;

    private static Component text(String key) {
        String value = net.minecraft.locale.Language.getInstance().getOrDefault(key, key);
        Matcher matcher = LINK.matcher(value);
        if (!matcher.find()) {
            return Component.literal(value);
        }
        MutableComponent result = Component.empty();
        int last = 0;
        do {
            result.append(value.substring(last, matcher.start()));
            result.append(Component.literal(matcher.group(1)).withStyle(style -> style.withColor(LINK_COLOR).withBold(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.CHANGE_PAGE, matcher.group(2)))));
            last = matcher.end();
        } while (matcher.find());
        result.append(value.substring(last));
        return result;
    }
}
