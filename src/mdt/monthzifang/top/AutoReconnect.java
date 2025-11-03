package mdt.monthzifang.top;

import arc.Events;
import arc.util.Log;
import mindustry.Vars;

/**
 * 自动重连模块
 */
public class AutoReconnect {

    public static boolean enabled = true;
    public static String serverIP = "127.0.0.1";
    public static int serverPort = 6567;

    public void init() {
        Log.info("[AutoReconnect] 模块初始化完成");

        // 游戏加载完成后尝试连接
        tryConnect();

        // 注册掉线事件
        registerDisconnectEvents();
    }

    private void registerDisconnectEvents() {
        // 事件类名数组，兼容不同版本
        String[] eventClasses = {
                "mindustry.game.EventType$ClientDisconnectEvent",
                "mindustry.game.EventType$DisconnectEvent",
                "mindustry.game.EventType$ClientLeaveEvent"
        };

        for (String clsName : eventClasses) {
            try {
                Class<?> cls = Class.forName(clsName);
                Events.on(cls, e -> {
                    if (enabled) tryConnect();
                });
            } catch (ClassNotFoundException ignored) {
                Log.warn("[AutoReconnect] 当前版本没有事件: " + clsName);
            }
        }
    }

    private void tryConnect() {
        if (!enabled) return;

        try {
            Log.info("[AutoReconnect] 尝试连接到 {0}:{1}", serverIP, serverPort);
            Vars.net.connect(serverIP, serverPort, () -> Log.info("[AutoReconnect] 连接成功!"));
        } catch (Exception ex) {
            Log.err("[AutoReconnect] 连接失败: " + ex.getMessage());
        }
    }
}
