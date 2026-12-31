package dev.xavi.rainbowhud;
public enum HudElement {
    HOTBAR_FRAME("Hotbar frame"),
    HOTBAR_SELECTION("Selected hotbar slot"),
    HOTBAR_OFFHAND("Offhand slot"),
    ITEM_COUNT("Item stack count"),
    HEALTH("Hearts / health"),
    HUNGER("Hunger"),
    ARMOR("Armor icons"),
    AIR("Air bubbles"),
    MOUNT_HEALTH("Mount health"),
    XP_BAR("Experience bar"),
    XP_LEVEL("Experience level number"),
    JUMP_BAR("Mount jump bar"),
    LOCATOR_BAR("Locator bar"),
    ATTACK_INDICATOR("Attack indicator"),
    STATUS_EFFECTS("Potion / status effects"),
    BOSS_BAR("Boss bars"),
    SCOREBOARD("Scoreboard sidebar"),
    ACTION_BAR("Action bar messages"),
    TITLES("Title and subtitle messages"),
    SUBTITLES("Sound subtitles"),
    HELD_ITEM_TOOLTIP("Held item name"),
    DEBUG_HUD("Debug HUD"),
    AUTOSAVE("Autosave indicator"),
    DEMO_TIMER("Demo timer"),
    SPECTATOR("Spectator HUD"),
    OTHER("Other vanilla HUD elements"),
    STATUS_TIMER("Status Effect Timer"),
    TOTEM_COUNTER("TotemCounter display"),
    TOTEM_COUNTER_XP("TotemCounter XP bar"),
    ARMOR_HUD("uku's Armor HUD"),
    CROSSHAIR_ADDONS("Crosshair Addons icons");
    public final String label; HudElement(String label){this.label=label;}
    public boolean companion(){return ordinal()>=STATUS_TIMER.ordinal();}
    public int region(){return this==TOTEM_COUNTER?2:this==ARMOR_HUD?3:0;}
}
