package mdt.monthzifang.top;

import arc.Events;
import mindustry.gen.Call;
import mindustry.gen.Player;
import mindustry.game.EventType;
import mindustry.Vars;
import mindustry.mod.Plugin;

class JB extends Plugin {

    @Override
    public void init() {
        Events.on(EventType.PlayerChatEvent.class, event -> {
            Player player = event.player;

            if (event.message.equals("!help")) {
                String header = "[sky]====帮助菜单====";
                String help = "[green]!stat[] - 显示状态\n[green]!host[] - 显示主机信息";
                Call.sendMessage(player.con, "", header, player);
                Call.sendMessage(player.con, "", help, player);
            }
        });
    }
}
