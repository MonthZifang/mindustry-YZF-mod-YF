package mdt.monthzifang.top;

import arc.util.Log;
import mindustry.mod.Mod;

public class MainPlugin extends Mod {

    private awa mod1;                     // awa 功能模块
    private AdvancedSettingsPlugin mod2;  // 高级系统设置模块
    private AutoReconnect mod3;           // 自动重连模块
    private ip mod4;                      // 玩家进出追踪模块

    public MainPlugin() {
        Log.info("[MainPlugin] 插件主入口加载");
    }

    @Override
    public void init() {
        Log.info("[MainPlugin] 初始化所有功能模块...");

        // 初始化 awa 功能模块
        mod1 = new awa();
        if (hasInit(mod1)) mod1.init();

        // 初始化高级系统设置模块
        mod2 = new AdvancedSettingsPlugin();
        if (hasInit(mod2)) mod2.init();

        // 初始化自动重连模块
        mod3 = new AutoReconnect();
        if (hasInit(mod3)) mod3.init();

        // 初始化玩家进出追踪模块
        mod4 = new ip();

        // 注册杂物设置（静态调用即可，不需要实例化）
        ModSettings.load();

        Log.info("[MainPlugin] 所有功能模块已注册完成！");
    }

    /** 反射检查类是否实现了 init() 方法，避免没有时直接报错 */
    private boolean hasInit(Object obj) {
        try {
            obj.getClass().getMethod("init");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
