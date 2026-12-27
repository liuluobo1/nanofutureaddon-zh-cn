package dev.nanomango.zhcn;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nanomango.zhcn.mixin.CategoryAccessor;
import dev.nanomango.zhcn.mixin.ModuleAccessor;
import dev.nanomango.zhcn.mixin.SettingAccessor;
import dev.nanomango.zhcn.mixin.SettingGroupAccessor;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.Settings;
import meteordevelopment.meteorclient.systems.config.Config;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.ChatFormatting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** 仅改变本拓展的可见文字；模块 ID、设置 ID 和枚举持久化值保持原样。 */
public final class ZhText {
    private static final String RESOURCE = "/assets/nanofuture-zh-cn/translations.json";
    private static final Logger LOGGER = LoggerFactory.getLogger("nanofuture-zh-cn");
    private static final String MODULE_PREFIX = "dev.nanomango.modules.";
    private static final String COMMAND_PREFIX = "dev.nanomango.commands.";

    private static boolean loaded;
    private static boolean applied;
    private static Map<String, String> moduleTitles = Map.of();
    private static Map<String, String> moduleDescriptions = Map.of();
    private static Map<String, String> settingTitles = Map.of();
    private static Map<String, Map<String, String>> settingDescriptionsByModule = Map.of();
    private static Map<String, String> descriptionTexts = Map.of();
    private static Map<String, String> groupLabels = Map.of();
    private static Map<String, String> categoryLabels = Map.of();
    private static Map<String, String> enumLabels = Map.of();
    private static Map<String, String> messages = Map.of();
    private static Map<String, String> argTerms = Map.of();
    private static Map<String, String> commandDescriptions = Map.of();
    private static Map<String, String> commandTitles = Map.of();
    private static Map<String, String> infoExact = Map.of();
    private static List<InfoPattern> infoRegex = List.of();

    private record InfoPattern(Pattern pattern, String replacement) {
    }

    private static final Set<Settings> TRACKED_SETTINGS =
        Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Map<Settings, Map<SettingGroup, String>> RENAMED_GROUPS =
        new IdentityHashMap<>();

    private ZhText() {
    }

    public static boolean isTargetModule(Module module) {
        return module != null && module.getClass().getName().startsWith(MODULE_PREFIX);
    }

    public static boolean isTargetCommand(Command command) {
        return command != null && command.getClass().getName().startsWith(COMMAND_PREFIX);
    }

    public static synchronized void applyAll() {
        if (applied) return;
        load();
        Modules modules = Modules.get();
        if (modules == null) {
            // Fabric 的 client 入口可能早于 Meteor；真正的应用由目标拓展 onInitialize 末尾触发。
            LOGGER.info("Meteor 尚未初始化，等待拓展完成模块注册后再应用汉化。");
            return;
        }

        int moduleCount = 0;
        int categoryCount = 0;
        int settingCount = 0;
        int descriptionCount = 0;
        for (Module module : modules.getAll()) {
            if (!isTargetModule(module)) continue;
            String title = moduleTitles.get(module.name);
            String description = moduleDescriptions.get(module.name);
            if (title == null || description == null) {
                LOGGER.warn("缺少模块译文：{}", module.name);
                continue;
            }
            ModuleAccessor accessor = (ModuleAccessor) (Object) module;
            accessor.zh$setTitle(title);
            accessor.zh$setDescription(description);
            Category category = module.category;
            if (category != null) {
                String categoryLabel = categoryLabels.get(category.name);
                if (categoryLabel != null && !categoryLabel.equals(category.name)) {
                    ((CategoryAccessor) (Object) category).zh$setCategoryName(categoryLabel);
                    categoryCount++;
                }
            }
            moduleCount++;
            TRACKED_SETTINGS.add(module.settings);

            Map<String, String> descriptions = settingDescriptionsByModule.get(module.name);
            for (SettingGroup group : module.settings) {
                for (Setting<?> setting : group) {
                    String settingTitle = settingTitles.get(setting.name);
                    if (settingTitle != null) {
                        ((SettingAccessor) (Object) setting).zh$setTitle(settingTitle);
                        settingCount++;
                    } else {
                        LOGGER.warn("缺少设置标题译文：{} / {}", module.name, setting.name);
                    }
                    // 优先按原始说明文字查译文，避免同一模块内重名设置串用说明。
                    String originalDescription = setting.description;
                    String settingDescription = null;
                    if (originalDescription != null && !originalDescription.isEmpty()) {
                        settingDescription = descriptionTexts.get(originalDescription);
                        if (settingDescription == null && descriptions != null) {
                            settingDescription = descriptions.get(setting.name);
                        }
                    }
                    if (settingDescription != null) {
                        ((SettingAccessor) (Object) setting).zh$setDescription(settingDescription);
                        descriptionCount++;
                    }
                }
            }
        }

        if (moduleCount == 0) {
            LOGGER.warn("尚未发现目标模块，等待目标拓展完成初始化。");
            return;
        }
        applied = true;
        LOGGER.info("中文显示已应用：{} 个模块，{} 个分类，{} 个设置项，{} 条设置说明。",
            moduleCount, categoryCount, settingCount, descriptionCount);
    }

    private static synchronized void load() {
        if (loaded) return;
        try (InputStream stream = ZhText.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) throw new IllegalStateException("缺少汉化资源：" + RESOURCE);
            JsonObject root = JsonParser.parseReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8)
            ).getAsJsonObject();
            moduleTitles = readFlat(root, "moduleTitles");
            moduleDescriptions = readFlat(root, "moduleDescriptions");
            settingTitles = readFlat(root, "settingTitles");
            settingDescriptionsByModule = readNested(root, "settingDescriptionsByModule");
            descriptionTexts = readFlat(root, "descriptionTexts");
            groupLabels = readFlat(root, "groupLabels");
            categoryLabels = readFlat(root, "categoryLabels");
            enumLabels = readFlat(root, "enumLabels");
            messages = readFlat(root, "messages");
            argTerms = readFlat(root, "argTerms");
            commandDescriptions = readFlat(root, "commandDescriptions");
            commandTitles = readFlat(root, "commandTitles");

            Map<String, String> exact = new LinkedHashMap<>();
            List<InfoPattern> patterns = new ArrayList<>();
            for (JsonElement element : root.getAsJsonArray("infoPatterns")) {
                JsonObject entry = element.getAsJsonObject();
                String text = entry.get("pattern").getAsString();
                String replacement = entry.get("replace").getAsString();
                String inner = null;
                if (text.length() >= 2 && text.startsWith("^") && text.endsWith("$")) {
                    inner = text.substring(1, text.length() - 1);
                }
                boolean literal = inner != null;
                if (literal) {
                    for (int i = 0; i < inner.length(); i++) {
                        if ("\\.*+?()[]{}|^$".indexOf(inner.charAt(i)) >= 0) {
                            literal = false;
                            break;
                        }
                    }
                }
                if (literal) {
                    exact.put(inner, replacement);
                } else {
                    patterns.add(new InfoPattern(Pattern.compile(text), replacement));
                }
            }
            infoExact = exact;
            infoRegex = patterns;
            loaded = true;
        } catch (Exception e) {
            throw new IllegalStateException("无法载入汉化数据：" + RESOURCE, e);
        }
    }

    private static Map<String, String> readFlat(JsonObject root, String key) {
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject(key).entrySet()) {
            result.put(entry.getKey(), entry.getValue().getAsString());
        }
        return result;
    }

    private static Map<String, Map<String, String>> readNested(JsonObject root, String key) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> outer : root.getAsJsonObject(key).entrySet()) {
            Map<String, String> values = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> inner : outer.getValue().getAsJsonObject().entrySet()) {
                values.put(inner.getKey(), inner.getValue().getAsString());
            }
            result.put(outer.getKey(), values);
        }
        return result;
    }

    // 设置分组只在 Meteor 创建设置控件时临时换名，返回前恢复，避免污染 NBT 中的序列化键。
    public static void enterSettings(Settings settings) {
        load();
        if (!TRACKED_SETTINGS.contains(settings) || RENAMED_GROUPS.containsKey(settings)) return;
        Map<SettingGroup, String> originals = new IdentityHashMap<>();
        for (SettingGroup group : settings.groups) {
            String translated = groupLabels.get(group.name);
            if (translated != null && !translated.equals(group.name)) {
                originals.put(group, group.name);
                ((SettingGroupAccessor) (Object) group).zh$setName(translated);
            }
        }
        if (!originals.isEmpty()) RENAMED_GROUPS.put(settings, originals);
    }

    public static void exitSettings(Settings settings) {
        Map<SettingGroup, String> originals = RENAMED_GROUPS.remove(settings);
        if (originals == null) return;
        for (Map.Entry<SettingGroup, String> entry : originals.entrySet()) {
            ((SettingGroupAccessor) (Object) entry.getKey()).zh$setName(entry.getValue());
        }
    }

    public static String enumLabel(String text) {
        if (text == null) return null;
        load();
        return enumLabels.getOrDefault(text, text);
    }

    public static String message(String message) {
        if (message == null) return null;
        load();
        String translated = messages.get(message);
        if (translated != null) return translated;
        if (message.startsWith("Unknown tool: ")) return "未知工具：" + message.substring(13);
        return message;
    }

    public static Object[] translatedArgs(Object[] args) {
        if (args == null || args.length == 0) return args;
        Object[] result = args.clone();
        for (int i = 0; i < result.length; i++) {
            Object arg = result[i];
            if (arg instanceof Enum<?> value) {
                result[i] = enumLabel(value.toString());
            } else if (arg instanceof String text) {
                result[i] = argTerms.getOrDefault(text, text);
            }
        }
        return result;
    }

    public static void sendInfo(Module module, String message, Object[] args) {
        ChatUtils.forceNextPrefixClass(module.getClass());
        ChatUtils.infoPrefix(module.title, message(message), translatedArgs(args));
    }

    public static void sendWarning(Module module, String message, Object[] args) {
        ChatUtils.forceNextPrefixClass(module.getClass());
        ChatUtils.warningPrefix(module.title, message(message), translatedArgs(args));
    }

    public static void sendError(Module module, String message, Object[] args) {
        ChatUtils.forceNextPrefixClass(module.getClass());
        ChatUtils.errorPrefix(module.title, message(message), translatedArgs(args));
    }

    public static void sendToggle(Module module) {
        if (!Config.get().chatFeedback.get() || !module.chatFeedback) return;
        ChatUtils.forceNextPrefixClass(module.getClass());
        ChatUtils.sendMsg(
            module.hashCode(),
            ChatFormatting.GRAY,
            "已切换（高亮）%s（默认）%s（默认）。",
            module.title,
            module.isActive() ? ChatFormatting.GREEN + "开启" : ChatFormatting.RED + "关闭"
        );
    }

    public static String commandDescription(String original) {
        load();
        return commandDescriptions.getOrDefault(original, original);
    }

    public static String commandTitle(String name) {
        load();
        return commandTitles.getOrDefault(name, name);
    }

    public static void sendCommandInfo(Command command, String message, Object[] args) {
        ChatUtils.forceNextPrefixClass(command.getClass());
        ChatUtils.infoPrefix(commandTitle(command.getName()), message(message), translatedArgs(args));
    }

    public static void sendCommandWarning(Command command, String message, Object[] args) {
        ChatUtils.forceNextPrefixClass(command.getClass());
        ChatUtils.warningPrefix(commandTitle(command.getName()), message(message), translatedArgs(args));
    }

    public static void sendCommandError(Command command, String message, Object[] args) {
        ChatUtils.forceNextPrefixClass(command.getClass());
        ChatUtils.errorPrefix(commandTitle(command.getName()), message(message), translatedArgs(args));
    }

    public static String moduleInfo(String raw) {
        if (raw == null) return null;
        load();
        String exact = infoExact.get(raw);
        if (exact != null) return exact;
        for (InfoPattern info : infoRegex) {
            if (info.pattern.matcher(raw).matches()) {
                return info.pattern.matcher(raw).replaceFirst(info.replacement);
            }
        }
        return raw;
    }
}
