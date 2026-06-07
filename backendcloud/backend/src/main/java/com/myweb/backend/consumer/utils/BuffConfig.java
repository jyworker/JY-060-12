package com.myweb.backend.consumer.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.pojo.BuffEffect;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BuffConfig {
    private List<BuffEffectConfig> effects = new ArrayList<>();
    private boolean isInstant = false;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BuffEffectConfig {
        private BuffEffect effect;
        private double value;
        private long durationMs;
        private long tickIntervalMs;
        private boolean isSelfTarget = true;
    }

    public static BuffConfig parse(String jsonConfig) {
        BuffConfig config = new BuffConfig();
        if (jsonConfig == null || jsonConfig.isEmpty()) {
            config.setInstant(true);
            return config;
        }

        try {
            JSONObject json = JSON.parseObject(jsonConfig);
            if (json.containsKey("effects")) {
                JSONArray effectsArray = json.getJSONArray("effects");
                for (int i = 0; i < effectsArray.size(); i++) {
                    JSONObject effectJson = effectsArray.getJSONObject(i);
                    BuffEffectConfig effectConfig = new BuffEffectConfig();
                    effectConfig.setEffect(BuffEffect.valueOf(effectJson.getString("effect")));
                    effectConfig.setValue(effectJson.getDoubleValue("value"));
                    effectConfig.setDurationMs(effectJson.getLongValue("duration_ms"));
                    effectConfig.setTickIntervalMs(effectJson.getLongValue("tick_interval_ms"));
                    if (effectJson.containsKey("is_self_target")) {
                        effectConfig.setSelfTarget(effectJson.getBooleanValue("is_self_target"));
                    }
                    config.getEffects().add(effectConfig);
                }
            }
            if (json.containsKey("is_instant")) {
                config.setInstant(json.getBooleanValue("is_instant"));
            }
        } catch (Exception e) {
            config.setInstant(true);
        }

        return config;
    }

    public static String buildSampleDamageBoostConfig() {
        JSONObject config = new JSONObject();
        config.put("is_instant", false);
        JSONArray effects = new JSONArray();

        JSONObject damageBoost = new JSONObject();
        damageBoost.put("effect", "DAMAGE_BOOST");
        damageBoost.put("value", 0.3);
        damageBoost.put("duration_ms", 5000);
        damageBoost.put("tick_interval_ms", 0);
        damageBoost.put("is_self_target", true);
        effects.add(damageBoost);

        config.put("effects", effects);
        return config.toJSONString();
    }

    public static String buildSampleHealOverTimeConfig() {
        JSONObject config = new JSONObject();
        config.put("is_instant", false);
        JSONArray effects = new JSONArray();

        JSONObject heal = new JSONObject();
        heal.put("effect", "HEAL_OVER_TIME");
        heal.put("value", 5);
        heal.put("duration_ms", 5000);
        heal.put("tick_interval_ms", 1000);
        heal.put("is_self_target", true);
        effects.add(heal);

        config.put("effects", effects);
        return config.toJSONString();
    }

    public boolean hasBuffs() {
        return effects != null && !effects.isEmpty();
    }
}
