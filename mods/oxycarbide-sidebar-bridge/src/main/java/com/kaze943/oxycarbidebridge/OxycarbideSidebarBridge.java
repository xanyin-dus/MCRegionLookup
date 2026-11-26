package com.kaze943.oxycarbidebridge;

import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.PlaceholderResult;
import eu.pb4.placeholders.api.Placeholders;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public final class OxycarbideSidebarBridge implements ModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("Oxycarbide Sidebar Bridge");
	private static final AtomicBoolean ACCESS_ERROR_LOGGED = new AtomicBoolean();
	private static final Map<UUID, Integer> WELCOME_TICKS = new HashMap<>();
	private static OxycarbideAccess access;

	@Override
	public void onInitialize() {
		registerWelcomeSidebar();

		if (!FabricLoader.getInstance().isModLoaded("oxycarbide")) {
			LOGGER.warn("Oxycarbide is not installed; its sidebar placeholders will not be registered.");
			return;
		}

		try {
			access = OxycarbideAccess.load();
		} catch (ReflectiveOperationException exception) {
			throw new IllegalStateException("Unsupported Oxycarbide API; expected version 0.2.0.", exception);
		}

		Placeholders.register(new Identifier("oxycarbide", "coins"), this::coins);
		Placeholders.register(new Identifier("oxycarbide", "title"), this::title);
		LOGGER.info("Registered %oxycarbide:coins% and %oxycarbide:title% placeholders.");
	}

	private void registerWelcomeSidebar() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			runSidebarCommand(player, "welcome");
			WELCOME_TICKS.put(player.getUuid(), 200);
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				WELCOME_TICKS.remove(handler.getPlayer().getUuid()));

		ServerTickEvents.END_SERVER_TICK.register(this::tickWelcomeSidebar);
	}

	private void tickWelcomeSidebar(MinecraftServer server) {
		Iterator<Map.Entry<UUID, Integer>> iterator = WELCOME_TICKS.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Integer> entry = iterator.next();
			int ticksLeft = entry.getValue() - 1;
			if (ticksLeft > 0) {
				entry.setValue(ticksLeft);
				continue;
			}

			ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
			if (player != null) {
				runSidebarCommand(player, "hub");
			}
			iterator.remove();
		}
	}

	private void runSidebarCommand(ServerPlayerEntity player, String style) {
		player.getServer().getCommandManager().executeWithPrefix(player.getCommandSource(), "sidebar " + style);
	}

	private PlaceholderResult coins(PlaceholderContext context, String argument) {
		if (!context.hasPlayer()) {
			return PlaceholderResult.invalid("A player context is required.");
		}

		try {
			Object treasury = access.treasuryGet.invoke(null);
			Object balance = access.balance.invoke(treasury, context.player().getUuid());
			if (balance instanceof Number number) {
				return PlaceholderResult.value(Text.literal(Long.toString(number.longValue())));
			}
			return accessFailure("Oxycarbide returned a non-numeric balance.", null);
		} catch (ReflectiveOperationException exception) {
			return accessFailure("Could not read the Oxycarbide balance.", exception);
		}
	}

	private PlaceholderResult title(PlaceholderContext context, String argument) {
		if (!context.hasPlayer()) {
			return PlaceholderResult.invalid("A player context is required.");
		}

		try {
			Object manager = access.titlesGet.invoke(null);
			Object titleId = access.wornId.invoke(manager, context.player().getUuid());
			if (titleId == null || titleId.toString().isBlank()) {
				return PlaceholderResult.value(Text.literal("未佩戴"));
			}

			Object definition = access.titleGet.invoke(manager, titleId.toString());
			if (definition == null) {
				return PlaceholderResult.value(Text.literal("未佩戴"));
			}

			Object titleText = access.titleText.get(definition);
			Object titleColor = access.titleColor.get(definition);
			if (titleText instanceof String text && titleColor instanceof String color) {
				Object renderedTitle = access.renderTitle.invoke(null, text, color);
				if (renderedTitle instanceof Text formattedTitle) {
					return PlaceholderResult.value(formattedTitle);
				}
			}
			return accessFailure("Oxycarbide returned an invalid title.", null);
		} catch (ReflectiveOperationException exception) {
			return accessFailure("Could not read the Oxycarbide title.", exception);
		}
	}

	private PlaceholderResult accessFailure(String message, Throwable cause) {
		if (ACCESS_ERROR_LOGGED.compareAndSet(false, true)) {
			if (cause == null) {
				LOGGER.error(message);
			} else {
				LOGGER.error(message, cause);
			}
		}
		return PlaceholderResult.invalid(message);
	}

	private record OxycarbideAccess(
			Method treasuryGet,
			Method balance,
			Method titlesGet,
			Method wornId,
			Method titleGet,
			Method renderTitle,
			Field titleText,
			Field titleColor
	) {
		private static OxycarbideAccess load() throws ReflectiveOperationException {
			ClassLoader classLoader = OxycarbideSidebarBridge.class.getClassLoader();
			Class<?> treasuryClass = Class.forName(
					"com.kaze943.oxycarbide.treasury.TreasuryManager", true, classLoader);
			Class<?> titlesClass = Class.forName(
					"com.kaze943.oxycarbide.title.TitlesManager", true, classLoader);
			Class<?> definitionClass = Class.forName(
					"com.kaze943.oxycarbide.title.TitleDefinition", true, classLoader);
			Class<?> colorsClass = Class.forName(
					"com.kaze943.oxycarbide.title.TitleColors", true, classLoader);
			Class<?> uuidClass = UUID.class;

			return new OxycarbideAccess(
					treasuryClass.getMethod("get"),
					treasuryClass.getMethod("balance", uuidClass),
					titlesClass.getMethod("get"),
					titlesClass.getMethod("wornId", uuidClass),
					titlesClass.getMethod("get", String.class),
					colorsClass.getMethod("render", String.class, String.class),
					definitionClass.getField("text"),
					definitionClass.getField("color")
			);
		}
	}
}
