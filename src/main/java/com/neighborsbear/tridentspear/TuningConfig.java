package com.neighborsbear.tridentspear;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

// 아이템별 설정(던지기 피해, 던지기 소리, 돌격 지속시간, 돌격 피해, 돌격 소리)을 config 폴더의 JSON 파일에서 읽는다.
// 모두 게임이 켜질 때 한 번 읽어 두며, 파일을 고친 뒤에는 게임을 다시 켜야 적용된다.
// 값이 잘못됐거나 없는 아이템이면 경고만 남기고 그 항목을 무시한다 (게임이 멈추지 않는다)
public final class TuningConfig {
    private static final String FILE_NAME = "tridentspear-items.json";
    private static final int TICKS_PER_SECOND = 20;

    // 한 아이템의 설정. 적지 않은 항목은 null이고, null이면 원래 값을 그대로 쓴다
    public static final class ItemTuning {
        public Float throwDamage;
        public Float throwDamageMultiplier;
        public SoundEvent throwSound;
        public float[] chargeStageSeconds; // 길이 3: 1, 2, 3단계 각각의 길이(초)
        public Float chargeDelaySeconds;
        public Float chargeDamageMultiplier;
        public SoundEvent chargeSound;

        public boolean hasChargeSettings() {
            return chargeStageSeconds != null || chargeDelaySeconds != null
                    || chargeDamageMultiplier != null || chargeSound != null;
        }
    }

    private static volatile Map<Item, ItemTuning> tuning = Map.of();
    private static boolean loaded = false;

    private TuningConfig() {
    }

    // 아직 읽지 않았으면 읽는다. 아이템 등록이 끝난 뒤에 불려야 한다 (기본 컴포넌트를 바꾸는 이벤트 이후)
    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            tuning = load();
        } catch (RuntimeException e) {
            tridentspear.LOGGER.warn("[config] failed to read {}: {}", FILE_NAME, e.toString());
        }
    }

    public static ItemTuning get(Item item) {
        ensureLoaded();
        return tuning.get(item);
    }

    public static Map<Item, ItemTuning> all() {
        ensureLoaded();
        return tuning;
    }

    // 던지기 피해: 고정값이 있으면 그것을, 없으면 원래 피해를 쓰고, 배수가 있으면 곱한다
    public static float throwDamage(ItemStack stack, float baseDamage) {
        ItemTuning t = get(stack.getItem());
        if (t == null) {
            return baseDamage;
        }
        float damage = t.throwDamage != null ? t.throwDamage : baseDamage;
        if (t.throwDamageMultiplier != null) {
            damage *= t.throwDamageMultiplier;
        }
        return Math.max(0.0F, damage);
    }

    // 던지기 소리. 설정이 없으면 null
    public static SoundEvent throwSound(ItemStack stack) {
        ItemTuning t = get(stack.getItem());
        return t == null ? null : t.throwSound;
    }

    // ---- 돌격 ----
    // 원래 값(base)을 받아 설정이 있으면 바꾼 값을, 없으면 받은 값을 그대로 돌려준다

    // 돌격이 시작되기까지의 시간(틱)
    public static int chargeDelayTicks(Item item, int base) {
        ItemTuning t = get(item);
        return t == null || t.chargeDelaySeconds == null ? base : toTicks(t.chargeDelaySeconds);
    }

    // 단계가 끝나는 시각(틱). 게임 안의 값은 "시작부터 이 단계가 끝날 때까지"의 누적 시간이다.
    // stage 0 = 1단계(탑승 해제), 1 = 2단계(밀치기), 2 = 3단계(피해)
    public static int chargeStageEndTicks(Item item, int stage, int base) {
        ItemTuning t = get(item);
        if (t == null || t.chargeStageSeconds == null) {
            return base;
        }
        float end = 0.0F;
        for (int i = 0; i <= stage; i++) {
            end += t.chargeStageSeconds[i];
        }
        return toTicks(end);
    }

    public static float chargeDamageMultiplier(Item item, float base) {
        ItemTuning t = get(item);
        return t == null || t.chargeDamageMultiplier == null ? base : t.chargeDamageMultiplier;
    }

    public static SoundEvent chargeSound(Item item, SoundEvent base) {
        ItemTuning t = get(item);
        return t == null || t.chargeSound == null ? base : t.chargeSound;
    }

    private static int toTicks(float seconds) {
        return Math.max(0, Math.round(seconds * TICKS_PER_SECOND));
    }

    // ---- 파일 읽기 ----

    private static Map<Item, ItemTuning> load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
        if (!Files.exists(file)) {
            writeDefaultFile(file);
            return Map.of();
        }

        Map<Item, ItemTuning> result = new HashMap<>();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) {
                tridentspear.LOGGER.warn("[config] {} must contain a JSON object; ignored", FILE_NAME);
                return Map.of();
            }
            JsonElement items = root.getAsJsonObject().get("items");
            if (items != null && items.isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : items.getAsJsonObject().entrySet()) {
                    parseItem(entry.getKey(), entry.getValue(), result);
                }
            }
        } catch (IOException | RuntimeException e) {
            tridentspear.LOGGER.warn("[config] failed to read {}: {}", FILE_NAME, e.toString());
            return Map.of();
        }
        tridentspear.LOGGER.info("[config] loaded {} item entries from {}", result.size(), FILE_NAME);
        return Map.copyOf(result);
    }

    private static void parseItem(String key, JsonElement value, Map<Item, ItemTuning> result) {
        if (!value.isJsonObject()) {
            tridentspear.LOGGER.warn("[config] {}: entry must be an object; ignored", key);
            return;
        }
        ResourceLocation id;
        try {
            id = ResourceLocation.parse(key);
        } catch (RuntimeException e) {
            tridentspear.LOGGER.warn("[config] {}: invalid item id; ignored", key);
            return;
        }
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            // 설치하지 않은 모드의 아이템일 수 있어서 경고가 아니라 안내로만 남긴다
            tridentspear.LOGGER.info("[config] {}: item not found (mod not installed?); ignored", key);
            return;
        }
        Item item = BuiltInRegistries.ITEM.get(id);

        JsonObject o = value.getAsJsonObject();
        ItemTuning t = new ItemTuning();
        t.throwDamage = number(o, "throwDamage", key);
        t.throwDamageMultiplier = number(o, "throwDamageMultiplier", key);
        t.throwSound = sound(o, "throwSound", key);
        t.chargeStageSeconds = stages(o, "chargeStageSeconds", key);
        t.chargeDelaySeconds = number(o, "chargeDelaySeconds", key);
        t.chargeDamageMultiplier = number(o, "chargeDamageMultiplier", key);
        t.chargeSound = sound(o, "chargeSound", key);
        result.put(item, t);
    }

    // 0 이상인 숫자. 없거나 잘못됐으면 null
    private static Float number(JsonObject o, String field, String key) {
        JsonElement el = o.get(field);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        try {
            float v = el.getAsFloat();
            if (Float.isNaN(v) || Float.isInfinite(v) || v < 0.0F) {
                tridentspear.LOGGER.warn("[config] {}.{}: must be a number >= 0; ignored", key, field);
                return null;
            }
            return v;
        } catch (RuntimeException e) {
            tridentspear.LOGGER.warn("[config] {}.{}: not a number; ignored", key, field);
            return null;
        }
    }

    private static SoundEvent sound(JsonObject o, String field, String key) {
        JsonElement el = o.get(field);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        try {
            ResourceLocation id = ResourceLocation.parse(el.getAsString());
            if (!BuiltInRegistries.SOUND_EVENT.containsKey(id)) {
                tridentspear.LOGGER.warn("[config] {}.{}: unknown sound {}; ignored", key, field, id);
                return null;
            }
            return BuiltInRegistries.SOUND_EVENT.get(id);
        } catch (RuntimeException e) {
            tridentspear.LOGGER.warn("[config] {}.{}: invalid sound id; ignored", key, field);
            return null;
        }
    }

    // 숫자 3개짜리 배열 (각각 0 이상). 아니면 null
    private static float[] stages(JsonObject o, String field, String key) {
        JsonElement el = o.get(field);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        try {
            JsonArray array = el.getAsJsonArray();
            if (array.size() != 3) {
                tridentspear.LOGGER.warn("[config] {}.{}: must have exactly 3 numbers; ignored", key, field);
                return null;
            }
            float[] values = new float[3];
            for (int i = 0; i < 3; i++) {
                values[i] = array.get(i).getAsFloat();
                if (Float.isNaN(values[i]) || Float.isInfinite(values[i]) || values[i] < 0.0F) {
                    tridentspear.LOGGER.warn("[config] {}.{}: numbers must be >= 0; ignored", key, field);
                    return null;
                }
            }
            return values;
        } catch (RuntimeException e) {
            tridentspear.LOGGER.warn("[config] {}.{}: must be an array of 3 numbers; ignored", key, field);
            return null;
        }
    }

    // 처음 켰을 때 설명과 예시가 든 파일을 만든다. items는 비어 있어서 아무것도 바뀌지 않는다
    private static void writeDefaultFile(Path file) {
        String text = """
                {
                  "_readme": "items 안에 \\"아이템id\\": { ... } 형태로 적고 게임을 다시 켜면 적용된다. 적지 않은 항목은 원래 값 그대로다. 아래 _examples를 복사해서 items 안에 붙여 넣고 고치면 된다.",
                  "items": {},
                  "_examples": {
                    "minecraft:trident": {
                      "throwDamage": 8.0,
                      "throwDamageMultiplier": 1.0,
                      "throwSound": "minecraft:item.trident.throw",
                      "chargeStageSeconds": [3.0, 3.5, 3.5],
                      "chargeDelaySeconds": 0.5,
                      "chargeDamageMultiplier": 1.2,
                      "chargeSound": "minecraft:item.trident.riptide_1"
                    }
                  }
                }
                """;
        try {
            Files.writeString(file, text, StandardCharsets.UTF_8);
            tridentspear.LOGGER.info("[config] created {}", file);
        } catch (IOException e) {
            tridentspear.LOGGER.warn("[config] could not create {}: {}", FILE_NAME, e.toString());
        }
    }
}
