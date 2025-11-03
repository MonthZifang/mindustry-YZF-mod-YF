package mdt.monthzifang.top;

import arc.Events;
import arc.util.Log;
import mindustry.gen.Call;
import mindustry.gen.Player;
import mindustry.game.EventType.PlayerJoin;
import mindustry.game.EventType.PlayerLeave;

import java.util.concurrent.ConcurrentHashMap;

public class ip {

    private static final long QUICK_LEAVE_THRESHOLD = 5000;
    private final ConcurrentHashMap<String, Long> joinTimes = new ConcurrentHashMap<>();

    public ip() {
        Events.on(PlayerJoin.class, this::handlePlayerJoin);
        Events.on(PlayerLeave.class, this::handlePlayerLeave);
    }

    private void handlePlayerJoin(PlayerJoin event) {
        if (!ModSettings.isTrackingEnabled()) return;

        Player player = event.player;
        String uuid = player.uuid();

        joinTimes.put(uuid, System.currentTimeMillis());

        String message = String.format(
                "[+] %s 加入游戏 (IP: %s)",
                player.name,
                player.con.address
        );
        Log.info(message);
        Call.sendMessage(message);
    }

    private void handlePlayerLeave(PlayerLeave event) {
        if (!ModSettings.isTrackingEnabled()) return;

        Player player = event.player;
        String uuid = player.uuid();
        Long joinTime = joinTimes.remove(uuid);

        if (joinTime != null) {
            long duration = System.currentTimeMillis() - joinTime;
            String durationStr = formatDuration(duration);

            String alert = duration < QUICK_LEAVE_THRESHOLD ? "[快速退出]" : "";
            String message = String.format(
                    "[-] %s 离开游戏 在线: %s%s",
                    player.name,
                    durationStr,
                    alert
            );
            Log.info(message);
            Call.sendMessage(message);
        }
    }

    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds %= 60;
        return String.format("%02d分%02d秒", minutes, seconds);
    }
}
