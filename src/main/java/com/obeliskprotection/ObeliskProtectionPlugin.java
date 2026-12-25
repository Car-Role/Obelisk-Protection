package com.obeliskprotection;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.MenuAction;
import net.runelite.api.Player;
import net.runelite.api.SkullIcon;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
    name = "Obelisk Protection",
    description = "Protects players from accidentally using their POH obelisk when carrying valuable items",
    tags = {"wilderness", "obelisk", "protection", "poh"}
)
public class ObeliskProtectionPlugin extends Plugin
{
    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private ItemManager itemManager;

    @Inject
    private ObeliskProtectionConfig config;

    @Inject
    private OverlayManager overlayManager;

    @Inject
    private ObeliskProtectionGroundOverlay groundOverlay;

    @Getter
    private boolean protectionActive = false;

    @Getter
    private LocalPoint obeliskLocation = null;

    // POH Wilderness Obelisk object ID.
    // This object only exists inside a player-owned house, so its presence is the
    // POH check. Do not test the region id: the house template region moves when
    // Jagex reworks the map, which silently disabled this plugin before.
    public static final int POH_OBELISK_ID = ObjectID.POH_WILDERNESS_OBELISK;

    // Items kept on death without a skull
    private static final int ITEMS_KEPT = 3;

    // The teleport options live on object ops 1-4. Matching the action instead of
    // the English option text keeps working if Jagex renames an option.
    // GAME_OBJECT_FIFTH_OPTION ("Remove", build mode) and EXAMINE_OBJECT stay.
    private static final int FIRST_OPTION = MenuAction.GAME_OBJECT_FIRST_OPTION.getId();
    private static final int FOURTH_OPTION = MenuAction.GAME_OBJECT_FOURTH_OPTION.getId();

    @Override
    protected void startUp()
    {
        log.debug("Obelisk Protection started");
        overlayManager.add(groundOverlay);
        // The plugin can be enabled while the player already stands in the house.
        // No spawn events are replayed then, so scan the loaded scene once.
        clientThread.invokeLater(this::scanSceneForObelisk);
    }

    @Override
    protected void shutDown()
    {
        log.debug("Obelisk Protection stopped");
        overlayManager.remove(groundOverlay);
        clientThread.invoke(this::clearObelisk);
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        GameState state = event.getGameState();
        if (state == GameState.LOADING || state == GameState.HOPPING || state == GameState.LOGIN_SCREEN)
        {
            clearObelisk();
        }
        else if (state == GameState.LOGGED_IN)
        {
            scanSceneForObelisk();
        }
    }

    @Subscribe
    public void onGameObjectSpawned(GameObjectSpawned event)
    {
        GameObject obj = event.getGameObject();
        if (obj.getId() == POH_OBELISK_ID)
        {
            log.debug("POH obelisk spawned at {}", obj.getLocalLocation());
            obeliskLocation = obj.getLocalLocation();
            updateProtection();
        }
    }

    @Subscribe
    public void onGameObjectDespawned(GameObjectDespawned event)
    {
        if (event.getGameObject().getId() == POH_OBELISK_ID)
        {
            log.debug("POH obelisk despawned");
            clearObelisk();
        }
    }

    // Checked every tick in the house, so that a changed threshold, a skull or a price
    // update counts right away and not only after the next inventory change.
    @Subscribe
    public void onGameTick(GameTick event)
    {
        if (obeliskLocation != null)
        {
            updateProtection();
        }
    }

    @Subscribe
    public void onMenuEntryAdded(MenuEntryAdded event)
    {
        if (event.getIdentifier() != POH_OBELISK_ID)
        {
            return;
        }

        int type = event.getType();
        if (type < FIRST_OPTION || type > FOURTH_OPTION)
        {
            // "Remove", "Examine" and anything that is not an object op stay.
            return;
        }

        // The obelisk may not be in our field yet, for example when the plugin was
        // enabled this tick. The menu entry itself proves it is on screen.
        boolean block = obeliskLocation != null ? protectionActive : isOverThreshold();
        if (block)
        {
            client.getMenu().removeMenuEntry(event.getMenuEntry());
        }
    }

    private void clearObelisk()
    {
        obeliskLocation = null;
        protectionActive = false;
    }

    private void scanSceneForObelisk()
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return;
        }

        WorldView worldView = client.getTopLevelWorldView();
        if (worldView == null)
        {
            return;
        }

        for (Tile[][] plane : worldView.getScene().getTiles())
        {
            for (Tile[] column : plane)
            {
                for (Tile tile : column)
                {
                    if (tile == null)
                    {
                        continue;
                    }

                    for (GameObject obj : tile.getGameObjects())
                    {
                        if (obj != null && obj.getId() == POH_OBELISK_ID)
                        {
                            log.debug("POH obelisk found by scene scan at {}", obj.getLocalLocation());
                            obeliskLocation = obj.getLocalLocation();
                            updateProtection();
                            return;
                        }
                    }
                }
            }
        }
    }

    private void updateProtection()
    {
        protectionActive = obeliskLocation != null && isOverThreshold();
    }

    private boolean isOverThreshold()
    {
        Player player = client.getLocalPlayer();
        boolean skulled = player != null && keepsNothing(player.getSkullIcon());

        RiskCalculator risk = new RiskCalculator(skulled && config.countAllWhenSkulled() ? 0 : ITEMS_KEPT);
        addItems(risk, client.getItemContainer(InventoryID.INV));
        addItems(risk, client.getItemContainer(InventoryID.WORN));
        return risk.getRisk() > config.wealthThreshold();
    }

    // Skulls that mean nothing is kept on death. Other icons, such as the Fight Pits
    // champion's, are cosmetic.
    static boolean keepsNothing(int skullIcon)
    {
        return skullIcon != SkullIcon.NONE && skullIcon != SkullIcon.SKULL_FIGHT_PIT;
    }

    private void addItems(RiskCalculator risk, ItemContainer container)
    {
        if (container == null)
        {
            return;
        }

        for (Item item : container.getItems())
        {
            if (item.getId() != -1)
            {
                risk.add(itemManager.getItemPrice(item.getId()), item.getQuantity());
            }
        }
    }

    @Provides
    ObeliskProtectionConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(ObeliskProtectionConfig.class);
    }
}
