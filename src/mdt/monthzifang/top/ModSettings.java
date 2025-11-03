package mdt.monthzifang.top;

import arc.Core;
import mindustry.gen.Icon;
import mindustry.ui.dialogs.SettingsMenuDialog.SettingsTable;

import static mindustry.Vars.ui;

public class ModSettings {

    private static final String PREF_TRACK_PLAYER = "track-player-events";

    // 注册设置界面
    public static void load() {
        ui.settings.addCategory("@setting.misc", Icon.settings, ModSettings::buildTable);
    }

    private static void buildTable(SettingsTable table) {
        table.checkPref(PREF_TRACK_PLAYER, true); // 默认开启
    }

    // 获取开关状态
    public static boolean isTrackingEnabled() {
        return Core.settings.getBool(PREF_TRACK_PLAYER, true);
    }
}
