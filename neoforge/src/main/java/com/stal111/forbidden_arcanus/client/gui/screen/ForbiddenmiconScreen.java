package com.stal111.forbidden_arcanus.client.gui.screen;

import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import com.stal111.forbidden_arcanus.client.codex.JeiRecipePages;
import com.stal111.forbidden_arcanus.client.codex.JeiCodexLookup;
import net.neoforged.fml.ModList;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import com.stal111.forbidden_arcanus.client.codex.multiblock.StructurePreview;
import com.stal111.forbidden_arcanus.client.codex.multiblock.CodexMultiblock;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.platform.Lighting;
import com.stal111.forbidden_arcanus.common.block.entity.forge.TierPredicate;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesDefinition;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.UpgradeTierResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.RitualInput;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.world.level.ItemLike;
import java.util.function.Supplier;
import java.util.Map;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.codex.CodexData;
import com.stal111.forbidden_arcanus.client.codex.CodexEntry;
import com.stal111.forbidden_arcanus.client.codex.HeldForbiddenomicon;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ForbiddenmiconScreen extends Screen {

    private static final net.minecraft.resources.ResourceLocation TEXTURE = ForbiddenArcanus.location("textures/gui/forbiddenmicon.png");
    private static final int WIDTH = 264;
    private static final int HEIGHT = 186;
    private static final int PAGE_WIDTH = 104;
    private static final int PAGE_TOP = 14;
    private static final int PAGE_BOTTOM = 156;
    private static final int[] PAGE_X = {18, 142};
    private static final int INDEX_ROWS = 7;
    private static final int TEXT_COLOR = 0x2B1D14;
    private static final int TITLE_COLOR = 0x5A1414;

    private static String lastChapter;
    private static final Map<String, Supplier<? extends ItemLike>> CHAPTER_ICONS = Map.of("nature", ModBlocks.EDELWOOD_LOG, "items", ModItems.DEORUM_INGOT, "equipment", ModItems.DEORUM_SWORD, "rituals", ModBlocks.HEPHAESTUS_FORGE_TIER_1);
    @Nullable
    private static CodexEntry lastEntry;
    private static int lastSpread;

    private String chapter;
    private static String query = "";
    private net.minecraft.client.gui.components.EditBox searchBox;
    @Nullable
    private CodexEntry entry;
    private int spread;
    private final List<List<PageElement>> pages = new ArrayList<>();
    @Nullable
    private ItemStack hoveredStack;
    private boolean hoveredResult;
    @Nullable
    private List<Component> hoveredText;
    @Nullable
    private CodexEntry hoveredLink;
    @Nullable
    private PageButton backButton;
    @Nullable
    private PageButton forwardButton;

    private static final class GoldPageButton extends PageButton {

        private static final ResourceLocation FORWARD = ResourceLocation.withDefaultNamespace("widget/page_forward");
        private static final ResourceLocation BACKWARD = ResourceLocation.withDefaultNamespace("widget/page_backward");
        private final boolean forward;

        GoldPageButton(int x, int y, boolean forward, OnPress onPress) {
            super(x, y, forward, onPress, true);
            this.forward = forward;
        }

        @Override
        public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            if (this.isHoveredOrFocused()) {
                graphics.setColor(1.0F, 0.9F, 0.45F, 1.0F);
            } else {
                graphics.setColor(0.93F, 0.7F, 0.2F, 1.0F);
            }
            graphics.blitSprite(this.forward ? FORWARD : BACKWARD, this.getX(), this.getY(), 23, 13);
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private float viewYaw = 225.0F;
    private float viewPitch = 30.0F;
    private int structureLayer = -1;
    @Nullable
    private CodexMultiblock shownStructure;
    private int[] structureArea = new int[4];
    private int[] layerButton = new int[4];
    private int[] previewButton = new int[4];
    private boolean dragging;

    public ForbiddenmiconScreen() {
        super(Component.translatable("item." + ForbiddenArcanus.MOD_ID + ".forbiddenmicon"));
        List<String> chapters = CodexData.usedCategories();
        this.chapter = lastChapter != null && chapters.contains(lastChapter) ? lastChapter : chapters.isEmpty() ? "items" : chapters.getFirst();
        this.entry = lastEntry;
        this.spread = lastSpread;
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new ForbiddenmiconScreen());
    }

    public static void openEntry(CodexEntry entry) {
        lastChapter = entry.category();
        lastEntry = entry;
        lastSpread = 0;
        open();
    }

    private int left() {
        return (this.width - WIDTH) / 2;
    }

    private int top() {
        return (this.height - HEIGHT) / 2;
    }

    private static final int SEARCH_WIDTH = 110;
    private static final int SEARCH_HEIGHT = 16;

    private int searchX() {
        return this.left() + WIDTH - SEARCH_WIDTH - 10;
    }

    private int searchY() {
        return this.top() - SEARCH_HEIGHT + 3;
    }

    private void renderSearchTab(GuiGraphics graphics) {
        int x = this.searchX();
        int y = this.searchY();
        boolean focused = this.searchBox != null && this.searchBox.isFocused();
        graphics.fill(x - 1, y, x + SEARCH_WIDTH + 1, y + SEARCH_HEIGHT, 0xFF21120C);
        graphics.fill(x, y - 1, x + SEARCH_WIDTH, y + SEARCH_HEIGHT, 0xFF21120C);
        graphics.fill(x, y, x + SEARCH_WIDTH, y + SEARCH_HEIGHT, focused ? 0xFFC99A00 : 0xFF8A5200);
        graphics.fill(x + 1, y + 1, x + SEARCH_WIDTH - 1, y + SEARCH_HEIGHT, 0xFF4A2A1A);
        graphics.fill(x + 2, y + 2, x + SEARCH_WIDTH - 2, y + SEARCH_HEIGHT, 0xFF5C3522);
    }

    private sealed interface PageElement permits Line, Icon, RecipeView, Forge, Structure, Materials, JeiView, Picture, Note {
    }

    private record Line(FormattedCharSequence text, int color, boolean centered, float scale) implements PageElement {
    }

    private record Icon(ItemStack stack, CodexEntry entry) implements PageElement {
    }

    private record RecipeView(RecipeHolder<?> recipe, ItemStack result) implements PageElement {
    }

    private record Structure(CodexMultiblock multiblock) implements PageElement {
    }

    private record Note(ItemStack stack, List<FormattedCharSequence> lines) implements PageElement {

        int height() {
            return Math.max(18, this.lines.size() * 9) + 4;
        }
    }

    private record Picture(ResourceLocation texture, int width, int height) implements PageElement {

        int shownHeight() {
            return PAGE_WIDTH * this.height / this.width;
        }
    }   

    private record JeiView(Object layout) implements PageElement {
    }

    private static boolean jei() {
        return ModList.get().isLoaded("jei") && JeiCodexLookup.runtime() != null;
    }

    private static final int RITUAL_HEIGHT = 12 + 2 + 77 + 2;
    private static final int RECIPE_HEIGHT = 12 + 68;

    private int jeiBlockHeight(List<PageElement> block, Object layout) {
        int width = JeiRecipePages.width(layout);
        int height = JeiRecipePages.height(layout);
        float scale = Math.min(1.0F, Math.min((float) PAGE_WIDTH / width, (float) (PAGE_BOTTOM - PAGE_TOP - 20) / height));
        return (block.size() - 1) * 12 + 6 + (int) Math.ceil(height * scale);
    }

    private List<PageElement> jeiPage(Object layout) {
        List<PageElement> page = new ArrayList<>();
        List<FormattedCharSequence> title = this.font.split(JeiRecipePages.title(layout).copy().withStyle(ChatFormatting.BOLD), PAGE_WIDTH);
        for (FormattedCharSequence line : title.subList(0, Math.min(2, title.size()))) {
            page.add(new Line(line, TITLE_COLOR, true, 1.0F));
        }
        page.add(new JeiView(layout));
        return page;
    }

    private record Materials(CodexMultiblock multiblock) implements PageElement {
    }

    private record Forge(Ritual ritual) implements PageElement {
    }

    private static final ResourceLocation FORGE_SMITHING_TEXTURE = ForbiddenArcanus.location("textures/gui/jei/hephaestus_forge/smithing.png");
    private static final ResourceLocation FORGE_UPGRADING_TEXTURE = ForbiddenArcanus.location("textures/gui/jei/hephaestus_forge/forge_upgrading.png");
    private static final ResourceLocation FORGE_ESSENCES_TEXTURE = ForbiddenArcanus.location("textures/gui/jei/hephaestus_forge/essences.png");
    private static final int FORGE_WIDTH = 148;
    private static final int FORGE_HEIGHT = 108;
    private static final int[][] FORGE_INPUTS = {{63, 13}, {82, 16}, {85, 35}, {82, 54}, {63, 57}, {44, 54}, {41, 35}, {44, 16}};

    private void layoutEntry(CodexEntry entry) {
        this.pages.clear();
        List<PageElement> page = new ArrayList<>();
        int height = 0;
        int lineHeight = 10;

        page.add(new Icon(entry.icon(), entry));
        for (FormattedCharSequence line : this.font.split(entry.title().copy().withStyle(ChatFormatting.BOLD), PAGE_WIDTH)) {
            page.add(new Line(line, TITLE_COLOR, true, 1.0F));
        }
        height = 42 + 12 * (page.size() - 1);

        for (CodexEntry.Page source : entry.pages()) {
            if (source instanceof CodexEntry.ItemNotesPage notes) {
                for (CodexEntry.ItemNotesPage.Note note : notes.notes()) {
                    Note element = new Note(new ItemStack(note.item()), this.font.split(note.text(), PAGE_WIDTH - 20));
                    if (height + element.height() > PAGE_BOTTOM - PAGE_TOP) {
                        this.pages.add(page);
                        page = new ArrayList<>();
                        height = 0;
                    }
                    page.add(element);
                    height += element.height();
                }
            } else if (source instanceof CodexEntry.ImagePage image) {
                Picture picture = new Picture(image.texture(), image.width(), image.height());
                if (height + picture.shownHeight() + 6 > PAGE_BOTTOM - PAGE_TOP) {
                    this.pages.add(page);
                    page = new ArrayList<>();
                    height = 0;
                }
                page.add(picture);
                height += picture.shownHeight() + 6;
            } else if (source instanceof CodexEntry.TextPage text) {
                String full = text.text().getString();
                List<Integer> cuts = sentenceCuts(full);
                int start = 0;
                while (start < full.length()) {
                    int room = (PAGE_BOTTOM - PAGE_TOP - height) / lineHeight;
                    if (room <= 0) {
                        this.pages.add(page);
                        page = new ArrayList<>();
                        height = 0;
                        continue;
                    }
                    int best = -1;
                    List<FormattedCharSequence> bestLines = List.of();
                    for (int cut : cuts) {
                        if (cut <= start) {
                            continue;
                        }
                        List<FormattedCharSequence> lines = this.withoutLeadingBlanks(this.font.split(slice(text.text(), start, cut), PAGE_WIDTH), height == 0);
                        if (lines.size() > room) {
                            break;
                        }
                        best = cut;
                        bestLines = lines;
                    }
                    boolean titlePageOnly = this.pages.isEmpty() && page.stream().allMatch(element -> element instanceof Icon || element instanceof Line line && line.centered());
                    if (best < 0) {
                        if (height > 0 && !titlePageOnly) {
                            this.pages.add(page);
                            page = new ArrayList<>();
                            height = 0;
                            continue;
                        }
                        int next = full.length();
                        for (int cut : cuts) {
                            if (cut > start) {
                                next = cut;
                                break;
                            }
                        }
                        List<FormattedCharSequence> lines = this.withoutLeadingBlanks(this.font.split(slice(text.text(), start, next), PAGE_WIDTH), true);
                        for (FormattedCharSequence line : lines) {
                            if (height + lineHeight > PAGE_BOTTOM - PAGE_TOP) {
                                this.pages.add(page);
                                page = new ArrayList<>();
                                height = 0;
                            }
                            page.add(new Line(line, TEXT_COLOR, false, 1.0F));
                            height += lineHeight;
                        }
                        start = next;
                        continue;
                    }
                    for (FormattedCharSequence line : bestLines) {
                        page.add(new Line(line, TEXT_COLOR, false, 1.0F));
                        height += lineHeight;
                    }
                    start = best;
                    if (start < full.length()) {
                        this.pages.add(page);
                        page = new ArrayList<>();
                        height = 0;
                    }
                }
            } else if (source instanceof CodexEntry.RitualPage ritualPage) {
                Optional<Ritual> ritual = findRitual(ritualPage.ritual());
                if (ritual.isEmpty()) {
                    continue;
                }
                if (!page.isEmpty() && height + RITUAL_HEIGHT > PAGE_BOTTOM - PAGE_TOP) {
                    this.pages.add(page);
                    page = new ArrayList<>();
                    height = 0;
                }
                String heading = ritual.get().result() instanceof UpgradeTierResult ? ".ritual.upgrade" : ".ritual";
                page.add(new Line(Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + heading).withStyle(ChatFormatting.BOLD).getVisualOrderText(), TITLE_COLOR, true, 1.0F));
                page.add(new Forge(ritual.get()));
                height += RITUAL_HEIGHT;
            } else if (source instanceof CodexEntry.CraftingPage crafting) {
                Optional<Object> jeiLayout = jei() ? JeiRecipePages.forOutput(new ItemStack(crafting.result()), crafting.recipe()) : Optional.empty();
                if (jeiLayout.isPresent()) {
                    List<PageElement> block = this.jeiPage(jeiLayout.get());
                    int blockHeight = this.jeiBlockHeight(block, jeiLayout.get());
                    if (!page.isEmpty() && height + blockHeight > PAGE_BOTTOM - PAGE_TOP) {
                    this.pages.add(page);
                    page = new ArrayList<>();
                    height = 0;
                }
                    page.addAll(block);
                    height += blockHeight;
                    continue;
                }
                Optional<RecipeHolder<?>> recipe = crafting.recipe() != null ? findRecipe(crafting.recipe()) : findRecipe(crafting.result());
                if (recipe.isEmpty()) {
                    continue;
                }
                if (!page.isEmpty() && height + RECIPE_HEIGHT > PAGE_BOTTOM - PAGE_TOP) {
                    this.pages.add(page);
                    page = new ArrayList<>();
                    height = 0;
                }
                page.add(new Line(recipeLabel(recipe.get()).copy().withStyle(ChatFormatting.BOLD).getVisualOrderText(), TITLE_COLOR, true, 1.0F));
                page.add(new RecipeView(recipe.get(), new ItemStack(crafting.result())));
                height += RECIPE_HEIGHT;
            } else if (source instanceof CodexEntry.MultiblockPage multiblockPage) {
                Optional<CodexMultiblock> multiblock = CodexMultiblock.byId(multiblockPage.structure());
                if (multiblock.isEmpty()) {
                    continue;
                }
                if (!page.isEmpty()) {
                    this.pages.add(page);
                }
                page = new ArrayList<>();
                page.add(new Line(multiblock.get().name().copy().withStyle(ChatFormatting.BOLD).getVisualOrderText(), TITLE_COLOR, true, 1.0F));
                page.add(new Structure(multiblock.get()));
                this.pages.add(page);
                page = new ArrayList<>();
                page.add(new Line(Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".structure.materials").withStyle(ChatFormatting.BOLD).getVisualOrderText(), TITLE_COLOR, true, 1.0F));
                page.add(new Materials(multiblock.get()));
                this.pages.add(page);
                page = new ArrayList<>();
                height = 0;
            }
        }
        if (!page.isEmpty()) {
            this.pages.add(page);
        }
    }

    private static String plain(FormattedCharSequence line) {
        StringBuilder builder = new StringBuilder();
        line.accept((index, style, codePoint) -> {
            builder.appendCodePoint(codePoint);
            return true;
        });
        return builder.toString();
    }

    private static List<Integer> sentenceCuts(String text) {
        List<Integer> cuts = new ArrayList<>();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean end = c == '.' || c == '!' || c == '?';
            boolean fullWidthEnd = c == '。' || c == '！' || c == '？';
            if (fullWidthEnd || end && (i + 1 >= text.length() || Character.isWhitespace(text.charAt(i + 1)))) {
                int cut = i + 1;
                while (cut < text.length() && text.charAt(cut) == ' ') {
                    cut++;
                }
                cuts.add(cut);
            }
        }
        if (cuts.isEmpty() || cuts.getLast() != text.length()) {
            cuts.add(text.length());
        }
        return cuts;
    }

    private static Component slice(Component text, int from, int to) {
        MutableComponent out = Component.empty();
        int[] position = {0};
        text.visit((style, part) -> {
            int partStart = position[0];
            int partEnd = partStart + part.length();
            int a = Math.max(partStart, from);
            int b = Math.min(partEnd, to);
            if (a < b) {
                out.append(Component.literal(part.substring(a - partStart, b - partStart)).withStyle(style));
            }
            position[0] = partEnd;
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    private List<FormattedCharSequence> withoutLeadingBlanks(List<FormattedCharSequence> lines, boolean freshPage) {
        int first = 0;
        while (freshPage && first < lines.size() && plain(lines.get(first)).isBlank()) {
            first++;
        }
        return lines.subList(first, lines.size());
    }

    private static boolean endsSentence(FormattedCharSequence line) {
        String text = plain(line).stripTrailing();
        return text.isEmpty() || text.endsWith(".") || text.endsWith("!") || text.endsWith("?") || text.endsWith(":");
    }

    private static Optional<Ritual> findRitual(net.minecraft.resources.ResourceLocation id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return Optional.empty();
        }
        return mc.level.registryAccess().registry(FARegistries.RITUAL).flatMap(registry -> registry.getOptional(id));
    }

    private static final List<Supplier<? extends RecipeType<?>>> RECIPE_TYPES = List.of(
            () -> RecipeType.CRAFTING, () -> RecipeType.SMITHING, ModRecipeTypes.CLIBANO_COMBUSTION::get, () -> RecipeType.SMELTING,
            () -> RecipeType.BLASTING, () -> RecipeType.SMOKING, () -> RecipeType.CAMPFIRE_COOKING, () -> RecipeType.STONECUTTING);

    private static Optional<RecipeHolder<?>> findRecipe(net.minecraft.resources.ResourceLocation id) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? Optional.empty() : mc.level.getRecipeManager().byKey(id).map(holder -> (RecipeHolder<?>) holder);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Optional<RecipeHolder<?>> findRecipe(net.minecraft.world.item.Item result) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return Optional.empty();
        }
        for (Supplier<? extends RecipeType<?>> type : RECIPE_TYPES) {
            Optional<RecipeHolder<?>> found = mc.level.getRecipeManager().getAllRecipesFor((RecipeType) type.get()).stream()
                    .map(holder -> (RecipeHolder<?>) holder)
                    .filter(holder -> ((RecipeHolder<?>) holder).value().getResultItem(mc.level.registryAccess()).is(result))
                    .findFirst();
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private static Component recipeLabel(RecipeHolder<?> holder) {
        RecipeType<?> type = holder.value().getType();
        String name = type == RecipeType.CRAFTING ? "crafting" : type == RecipeType.SMITHING ? "smithing" : type == RecipeType.SMELTING ? "smelting"
                : type == RecipeType.BLASTING ? "blasting" : type == RecipeType.SMOKING ? "smoking" : type == RecipeType.CAMPFIRE_COOKING ? "campfire"
                : type == RecipeType.STONECUTTING ? "stonecutting" : type == ModRecipeTypes.CLIBANO_COMBUSTION.get() ? "clibano" : "crafting";
        return Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + (name.equals("crafting") ? ".crafting" : ".recipe." + name));
    }

    private List<CodexEntry> indexEntries() {
        if (query.isBlank()) {
            return CodexData.entriesIn(this.chapter);
        }
        String needle = query.strip().toLowerCase(java.util.Locale.ROOT);
        return CodexData.entries().values().stream()
                .filter(entry -> entry.title().getString().toLowerCase(java.util.Locale.ROOT).contains(needle)
                        || entry.lookupItems().stream().anyMatch(item -> item.getDescription().getString().toLowerCase(java.util.Locale.ROOT).contains(needle)))
                .sorted(java.util.Comparator.comparing((CodexEntry entry) -> !entry.title().getString().toLowerCase(java.util.Locale.ROOT).contains(needle))
                        .thenComparing(entry -> CodexData.usedCategories().indexOf(entry.category()))
                        .thenComparingInt(CodexEntry::order))
                .toList();
    }

    private int spreadCount() {
        if (this.entry == null) {
            return Math.max(1, Mth.positiveCeilDiv(this.indexEntries().size(), INDEX_ROWS * 2));
        }
        return Math.max(1, Mth.positiveCeilDiv(this.pages.size(), 2));
    }

    @Override
    protected void init() {
        if (this.entry != null) {
            CodexEntry fresh = CodexData.entries().get(this.entry.id());
            this.entry = fresh;
        }
        if (this.entry != null) {
            this.layoutEntry(this.entry);
        }
        this.spread = Mth.clamp(this.spread, 0, this.spreadCount() - 1);

        int left = this.left();
        int top = this.top();
        this.backButton = this.addRenderableWidget(new GoldPageButton(left + 18, top + HEIGHT - 28, false, button -> this.turn(-1)));
        this.forwardButton = this.addRenderableWidget(new GoldPageButton(left + WIDTH - 41, top + HEIGHT - 28, true, button -> this.turn(1)));
        this.searchBox = this.addRenderableWidget(new net.minecraft.client.gui.components.EditBox(this.font, this.searchX() + 5, this.searchY() + 4, SEARCH_WIDTH - 10, 9,
                Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".search")));
        this.searchBox.setBordered(false);
        this.searchBox.setTextColor(0xFFF1E3B5);
        this.searchBox.setMaxLength(40);
        this.searchBox.setHint(Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".search.hint"));
        this.searchBox.setValue(query);
        this.searchBox.setResponder(value -> {
            if (!value.equals(query)) {
                query = value;
                this.entry = null;
                this.pages.clear();
                this.spread = 0;
                this.remember();
                this.tick();
            }
        });
        this.tick();
    }

    private void turn(int direction) {
        int target = this.spread + direction;
        if (target < 0 && this.entry != null) {
            if (query.isBlank()) {
                this.showChapter(this.chapter);
            } else {
                this.entry = null;
                this.spread = 0;
                this.remember();
                this.rebuildWidgets();
            }
            return;
        }
        if (target >= 0 && target < this.spreadCount()) {
            this.spread = target;
            HeldForbiddenomicon.flipPage();
            this.remember();
            this.tick();
        }
    }

    private void showChapter(String chapter) {
        this.chapter = chapter;
        query = "";
        this.entry = null;
        this.spread = 0;
        this.remember();
        this.rebuildWidgets();
    }

    private void showEntry(CodexEntry entry) {
        this.chapter = entry.category();
        this.entry = entry;
        this.spread = 0;
        HeldForbiddenomicon.flipPage();
        this.remember();
        this.rebuildWidgets();
    }

    private void remember() {
        lastChapter = this.chapter;
        lastEntry = this.entry;
        lastSpread = this.spread;
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        this.renderTabs(graphics, mouseX, mouseY);
        this.renderSearchTab(graphics);
        graphics.blit(TEXTURE, this.left(), this.top(), 0, 0, WIDTH, HEIGHT, 512, 256);
    }

    private void renderTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        List<String> chapters = CodexData.usedCategories();
        for (int i = 0; i < chapters.size(); i++) {
            String chapter = chapters.get(i);
            int x = this.left() - 26;
            int y = this.top() + 12 + i * 24;
            boolean selected = chapter.equals(this.chapter);
            boolean hovered = mouseX >= x && mouseX < x + 30 && mouseY >= y && mouseY < y + 20;
            int offset = selected ? 0 : hovered ? 3 : 6;
            graphics.fill(x + offset, y, x + 30, y + 20, 0xFF3A1E1E);
            graphics.fill(x + offset + 1, y + 1, x + 30, y + 19, selected ? 0xFF8C2B2B : 0xFF6A2222);
            ItemStack icon = CHAPTER_ICONS.containsKey(chapter) ? new ItemStack(CHAPTER_ICONS.get(chapter).get()) : CodexData.entriesIn(chapter).stream().findFirst().map(CodexEntry::icon).orElse(ItemStack.EMPTY);
            graphics.renderItem(icon, x + offset + 4, y + 2);
            if (hovered) {
                graphics.renderTooltip(this.font, chapterName(chapter), mouseX, mouseY);
            }
        }
    }

    private static Component chapterName(String chapter) {
        return Component.translatableWithFallback("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".chapter." + chapter, chapter.substring(0, 1).toUpperCase() + chapter.substring(1));
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.hoveredStack = null;
        this.hoveredResult = false;
        this.hoveredText = null;
        this.hoveredLink = null;

        if (this.entry == null) {
            this.renderIndex(graphics, mouseX, mouseY);
        } else {
            for (int side = 0; side < 2; side++) {
                int index = this.spread * 2 + side;
                if (index < this.pages.size()) {
                    this.renderPage(graphics, this.pages.get(index), this.left() + PAGE_X[side], this.top() + PAGE_TOP, mouseX, mouseY);
                }
            }
        }
        for (int side = 0; side < 2; side++) {
            if (this.pageHasContent(side)) {
                String number = String.valueOf(this.spread * 2 + side + 1);
                graphics.drawString(this.font, number, this.left() + PAGE_X[side] + PAGE_WIDTH / 2 - this.font.width(number) / 2, this.top() + HEIGHT - 22, 0x6B4E3A, false);
            }
        }

        if (this.hoveredText != null) {
            graphics.renderComponentTooltip(this.font, this.hoveredText, mouseX, mouseY);
        } else if (this.hoveredStack != null && !this.hoveredStack.isEmpty()) {
            graphics.renderTooltip(this.font, this.hoveredStack, mouseX, mouseY);
        }
    }

    private boolean pageHasContent(int side) {
        if (this.entry == null) {
            int first = this.spread * INDEX_ROWS * 2 + side * INDEX_ROWS;
            return side == 0 || first < this.indexEntries().size();
        }
        return this.spread * 2 + side < this.pages.size();
    }

    private void renderIndex(GuiGraphics graphics, int mouseX, int mouseY) {
        List<CodexEntry> entries = this.indexEntries();
        int first = this.spread * INDEX_ROWS * 2;

        Component title = (query.isBlank() ? chapterName(this.chapter) : Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".search")).copy().withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE);
        graphics.drawString(this.font, title, this.left() + PAGE_X[0] + PAGE_WIDTH / 2 - this.font.width(title) / 2, this.top() + PAGE_TOP, TITLE_COLOR, false);
        for (int i = 0; i < INDEX_ROWS * 2 && first + i < entries.size(); i++) {
            CodexEntry entry = entries.get(first + i);
            int side = i / INDEX_ROWS;
            int x = this.left() + PAGE_X[side];
            int y = this.top() + PAGE_TOP + 14 + (i % INDEX_ROWS) * 17;
            boolean hovered = mouseX >= x && mouseX < x + PAGE_WIDTH && mouseY >= y && mouseY < y + 16;
            if (hovered) {
                graphics.fill(x - 1, y - 1, x + PAGE_WIDTH, y + 17, 0x33FFFFFF);
            }
            if (!com.stal111.forbidden_arcanus.client.codex.EntryIcons.render(graphics, entry, x, y)) {
                graphics.renderItem(entry.icon(), x, y);
            }
            graphics.drawString(this.font, this.fit(entry.title().getString(), PAGE_WIDTH - 20), x + 19, y + 4, hovered ? TITLE_COLOR : TEXT_COLOR, false);
        }
    }

    private void renderPage(GuiGraphics graphics, List<PageElement> elements, int x, int y, int mouseX, int mouseY) {
        int cursor = y;
        for (PageElement element : elements) {
            switch (element) {
                case Icon icon -> {
                    graphics.pose().pushPose();
                    graphics.pose().translate(x + PAGE_WIDTH / 2.0F - 16, cursor + 2, 0);
                    graphics.pose().scale(2.0F, 2.0F, 1.0F);
                    if (!com.stal111.forbidden_arcanus.client.codex.EntryIcons.render(graphics, icon.entry(), 0, 0)) {
                        graphics.renderItem(icon.stack(), 0, 0);
                    }
                    graphics.pose().popPose();
                    graphics.fill(x + 10, cursor + 38, x + PAGE_WIDTH - 10, cursor + 39, 0x665A1414);
                    cursor += 42;
                }
                case Line line -> {
                    int lineX = line.centered() ? x + PAGE_WIDTH / 2 - this.font.width(line.text()) / 2 : x;
                    graphics.drawString(this.font, line.text(), lineX, cursor, line.color(), false);
                    this.linkUnderMouse(line, lineX, cursor, mouseX, mouseY).ifPresent(target -> {
                        this.hoveredLink = target;
                        this.hoveredText = List.of(Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".link", target.title()));
                    });
                    cursor += line.centered() ? 12 : 10;
                }
                case RecipeView recipe -> cursor = this.renderRecipe(graphics, recipe, x, cursor + 6, mouseX, mouseY);
                case Note note -> {
                    this.renderSlot(graphics, note.stack(), x, cursor + 1, mouseX, mouseY);
                    int lineY = cursor + (note.lines().size() == 1 ? 5 : 0);
                    for (FormattedCharSequence line : note.lines()) {
                        graphics.drawString(this.font, line, x + 20, lineY, TEXT_COLOR, false);
                        this.linkUnderMouse(new Line(line, TEXT_COLOR, false, 1.0F), x + 20, lineY, mouseX, mouseY).ifPresent(target -> {
                            this.hoveredLink = target;
                            this.hoveredText = List.of(Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".link", target.title()));
                        });
                        lineY += 9;
                    }
                    cursor += note.height();
                }
                case Picture picture -> {
                    int shown = picture.shownHeight();
                    graphics.fill(x - 1, cursor - 1, x + PAGE_WIDTH + 1, cursor + shown + 1, 0xFF3A2A1E);
                    graphics.blit(picture.texture(), x, cursor, PAGE_WIDTH, shown, 0, 0, picture.width(), picture.height(), picture.width(), picture.height());
                    cursor += shown + 6;
                }
                case JeiView view -> cursor = this.renderJei(graphics, view.layout(), x, cursor + 4, mouseX, mouseY);
                case Structure structure -> cursor = this.renderStructure(graphics, structure.multiblock(), x, cursor, mouseX, mouseY);
                case Materials materials -> cursor = this.renderMaterials(graphics, materials.multiblock(), x, cursor + 2, mouseX, mouseY);
                case Forge forge -> cursor = this.renderForge(graphics, forge.ritual(), x, cursor, mouseX, mouseY);
            }
        }
    }

    private int renderRecipe(GuiGraphics graphics, RecipeView view, int x, int y, int mouseX, int mouseY) {
        Recipe<?> any = view.recipe().value();
        long time = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime() / 20;
        int rowX = x + 6;
        int rowY = y + 18;
        if (any instanceof SmithingTransformRecipe smithing) {
            this.renderIngredient(graphics, smithing.template, rowX, rowY, time, mouseX, mouseY);
            this.renderIngredient(graphics, smithing.base, rowX + 20, rowY, time, mouseX, mouseY);
            this.renderIngredient(graphics, smithing.addition, rowX + 40, rowY, time, mouseX, mouseY);
            return this.renderResultArrow(graphics, view.result(), rowX + 58, rowY, mouseX, mouseY);
        }
        if (any instanceof AbstractCookingRecipe cooking) {
            this.renderIngredient(graphics, cooking.getIngredients().getFirst(), rowX + 14, rowY, time, mouseX, mouseY);
            int end = this.renderResultArrow(graphics, view.result(), rowX + 34, rowY, mouseX, mouseY);
            Component seconds = Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".recipe.time", String.format(java.util.Locale.ROOT, "%.1f", cooking.getCookingTime() / 20.0F));
            graphics.drawString(this.font, seconds, x + PAGE_WIDTH / 2 - this.font.width(seconds) / 2, rowY + 24, TEXT_COLOR, false);
            return end + 12;
        }
        if (!(any instanceof CraftingRecipe recipe)) {
            List<Ingredient> ingredients = any.getIngredients();
            int slotX = rowX + (ingredients.size() == 1 ? 14 : 0);
            for (Ingredient ingredient : ingredients.subList(0, Math.min(3, ingredients.size()))) {
                this.renderIngredient(graphics, ingredient, slotX, rowY, time, mouseX, mouseY);
                slotX += 20;
            }
            return this.renderResultArrow(graphics, view.result(), Math.max(slotX - 2, rowX + 34), rowY, mouseX, mouseY);
        }
        int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        List<Ingredient> ingredients = recipe.getIngredients();
        int gridX = x + 2;

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                int slotX = gridX + column * 18;
                int slotY = y + row * 18;
                graphics.fill(slotX, slotY, slotX + 17, slotY + 17, 0x40000000);
                int index = column < width ? row * width + column : -1;
                if (index >= 0 && index < ingredients.size()) {
                    ItemStack[] options = ingredients.get(index).getItems();
                    if (options.length > 0) {
                        this.renderSlot(graphics, options[(int) (time % options.length)], slotX + 1, slotY + 1, mouseX, mouseY);
                    }
                }
            }
        }
        graphics.drawString(this.font, "→", gridX + 58, y + 22, TEXT_COLOR, false);
        graphics.fill(gridX + 70, y + 17, gridX + 90, y + 37, 0x40000000);
        this.renderSlot(graphics, view.result(), gridX + 72, y + 19, mouseX, mouseY);
        return y + 60;
    }

    private int renderJei(GuiGraphics graphics, Object layout, int x, int y, int mouseX, int mouseY) {
        int width = JeiRecipePages.width(layout);
        int height = JeiRecipePages.height(layout);
        float scale = Math.min(1.0F, Math.min((float) PAGE_WIDTH / width, (float) (PAGE_BOTTOM - PAGE_TOP - 20) / height));
        float left = x + (PAGE_WIDTH - width * scale) / 2.0F;
        int localX = (int) Math.floor((mouseX - left) / scale);
        int localY = (int) Math.floor((mouseY - y) / scale);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(left, y, 0);
        pose.scale(scale, scale, 1.0F);
        JeiRecipePages.draw(layout, graphics, localX, localY);
        pose.popPose();
        if (localX >= 0 && localY >= 0 && localX < width && localY < height) {
            ItemStack stack = JeiRecipePages.stackUnderMouse(layout, localX, localY);
            if (!stack.isEmpty()) {
                this.hoveredStack = stack;
                this.hoveredResult = JeiRecipePages.isOutputUnderMouse(layout, localX, localY);
                List<Component> tooltip = JeiRecipePages.slotTooltip(layout, localX, localY);
                if (!tooltip.isEmpty()) {
                    this.hoveredText = tooltip;
                }
            } else {
                List<Component> tooltip = JeiRecipePages.categoryTooltip(layout, localX, localY);
                if (!tooltip.isEmpty()) {
                    this.hoveredText = tooltip;
                }
            }
        }
        return (int) (y + height * scale);
    }

    @Override
    public void tick() {
        super.tick();
        for (List<PageElement> page : this.pages) {
            for (PageElement element : page) {
                if (element instanceof JeiView view) {
                    JeiRecipePages.tick(view.layout());
                }
            }
        }
        if (this.backButton != null && this.forwardButton != null) {
            this.backButton.visible = this.spread > 0;
            this.forwardButton.visible = this.spread < this.spreadCount() - 1;
        }
    }

    private Optional<CodexEntry> linkUnderMouse(Line line, int lineX, int lineY, int mouseX, int mouseY) {
        if (mouseY < lineY || mouseY >= lineY + 9 || mouseX < lineX || mouseX >= lineX + this.font.width(line.text())) {
            return Optional.empty();
        }
        Style style = this.font.getSplitter().componentStyleAtWidth(line.text(), mouseX - lineX);
        if (style == null || style.getClickEvent() == null || style.getClickEvent().getAction() != ClickEvent.Action.CHANGE_PAGE) {
            return Optional.empty();
        }
        ResourceLocation id = ResourceLocation.tryParse(style.getClickEvent().getValue());
        return id == null ? Optional.empty() : Optional.ofNullable(CodexData.entries().get(id));
    }

    private static boolean inside(int[] area, double mouseX, double mouseY) {
        return mouseX >= area[0] && mouseX < area[0] + area[2] && mouseY >= area[1] && mouseY < area[1] + area[3];
    }

    private int renderStructure(GuiGraphics graphics, CodexMultiblock multiblock, int x, int y, int mouseX, int mouseY) {
        if (this.shownStructure != multiblock) {
            this.shownStructure = multiblock;
            this.structureLayer = -1;
            this.viewYaw = multiblock == CodexMultiblock.CLIBANO ? 270.0F : 225.0F;
        }
        int viewHeight = 92;
        this.structureArea = new int[]{x, y, PAGE_WIDTH, viewHeight};
        Minecraft mc = Minecraft.getInstance();
        BlockRenderDispatcher blockRenderer = mc.getBlockRenderer();
        double diagonal = Math.sqrt(multiblock.width() * multiblock.width() + multiblock.height() * multiblock.height() + multiblock.depth() * multiblock.depth());
        float scale = (float) Math.min(viewHeight * 0.9F / diagonal, 22.0F);

        graphics.enableScissor(x - 4, y, x + PAGE_WIDTH + 4, y + viewHeight);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + PAGE_WIDTH / 2.0F, y + viewHeight / 2.0F, 200.0F);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(this.viewPitch));
        pose.mulPose(Axis.YP.rotationDegrees(this.viewYaw));
        pose.translate(-multiblock.width() / 2.0F, -multiblock.height() / 2.0F, -multiblock.depth() / 2.0F);
        Lighting.setupForFlatItems();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        for (CodexMultiblock.Placed placed : multiblock.blocks(this.structureLayer)) {
            pose.pushPose();
            pose.translate(placed.pos().getX(), placed.pos().getY(), placed.pos().getZ());
            blockRenderer.renderSingleBlock(placed.part().display().get(), pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            pose.popPose();
        }
        buffers.endBatch();
        Lighting.setupFor3DItems();
        pose.popPose();
        graphics.disableScissor();

        int lineY = y + viewHeight + 2;
        Component layer = this.structureLayer < 0
                ? Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".structure.all_layers")
                : Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".structure.layer", this.structureLayer + 1, multiblock.height());
        int layerWidth = this.font.width(layer) + 8;
        this.layerButton = new int[]{x + PAGE_WIDTH / 2 - layerWidth / 2, lineY - 1, layerWidth, 10};
        boolean layerHovered = inside(this.layerButton, mouseX, mouseY);
        graphics.drawString(this.font, Component.literal("◀ ").append(layer).append(" ▶"), x + PAGE_WIDTH / 2 - (this.font.width(layer) + this.font.width("◀  ▶")) / 2, lineY, layerHovered ? TITLE_COLOR : TEXT_COLOR, false);

        boolean previewing = StructurePreview.current() == multiblock;
        Component preview = Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + (previewing ? ".structure.hide" : ".structure.show"));
        int previewWidth = this.font.width(preview) + 8;
        int previewY = lineY + 13;
        this.previewButton = new int[]{x + PAGE_WIDTH / 2 - previewWidth / 2, previewY - 2, previewWidth, 12};
        boolean previewHovered = inside(this.previewButton, mouseX, mouseY);
        graphics.fill(this.previewButton[0], this.previewButton[1], this.previewButton[0] + previewWidth, this.previewButton[1] + 12, previewHovered ? 0x665A1414 : 0x335A1414);
        graphics.drawString(this.font, preview, x + PAGE_WIDTH / 2 - this.font.width(preview) / 2, previewY, TITLE_COLOR, false);
        return previewY + 14;
    }

    private int renderMaterials(GuiGraphics graphics, CodexMultiblock multiblock, int x, int y, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        int rowY = y;
        for (var material : multiblock.materials().entrySet()) {
            ItemStack stack = new ItemStack(material.getKey());
            int needed = material.getValue();
            int have = mc.player == null ? 0 : mc.player.getInventory().countItem(material.getKey());
            this.renderSlot(graphics, stack, x, rowY, mouseX, mouseY);
            String count = (have >= needed ? "✔ " : "") + needed + "×";
            graphics.drawString(this.font, count, x + 18, rowY + 4, have >= needed ? 0x2E7D32 : TEXT_COLOR, false);
            graphics.drawString(this.font, this.fit(stack.getHoverName().getString(), PAGE_WIDTH - 22 - this.font.width(count)), x + 20 + this.font.width(count), rowY + 4, TEXT_COLOR, false);
            rowY += 18;
        }
        return rowY;
    }

    private void renderIngredient(GuiGraphics graphics, Ingredient ingredient, int x, int y, long time, int mouseX, int mouseY) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0x40000000);
        ItemStack[] options = ingredient.getItems();
        if (options.length > 0) {
            this.renderSlot(graphics, options[(int) (time % options.length)], x, y, mouseX, mouseY);
        }
    }

    private int renderResultArrow(GuiGraphics graphics, ItemStack result, int x, int y, int mouseX, int mouseY) {
        graphics.drawString(this.font, "→", x, y + 4, TEXT_COLOR, false);
        graphics.fill(x + 12, y - 2, x + 32, y + 18, 0x40000000);
        ItemStack before = this.hoveredStack;
        this.renderSlot(graphics, result, x + 14, y, mouseX, mouseY);
        this.hoveredResult |= this.hoveredStack != before;
        return y + 26;
    }

    private int renderForge(GuiGraphics graphics, Ritual ritual, int x, int y, int mouseX, int mouseY) {
        long time = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime() / 20;
        boolean upgrade = ritual.result() instanceof UpgradeTierResult;
        float scale = (float) PAGE_WIDTH / FORGE_WIDTH;
        int top = y + 2;
        double localX = (mouseX - x) / scale;
        double localY = (mouseY - top) / scale;

        graphics.pose().pushPose();
        graphics.pose().translate(x, top, 0);
        graphics.pose().scale(scale, scale, 1.0F);
        com.stal111.forbidden_arcanus.client.codex.BookPanel.tint(graphics);
        graphics.blit(upgrade ? FORGE_UPGRADING_TEXTURE : FORGE_SMITHING_TEXTURE, 0, 0, 0, 0, FORGE_WIDTH, FORGE_HEIGHT, 256, 256);
        com.stal111.forbidden_arcanus.client.codex.BookPanel.untint(graphics);

        int essencesY = upgrade ? 79 : 83;
        EssencesDefinition essences = ritual.requirements().essences();
        for (EssenceType type : EssenceType.values()) {
            int iconX = 41 + 16 * type.ordinal();
            graphics.blit(FORGE_ESSENCES_TEXTURE, iconX, essencesY, type.ordinal() * 13, 0, 12, 12, 64, 16);
            if (localX >= iconX && localX < iconX + 12 && localY >= essencesY && localY < essencesY + 12) {
                this.hoveredText = List.of(Component.translatable("jei.forbidden_arcanus.hephaestus_smithing.required_essence", type.getComponent(), essences.get(type)));
            }
        }

        if (!upgrade) {
            List<Holder<EnhancerDefinition>> enhancers = ritual.requirements().enhancers().stream().toList();
            for (int i = 0; i < Math.min(4, enhancers.size()); i++) {
                this.renderScaledSlot(graphics, enhancers.get(i).value().displayItem().value().getDefaultInstance(), 10, 12 + i * 21, localX, localY);
            }
        }

        List<Ingredient> pedestals = new ArrayList<>();
        for (RitualInput input : ritual.inputs()) {
            for (int i = 0; i < input.amount(); i++) {
                pedestals.add(input.ingredient());
            }
        }
        for (int i = 0; i < Math.min(pedestals.size(), FORGE_INPUTS.length); i++) {
            ItemStack[] options = pedestals.get(i).getItems();
            if (options.length > 0) {
                this.renderScaledSlot(graphics, options[(int) (time % options.length)], FORGE_INPUTS[i][0], FORGE_INPUTS[i][1], localX, localY);
            }
        }
        ItemStack[] mains = ritual.mainIngredient().getItems();
        ItemStack main = mains.length > 0 ? mains[(int) (time % mains.length)] : ItemStack.EMPTY;
        this.renderScaledSlot(graphics, main, 63, 35, localX, localY);

        TierPredicate tier = ritual.requirements().tier();
        if (upgrade) {
            this.renderScaledSlot(graphics, forgeItem(tier.tier()), 7, 35, localX, localY);
            ItemStack before = this.hoveredStack;
            this.renderScaledSlot(graphics, forgeItem(((UpgradeTierResult) ritual.result()).resultTier()), 123, 36, localX, localY);
            this.hoveredResult |= this.hoveredStack != before;
        } else {
            ItemStack before = this.hoveredStack;
            this.renderScaledSlot(graphics, ritual.result().getResultItem(main.copy()), 122, 35, localX, localY);
            this.hoveredResult |= this.hoveredStack != before;
            graphics.renderItem(forgeItem(tier.tier()), 122, 85);
            if (localX >= 122 && localX < 138 && localY >= 85 && localY < 101) {
                this.hoveredText = List.of(Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + ".ritual.tier" + (tier.matchExact() ? ".exact" : ""), tier.tier()));
            }
        }
        graphics.pose().popPose();
        return top + (int) Math.ceil(FORGE_HEIGHT * scale) + 2;
    }

    private void renderScaledSlot(GuiGraphics graphics, ItemStack stack, int x, int y, double localX, double localY) {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(this.font, stack, x, y);
        if (localX >= x && localX < x + 16 && localY >= y && localY < y + 16) {
            this.hoveredStack = stack;
        }
    }

    private static ItemStack forgeItem(int tier) {
        return new ItemStack(switch (Mth.clamp(tier, 1, 5)) {
            case 2 -> ModBlocks.HEPHAESTUS_FORGE_TIER_2.get();
            case 3 -> ModBlocks.HEPHAESTUS_FORGE_TIER_3.get();
            case 4 -> ModBlocks.HEPHAESTUS_FORGE_TIER_4.get();
            case 5 -> ModBlocks.HEPHAESTUS_FORGE_TIER_5.get();
            default -> ModBlocks.HEPHAESTUS_FORGE_TIER_1.get();
        });
    }

    private void renderSlot(GuiGraphics graphics, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(this.font, stack, x, y);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
            this.hoveredStack = stack;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.hoveredLink != null && this.hoveredLink != this.entry) {
            this.playClick();
            this.showEntry(this.hoveredLink);
            return true;
        }
        List<String> chapters = CodexData.usedCategories();
        for (int i = 0; i < chapters.size(); i++) {
            int x = this.left() - 26;
            int y = this.top() + 12 + i * 24;
            if (mouseX >= x && mouseX < x + 30 && mouseY >= y && mouseY < y + 20) {
                this.playClick();
                this.showChapter(chapters.get(i));
                return true;
            }
        }
        if (this.entry == null) {
            List<CodexEntry> entries = this.indexEntries();
            int first = this.spread * INDEX_ROWS * 2;
            for (int i = 0; i < INDEX_ROWS * 2 && first + i < entries.size(); i++) {
                int x = this.left() + PAGE_X[i / INDEX_ROWS];
                int y = this.top() + PAGE_TOP + 14 + (i % INDEX_ROWS) * 17;
                if (mouseX >= x && mouseX < x + PAGE_WIDTH && mouseY >= y && mouseY < y + 16) {
                    this.playClick();
                    this.showEntry(entries.get(first + i));
                    return true;
                }
            }
        } else if (button == 0 && this.shownStructure != null && this.structureVisible() && inside(this.layerButton, mouseX, mouseY)) {
            this.playClick();
            int next = this.structureLayer + 1;
            this.structureLayer = next >= this.shownStructure.height() ? -1 : next;
            return true;
        } else if (button == 0 && this.shownStructure != null && this.structureVisible() && inside(this.previewButton, mouseX, mouseY)) {
            this.playClick();
            StructurePreview.toggle(this.shownStructure);
            if (StructurePreview.current() != null) {
                this.onClose();
            }
            return true;
        } else if (button == 0 && this.shownStructure != null && this.structureVisible() && inside(this.structureArea, mouseX, mouseY)) {
            this.dragging = true;
            return true;
        } else if (button == 1) {
            this.showChapter(this.chapter);
            return true;
        } else if (button == 0 && this.hoveredResult && this.hoveredStack != null && !this.hoveredStack.isEmpty() && jei()) {
            this.playClick();
            JeiRecipePages.showRecipes(this.hoveredStack);
            return true;
        } else if (this.hoveredStack != null) {
            Optional<CodexEntry> linked = CodexData.findEntry(this.hoveredStack);
            if (linked.isPresent() && linked.get() != this.entry) {
                this.playClick();
                this.showEntry(linked.get());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging) {
            this.viewYaw += (float) dragX * 2.0F;
            this.viewPitch = Mth.clamp(this.viewPitch + (float) dragY * 2.0F, -10.0F, 90.0F);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean structureVisible() {
        if (this.entry == null) {
            return false;
        }
        for (int side = 0; side < 2; side++) {
            int index = this.spread * 2 + side;
            if (index < this.pages.size() && this.pages.get(index).stream().anyMatch(element -> element instanceof Structure)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.turn(scrollY > 0 ? -1 : 1);
        return true;
    }

    private void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private String fit(String text, int width) {
        if (this.font.width(text) <= width) {
            return text;
        }
        return this.font.plainSubstrByWidth(text, width - this.font.width("…")).stripTrailing() + "…";
    }
}
