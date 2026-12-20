package com.soundswap.client.gui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.soundswap.client.EventType;
import com.soundswap.client.SoundLibrary;
import com.soundswap.client.SoundPlayer;
import com.soundswap.client.SwapConfig;

/** Per event: one fixed sound, or shuffle with a group of sounds you pick yourself. */
public final class SoundPickerScreen extends Screen {
	private static final int ROW_H = 22;

	private final Screen parent;
	private final EventType type;
	private final SwapConfig.EventSetting s;

	private Ui.Frame f;
	private List<String> files = List.of();
	private List<String> entries = new ArrayList<>();
	private int page, pages, firstIndex, visibleRows, listTop, listLabelY, pageLabelY;

	public SoundPickerScreen(Screen parent, EventType type) {
		super(Component.literal("Choose sound"));
		this.parent = parent;
		this.type = type;
		this.s = SwapConfig.get().event(type);
	}

	@Override
	protected void init() {
		f = Ui.frame(this.width, this.height);
		files = SoundLibrary.list(false);
		entries = new ArrayList<>();
		if (!s.shuffle) entries.add(""); // "default / none" only for a single fixed sound
		entries.addAll(files);

		int gap = 4;
		int half = (f.iw() - gap) / 2;
		int y = f.py() + 40;

		this.addRenderableWidget(Ui.button(
				s.shuffle ? Component.literal("Mode: SHUFFLE (random from your selection)").withStyle(ChatFormatting.YELLOW)
						: Component.literal("Mode: single sound  (click for shuffle)"),
				b -> {
					s.shuffle = !s.shuffle;
					if (s.shuffle && s.pool.isEmpty() && !s.sound.isBlank()) s.pool.add(s.sound);
					SwapConfig.save();
					page = 0;
					this.rebuildWidgets();
				}, f.ix(), y, f.iw(), 20));

		if (s.shuffle) {
			y += 24;
			this.addRenderableWidget(Ui.button("All on", b -> {
				s.pool.clear();
				s.pool.addAll(files);
				SwapConfig.save();
				this.rebuildWidgets();
			}, f.ix(), y, half, 20));
			this.addRenderableWidget(Ui.button("All off", b -> {
				s.pool.clear();
				SwapConfig.save();
				this.rebuildWidgets();
			}, f.ix() + half + gap, y, f.iw() - half - gap, 20));

			Map<String, List<String>> packs = packs();
			if (!packs.isEmpty()) {
				y += 24;
				int n = Math.min(3, packs.size());
				int w = (f.iw() - (n - 1) * gap) / n;
				int i = 0;
				for (Map.Entry<String, List<String>> e : packs.entrySet()) {
					if (i >= n) break;
					List<String> members = e.getValue();
					boolean all = s.pool.containsAll(members);
					String label = Ui.fit(this.font, e.getKey() + " (" + members.size() + ")", w - 12);
					int bx = f.ix() + i * (w + gap);
					int bw = i == n - 1 ? f.iw() - i * (w + gap) : w;
					this.addRenderableWidget(Ui.button(
							all ? Component.literal(label).withStyle(ChatFormatting.GREEN) : Component.literal(label),
							b -> {
								if (s.pool.containsAll(members)) s.pool.removeAll(members);
								else for (String m : members) if (!s.pool.contains(m)) s.pool.add(m);
								SwapConfig.save();
								this.rebuildWidgets();
							}, bx, y, bw, 20));
					i++;
				}
			}
		}

		listLabelY = y + 28;
		listTop = listLabelY + 14;
		int backY = f.bottom() - 26;
		int pagingY = backY - 24;
		int listBottom = pagingY - 4;
		visibleRows = Math.max(1, (listBottom - listTop) / ROW_H);
		pages = Math.max(1, (entries.size() + visibleRows - 1) / visibleRows);
		if (page >= pages) page = pages - 1;
		firstIndex = page * visibleRows;

		int ly = listTop;
		for (int i = firstIndex; i < Math.min(entries.size(), firstIndex + visibleRows); i++) {
			String name = entries.get(i);
			int stateW = 52;
			int stateX = f.ix() + f.iw() - stateW;
			if (!name.isEmpty()) {
				this.addRenderableWidget(Ui.button("\u25B6", b -> SoundPlayer.test(false, name, s.volume), stateX - 24, ly, 20, 20));
			}
			this.addRenderableWidget(Ui.button(stateLabel(name), b -> {
				if (s.shuffle) {
					if (!s.pool.remove(name)) s.pool.add(name);
				} else {
					s.sound = name;
				}
				SwapConfig.save();
				this.rebuildWidgets();
			}, stateX, ly, stateW, 20));
			ly += ROW_H;
		}

		pageLabelY = pagingY + 6;
		this.addRenderableWidget(Ui.button("<", b -> turnPage(-1), f.ix(), pagingY, 30, 20));
		this.addRenderableWidget(Ui.button(">", b -> turnPage(1), f.ix() + f.iw() - 30, pagingY, 30, 20));
		this.addRenderableWidget(Ui.button("Done", b -> this.onClose(), f.ix(), backY, f.iw(), 20));
	}

	private Component stateLabel(String name) {
		boolean on = s.shuffle ? s.pool.contains(name) : s.sound.equals(name);
		if (s.shuffle) return on ? Component.literal("On").withStyle(ChatFormatting.GREEN) : Component.literal("Off").withStyle(ChatFormatting.GRAY);
		return on ? Component.literal("Chosen").withStyle(ChatFormatting.GREEN) : Component.literal("Pick");
	}

	/** Groups of numbered files, e.g. mommy_asmr_01 ... mommy_asmr_10 become the pack "mommy_asmr". */
	private Map<String, List<String>> packs() {
		Map<String, List<String>> map = new LinkedHashMap<>();
		for (String file : files) {
			String base = Ui.stripExt(file);
			String key = base.replaceAll("_?\\d+$", "");
			if (!key.isEmpty() && !key.equals(base)) map.computeIfAbsent(key, k -> new ArrayList<>()).add(file);
		}
		map.values().removeIf(list -> list.size() < 3);
		return map;
	}

	private void turnPage(int dir) {
		int target = page + dir;
		if (target < 0 || target >= pages) return;
		page = target;
		this.rebuildWidgets();
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Ui.panel(g, f);
		String sub = type.label + (s.shuffle ? "  -  shuffle: " + s.poolCount() + " selected" : "");
		Ui.header(g, this.font, f, "Choose sound", sub, s.shuffle ? Ui.YELLOW : Ui.GRAY);

		g.drawString(this.font, "Your sounds", f.ix(), listLabelY, Ui.GRAY);
		String count = entries.isEmpty() ? "empty" : (firstIndex + 1) + "-" + Math.min(entries.size(), firstIndex + visibleRows) + " of " + entries.size();
		g.drawString(this.font, count, f.ix() + f.iw() - this.font.width(count), listLabelY, Ui.DIM);

		int ly = listTop;
		for (int i = firstIndex; i < Math.min(entries.size(), firstIndex + visibleRows); i++) {
			String name = entries.get(i);
			if ((i - firstIndex) % 2 == 0) Ui.stripe(g, f, ly - 1, ROW_H);
			boolean on = s.shuffle ? s.pool.contains(name) : s.sound.equals(name);
			String text = name.isEmpty() ? (type.replacesVanilla ? "Default Minecraft sound" : "No extra sound") : Ui.stripExt(name);
			g.drawString(this.font, Ui.fit(this.font, text, f.iw() - 90), f.ix() + 2, ly + 6, on ? Ui.GREEN : Ui.WHITE);
			ly += ROW_H;
		}
		g.drawCenteredString(this.font, (page + 1) + " / " + pages, this.width / 2, pageLabelY, Ui.GRAY);

		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public void onClose() {
		SoundPlayer.stopTest();
		this.minecraft.setScreen(parent);
	}
}
