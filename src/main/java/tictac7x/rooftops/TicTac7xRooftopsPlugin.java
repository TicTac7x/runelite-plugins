package tictac7x.rooftops;

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.*;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import tictac7x.rooftops.course.Course;
import tictac7x.rooftops.course.CoursesManager;
import tictac7x.rooftops.courses.*;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.Optional;

@PluginDescriptor(
	name = "Rooftop Agility Improved",
	description = "Improved clickboxes for rooftop agility courses",
	tags = { "roof", "rooftop", "agility", "mark", "grace", "graceful" }
)
public class TicTac7xRooftopsPlugin extends Plugin {
	private final String pluginVersion = "v0.6.3";
	private final String pluginMessage = "" +
		"<colHIGHLIGHT>Rooftop Agility Improved " + pluginVersion + ":<br>" +
		"<colHIGHLIGHT>* Course detection now works when logging in near a course.<br>" +
		"<colHIGHLIGHT>* Improved obstacle start and completion detection."
	;

	@Inject
	private Client client;

	@Inject
	private OverlayManager overlays;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private TicTac7xRooftopsConfig config;

	private CoursesManager coursesManager;

	private Overlay overlayRooftops;

	@Provides
	TicTac7xRooftopsConfig provideConfig(ConfigManager configManager) {
		return configManager.getConfig(TicTac7xRooftopsConfig.class);
	}

	@Override
	protected void startUp() {
		coursesManager = new CoursesManager(client, config, new Course[]{
			// Rooftops with marks of grace.
			new Draynor(),
			new AlKharid(),
			new Varrock(),
			new Canifis(),
			new Falador(),
			new Seers(),
			new Pollnivneach(),
			new Rellekka(),
			new Ardougne(),

			// Other.
			new Varlamore(),
			new ApeAtoll()
		});
		overlayRooftops = new Overlay(client, config, coursesManager);
		overlays.add(overlayRooftops);
	}

	@Override
	protected void shutDown() {
		overlays.remove(overlayRooftops);
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event) {
		coursesManager.onTileObjectSpawned(Optional.ofNullable(event.getGameObject()));
	}

	@Subscribe
	public void onWallObjectSpawned(WallObjectSpawned event) {
		coursesManager.onTileObjectSpawned(Optional.ofNullable(event.getWallObject()));
	}

	@Subscribe
	public void onGroundObjectSpawned(GroundObjectSpawned event) {
		coursesManager.onTileObjectSpawned(Optional.ofNullable(event.getGroundObject()));
	}

	@Subscribe
	public void onDecorativeObjectSpawned(DecorativeObjectSpawned event) {
		coursesManager.onTileObjectSpawned(Optional.ofNullable(event.getDecorativeObject()));
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned event) {
		coursesManager.onItemSpawned(event);
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned event) {
		coursesManager.onItemDespawned(event);
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event) {
		coursesManager.onHitsplatApplied(event);
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event) {
		coursesManager.onMenuOptionClicked(event);
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event) {
		if (event == null || event.getActor() != client.getLocalPlayer()) return;
		coursesManager.onAnimationChanged(event.getActor().getAnimation());
	}

	@Subscribe
	public void onGraphicChanged(GraphicChanged event) {
		if (event != null && event.getActor() == client.getLocalPlayer() && event.getActor().hasSpotAnim(111)) {
			coursesManager.completeCourse();
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event) {
		if (event != null && event.getVarbitId() == VarbitID.BUSY) {
			coursesManager.setBusy(event.getValue() == 1);
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event) {
		coursesManager.onGameStateChanged(event);

		// Send message about plugin updates for once.
		if (event.getGameState() == GameState.LOGGED_IN && !config.getVersion().equals(pluginVersion)) {
			configManager.setConfiguration(TicTac7xRooftopsConfig.group, TicTac7xRooftopsConfig.version, pluginVersion);
			chatMessageManager.queue(QueuedMessage.builder()
				.type(ChatMessageType.CONSOLE)
				.runeLiteFormattedMessage(pluginMessage)
				.build()
			);
		}
	}
}
