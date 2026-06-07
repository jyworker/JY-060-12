package com.myweb.backend.consumer.utils;

import com.myweb.backend.pojo.BuffEffect;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BuffInstance {
    private String buffId;
    private Integer userId;
    private BuffEffect effect;
    private double value;
    private long durationMs;
    private long startTimeMs;
    private long tickIntervalMs;
    private long lastTickTimeMs;
    private String sourceSkillId;
    private boolean isActive;

    public boolean isExpired(long currentTimeMs) {
        return currentTimeMs - startTimeMs >= durationMs;
    }

    public boolean shouldTick(long currentTimeMs) {
        return currentTimeMs - lastTickTimeMs >= tickIntervalMs;
    }

    public void tick(long currentTimeMs) {
        this.lastTickTimeMs = currentTimeMs;
    }

    public double getRemainingTimeMs(long currentTimeMs) {
        return Math.max(0, durationMs - (currentTimeMs - startTimeMs));
    }
}
