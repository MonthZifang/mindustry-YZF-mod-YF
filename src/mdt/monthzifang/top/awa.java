package mdt.monthzifang.top;

import arc.graphics.Color;
import arc.util.Log;
import arc.Events;
import mindustry.game.EventType.ClientChatEvent;
import mindustry.mod.Mod;
import mindustry.Vars;
import mindustry.gen.Call;

public class awa extends Mod {

    // 是否启用渐变功能（由模块管理器控制）
    public static boolean enabled = true;

    // 渐变调色板
    private static final Color[] palette = new Color[]{
            Color.valueOf("9cc8ec"),
            Color.valueOf("9cb0ec"),
            Color.valueOf("a09cec"),
            Color.valueOf("a79cec"),
            Color.valueOf("b29cec"),
            Color.valueOf("9cecde"),
            Color.valueOf("9ce7ec"),
            Color.valueOf("9ce0ec"),
            Color.valueOf("9cceec")
    };

    // 原始消息最大长度，超过将不再生成彩色消息
    private static final int MAX_CHAT_LENGTH = 120;

    // 每多少个字符共享同一个颜色
    private static final int STEP = 2;

    public awa() {
        Log.info("[ClientGradient] Mod loaded.");
    }

    @Override
    public void init() {
        if (!Vars.headless) {
            Events.on(ClientChatEvent.class, e -> {
                if (e.message == null || e.message.isEmpty()) return;
                if (e.message.startsWith("/")) return; // 跳过命令

                // ✅ 如果模块禁用 → 不处理，直接放行原始消息
                if (!enabled) {
                    return;
                }

                // 超过最大长度 → 不干预
                if (e.message.length() > MAX_CHAT_LENGTH) {
                    return;
                }

                // 原始消息未超过最大长度 → 生成渐变彩色消息
                String newMsg = gradientize(e.message);

                // 截断过长（安全处理）
                if (newMsg.length() > MAX_CHAT_LENGTH * 10) { // 留出颜色标签空间
                    newMsg = safeTrim(newMsg, MAX_CHAT_LENGTH * 10);
                }

                // 发送彩色消息
                Call.sendChatMessage(newMsg);
            });
        }
    }

    /** 渐变处理 */
    private String gradientize(String text) {
        if (text == null || text.isEmpty()) return text;

        int n = text.length();
        if (n == 1) return "[#" + toHex(palette[0]) + "]" + text + "[]";

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < n; i++) {
            if (i % STEP == 0) { // 每 STEP 个字符换一次颜色
                int idx = (i / STEP) % palette.length;
                int nextIdx = (idx + 1) % palette.length;
                float t = ((i % STEP) / (float) STEP); // 渐变系数

                Color c1 = palette[idx];
                Color c2 = palette[nextIdx];
                Color blended = c1.cpy().lerp(c2, t);

                sb.append("[#").append(toHex(blended)).append("]");
            }
            sb.append(text.charAt(i));
            if ((i % STEP == STEP - 1) || i == n - 1) {
                sb.append("[]"); // 关闭颜色
            }
        }

        return sb.toString();
    }

    /** 安全截断，保证标签闭合 */
    private String safeTrim(String msg, int maxLen) {
        if (msg.length() <= maxLen) return msg;

        String cut = msg.substring(0, maxLen);

        int lastOpen = cut.lastIndexOf("[#");
        int lastClose = cut.lastIndexOf("[]");

        if (lastOpen > lastClose) {
            cut += "[]"; // 补齐闭合标签
        }

        return cut;
    }

    /** 将 Color 转换为 16 进制字符串 */
    private String toHex(Color c) {
        int r = (int) (c.r * 255);
        int g = (int) (c.g * 255);
        int b = (int) (c.b * 255);
        return String.format("%02x%02x%02x", r, g, b);
    }
}
