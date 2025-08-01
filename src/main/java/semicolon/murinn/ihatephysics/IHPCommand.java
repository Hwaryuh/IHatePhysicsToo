package semicolon.murinn.ihatephysics;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

public class IHPCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("hatephysics")) return false;

        switch (args.length) {
            case 0 -> togglePhysics(sender);
            case 1 -> {
                switch (args[0].toLowerCase()) {
                    case "true" -> setPhysics(sender, true);
                    case "false" -> setPhysics(sender, false);
                    default -> sendUsageMessage(sender);
                }
            }
            default -> sendUsageMessage(sender);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("hatephysics")) return null;

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            String partial = args[0].toLowerCase();

            if ("true".startsWith(partial)) completions.add("true");
            if ("false".startsWith(partial)) completions.add("false");
        }

        return completions;
    }

    private void togglePhysics(CommandSender sender) {
        boolean before = Main.PHYSICS_REMOVER;

        Main.PHYSICS_REMOVER = !before;
        sendChangedMessage(sender, before, Main.PHYSICS_REMOVER);
    }

    private void setPhysics(CommandSender sender, boolean after) {
        boolean before = Main.PHYSICS_REMOVER;

        Main.PHYSICS_REMOVER = after;
        sendChangedMessage(sender, before, after);
    }

    private void sendChangedMessage(CommandSender sender, boolean past, boolean now) {
        Component message = Component.text("Successfully turned PHYSICS", NamedTextColor.GREEN)
                .appendNewline()
                .append(Component.text("PAST : ", NamedTextColor.GREEN))
                .append(Component.text(past, NamedTextColor.RED))
                .append(Component.text(" NOW : ", NamedTextColor.GREEN))
                .append(Component.text(now, NamedTextColor.BLUE));

        sender.sendMessage(message);
    }

    private void sendUsageMessage(CommandSender sender) {
        sender.sendMessage(Component.text("/hatephysics [true/false]", NamedTextColor.RED));
    }
}