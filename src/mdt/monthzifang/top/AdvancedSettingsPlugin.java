package mdt.monthzifang.top;

import arc.files.Fi;
import arc.scene.ui.CheckBox;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.util.Log;
import mindustry.Vars;

import java.util.*;

/**
 * 模块管理器插件
 * 使用 Settings 菜单里的复选框管理模块开关
 * 状态保存到文件，下次加载自动恢复
 */
public class AdvancedSettingsPlugin {

    private static final String FILE_PATH = "config/module_status.txt";

    // 模块列表
    private final List<PluginModule> modules = new ArrayList<>();

    // 模块开关状态
    private final Map<String, Boolean> moduleStatus = new HashMap<>();

    /** 初始化入口 */
    public void init() {
        Log.info("[ModuleManager] 初始化完成");

        // 注册模块
        registerModule(new GradientTextModule("变色文字模块"));
        registerModule(new AutoReconnectModule("自动重连模块(目前有问题 不建议使用)"));

        // 读取状态文件
        loadStatus();

        // 在设置界面添加一个分类
        Vars.ui.settings.addCategory("模块管理", table -> createSettingsUI(table));
    }

    /** 注册模块 */
    public void registerModule(PluginModule module) {
        modules.add(module);
    }

    /** 创建 UI */
    private void createSettingsUI(Table table) {
        for (PluginModule m : modules) {
            boolean enabled = moduleStatus.getOrDefault(m.name(), true);
            if (enabled) m.enable(); else m.disable();

            CheckBox check = new CheckBox(m.name());
            check.setChecked(enabled);

            check.changed(() -> {
                boolean now = check.isChecked();
                moduleStatus.put(m.name(), now);
                saveStatus();

                if (now) m.enable(); else m.disable();
            });

            table.add(check).left().pad(4).row();

            // 🔹 如果是自动重连模块，加上 IP / 端口输入框
            if (m instanceof AutoReconnectModule) {
                TextField ipField = new TextField(AutoReconnect.serverIP);
                ipField.changed(() -> {
                    AutoReconnect.serverIP = ipField.getText();
                    saveStatus();
                });
                table.add("服务器IP: ").left().pad(4);
                table.add(ipField).width(200).pad(4).row();

                TextField portField = new TextField(String.valueOf(AutoReconnect.serverPort));
                portField.changed(() -> {
                    try {
                        AutoReconnect.serverPort = Integer.parseInt(portField.getText());
                        saveStatus();
                    } catch (NumberFormatException ignored) {}
                });
                table.add("服务器端口: ").left().pad(4);
                table.add(portField).width(100).pad(4).row();
            }
        }
    }

    /** 保存状态到文件 */
    private void saveStatus() {
        try {
            Fi file = Vars.saveDirectory.child(FILE_PATH);
            file.parent().mkdirs();
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Boolean> entry : moduleStatus.entrySet()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("\n");
            }
            // 保存 IP/端口
            sb.append("AutoReconnect_IP=").append(AutoReconnect.serverIP).append("\n");
            sb.append("AutoReconnect_Port=").append(AutoReconnect.serverPort).append("\n");

            file.writeString(sb.toString());
            Log.info("[ModuleManager] 模块状态已保存");
        } catch (Exception e) {
            Log.err("[ModuleManager] 保存模块状态失败: " + e.getMessage());
        }
    }

    /** 加载状态文件 */
    private void loadStatus() {
        try {
            Fi file = Vars.saveDirectory.child(FILE_PATH);
            if (!file.exists()) return;
            String content = file.readString();
            String[] lines = content.split("\\n");
            for (String line : lines) {
                if (!line.contains("=")) continue;
                String[] parts = line.split("=");
                if (parts.length != 2) continue;

                if (parts[0].equals("AutoReconnect_IP")) {
                    AutoReconnect.serverIP = parts[1];
                } else if (parts[0].equals("AutoReconnect_Port")) {
                    try {
                        AutoReconnect.serverPort = Integer.parseInt(parts[1]);
                    } catch (NumberFormatException ignored) {}
                } else {
                    moduleStatus.put(parts[0], Boolean.parseBoolean(parts[1]));
                }
            }
            Log.info("[ModuleManager] 模块状态已加载");
        } catch (Exception e) {
            Log.err("[ModuleManager] 读取模块状态失败: " + e.getMessage());
        }
    }

    // ---------------- 模块接口和实现 ----------------

    /** 模块接口 */
    public interface PluginModule {
        String name();
        void enable();
        void disable();
    }

    /** 渐变文字模块，控制 awa.enabled */
    public static class GradientTextModule implements PluginModule {
        private final String name;
        private boolean enabled = false;

        public GradientTextModule(String name) {
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public void enable() {
            if (!enabled) {
                enabled = true;
                awa.enabled = true; // 控制 awa
                Log.info("[ModuleManager] 模块启用: " + name);
            }
        }

        @Override
        public void disable() {
            if (enabled) {
                enabled = false;
                awa.enabled = false; // 控制 awa
                Log.info("[ModuleManager] 模块禁用: " + name);
            }
        }
    }

    /** 自动重连模块，控制 AutoReconnect.enabled */
    public static class AutoReconnectModule implements PluginModule {
        private final String name;
        private boolean enabled = false;

        public AutoReconnectModule(String name) {
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public void enable() {
            if (!enabled) {
                enabled = true;
                AutoReconnect.enabled = true;
                Log.info("[ModuleManager] 模块启用: " + name);
            }
        }

        @Override
        public void disable() {
            if (enabled) {
                enabled = false;
                AutoReconnect.enabled = false;
                Log.info("[ModuleManager] 模块禁用: " + name);
            }
        }
    }
}
