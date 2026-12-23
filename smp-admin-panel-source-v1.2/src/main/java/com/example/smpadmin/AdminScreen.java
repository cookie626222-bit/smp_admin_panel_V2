package com.example.smpadmin;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;

public class AdminScreen extends PanelScreen {
    private EditBox target, extra;
    private int next = 0;
    private boolean economy = false;

    public AdminScreen() {
        super("SMP Admin Panel", null);
        status = "Type a player name or press Next";
    }

    @Override
    protected void layout() {
        tab("Main", 10, 24, 117, !economy, () -> switchTab(false));
        tab("Economy", 133, 24, 117, economy, () -> switchTab(true));
        if (economy) {
            initEconomy();
            return;
        }
        target = box(target, "Player name", "", 10, 48, 180, 17);
        button("Next", 196, 48, 54, BLUE, this::nextPlayer);

        row(70, BLUE, "Survival", "gamemode survival %s", "Creative", "gamemode creative %s", "Spectator", "gamemode spectator %s");
        row(92, GREEN, "TP to", "tp @s %s", "Bring", "tp %s @s", "Heal", "effect give %s minecraft:instant_health 1 10");
        row(114, GREEN, "Feed", "effect give %s minecraft:saturation 1 10", "Clear FX", "effect clear %s", "Whitelist", "whitelist add %s");
        button("Kick", 10, 136, 76, RED, () -> onPlayer("kick %s", true));
        button("Ban", 92, 136, 76, RED, () -> onPlayer("ban %s", true));
        button("Unban", 174, 136, 76, GOLD, () -> onPlayer("pardon %s", false));

        button("Op", 10, 158, 76, GOLD, () -> onPlayer("op %s", true));
        button("Deop", 92, 158, 76, GOLD, () -> onPlayer("deop %s", true));
        button("Give Items", 174, 158, 76, PURPLE, () ->
                minecraft.setScreen(new GiveScreen(this, target.getValue())));

        button("Day", 10, 180, 57, BLUE, () -> run("time set day"));
        button("Night", 71, 180, 57, BLUE, () -> run("time set night"));
        button("Sun", 132, 180, 57, BLUE, () -> run("weather clear"));
        button("Rain", 193, 180, 57, BLUE, () -> run("weather rain"));

        button("Sus Menu", 10, 202, 57, RED, () -> minecraft.setScreen(new SusScreen(this)));
        button("Vanish", 71, 202, 57, PURPLE, this::vanish);
        button("Announce", 132, 202, 57, GOLD, () -> minecraft.setScreen(new AnnounceScreen(this)));
        button("Player...", 193, 202, 57, GREEN, () -> {
            if (checkName()) minecraft.setScreen(new PlayerScreen(this, target.getValue()));
        });
    }

    private void row(int y, int color, String a, String ca, String b, String cb, String c, String cc) {
        button(a, 10, y, 76, color, () -> onPlayer(ca, false));
        button(b, 92, y, 76, color, () -> onPlayer(cb, false));
        button(c, 174, y, 76, color, () -> onPlayer(cc, false));
    }

    private void switchTab(boolean toEconomy) {
        economy = toEconomy;
        status = toEconomy ? "Extra text is optional" : "Type a player name or press Next";
        rebuildWidgets();
    }

    private void initEconomy() {
        extra = box(extra, "Home name, hand...", "", 10, 62, 240, 100);
        String[] commands = {"ah", "balance", "shop", "sell", "home", "orders"};
        for (int i = 0; i < commands.length; i++) {
            String command = commands[i];
            button("/" + command, i % 2 == 0 ? 10 : 133, 94 + (i / 2) * 26, 117, GREEN,
                    () -> economyCommand(command));
        }
    }

    // Closes the panel first so the server's menu or chat reply is visible.
    private void economyCommand(String name) {
        if (!ServerCommands.has(name)) {
            status = "This server has no /" + name;
            return;
        }
        String text = extra.getValue().trim();
        minecraft.setScreen(null);
        ServerCommands.send(text.isEmpty() ? name : name + " " + text);
    }

    private void vanish() {
        if (ServerCommands.has("vanish")) run("vanish");
        else status = "No /vanish: needs a vanish plugin";
    }

    private void nextPlayer() {
        List<String> names = minecraft.player.connection.getOnlinePlayers().stream()
                .map(p -> p.getProfile().name()).sorted().toList();
        if (!names.isEmpty()) target.setValue(names.get(next++ % names.size()));
    }

    private boolean checkName() {
        boolean ok = validName(target.getValue());
        if (!ok) status = "Enter a valid player name";
        return ok;
    }

    private void onPlayer(String format, boolean needsConfirm) {
        if (!checkName()) return;
        String command = format.formatted(target.getValue());
        if (needsConfirm) confirm(command);
        else run(command);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        if (economy) label(g, "Extra text (optional)", 10, 50);
    }
}
