package com.myweb.backend.consumer.utils;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.consumer.WebSocketServer;
import com.myweb.backend.pojo.BuffEffect;
import com.myweb.backend.pojo.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class BuffManager {
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<Integer, List<BuffInstance>> userBuffs = new ConcurrentHashMap<>();
    private final long tickIntervalMs = 100;

    public BuffInstance applyBuff(Integer userId, BuffEffect effect, double value, long durationMs, long tickIntervalMs, String sourceSkillId) {
        lock.lock();
        try {
            String buffId = UUID.randomUUID().toString();
            long currentTime = System.currentTimeMillis();

            BuffInstance buff = new BuffInstance();
            buff.setBuffId(buffId);
            buff.setUserId(userId);
            buff.setEffect(effect);
            buff.setValue(value);
            buff.setDurationMs(durationMs);
            buff.setStartTimeMs(currentTime);
            buff.setTickIntervalMs(tickIntervalMs);
            buff.setLastTickTimeMs(currentTime);
            buff.setSourceSkillId(sourceSkillId);
            buff.setActive(true);

            userBuffs.computeIfAbsent(userId, k -> new ArrayList<>()).add(buff);

            broadcastBuffAdd(userId, buff);

            return buff;
        } finally {
            lock.unlock();
        }
    }

    public void removeBuff(Integer userId, String buffId) {
        lock.lock();
        try {
            List<BuffInstance> buffs = userBuffs.get(userId);
            if (buffs != null) {
                buffs.removeIf(b -> b.getBuffId().equals(buffId));
                broadcastBuffRemove(userId, buffId);
            }
        } finally {
            lock.unlock();
        }
    }

    public void tick() {
        lock.lock();
        try {
            long currentTime = System.currentTimeMillis();
            List<BuffInstance> expiredBuffs = new ArrayList<>();

            for (Map.Entry<Integer, List<BuffInstance>> entry : userBuffs.entrySet()) {
                Integer userId = entry.getKey();
                List<BuffInstance> buffs = entry.getValue();
                List<BuffInstance> toRemove = new ArrayList<>();

                for (BuffInstance buff : buffs) {
                    if (buff.isExpired(currentTime)) {
                        toRemove.add(buff);
                        expiredBuffs.add(buff);
                    } else if (buff.shouldTick(currentTime)) {
                        buff.tick(currentTime);
                        processBuffTick(userId, buff);
                    }
                }

                buffs.removeAll(toRemove);
                for (BuffInstance buff : toRemove) {
                    broadcastBuffRemove(userId, buff.getBuffId());
                }
            }
        } finally {
            lock.unlock();
        }
    }

    private void processBuffTick(Integer userId, BuffInstance buff) {
        if (buff.getEffect() == BuffEffect.HEAL_OVER_TIME) {
            broadcastBuffTick(userId, buff);
        }
    }

    public double getBuffValue(Integer userId, BuffEffect effect) {
        List<BuffInstance> buffs = userBuffs.get(userId);
        if (buffs == null) return 0;

        double total = 0;
        long currentTime = System.currentTimeMillis();
        for (BuffInstance buff : buffs) {
            if (buff.getEffect() == effect && !buff.isExpired(currentTime) && buff.isActive()) {
                total += buff.getValue();
            }
        }
        return total;
    }

    public boolean hasBuff(Integer userId, BuffEffect effect) {
        List<BuffInstance> buffs = userBuffs.get(userId);
        if (buffs == null) return false;

        long currentTime = System.currentTimeMillis();
        for (BuffInstance buff : buffs) {
            if (buff.getEffect() == effect && !buff.isExpired(currentTime) && buff.isActive()) {
                return true;
            }
        }
        return false;
    }

    public List<BuffInstance> getUserBuffs(Integer userId) {
        List<BuffInstance> buffs = userBuffs.get(userId);
        if (buffs == null) return new ArrayList<>();
        return new ArrayList<>(buffs);
    }

    public void clearUserBuffs(Integer userId) {
        lock.lock();
        try {
            userBuffs.remove(userId);
        } finally {
            lock.unlock();
        }
    }

    private void broadcastBuffAdd(Integer userId, BuffInstance buff) {
        JSONObject resp = new JSONObject();
        resp.put("event", "buff_add");
        resp.put("user_id", userId);
        resp.put("buff_id", buff.getBuffId());
        resp.put("effect", buff.getEffect().name());
        resp.put("value", buff.getValue());
        resp.put("duration_ms", buff.getDurationMs());
        resp.put("start_time_ms", buff.getStartTimeMs());
        resp.put("tick_interval_ms", buff.getTickIntervalMs());
        resp.put("source_skill_id", buff.getSourceSkillId());
        broadcastToUsersInGame(userId, resp);
    }

    private void broadcastBuffRemove(Integer userId, String buffId) {
        JSONObject resp = new JSONObject();
        resp.put("event", "buff_remove");
        resp.put("user_id", userId);
        resp.put("buff_id", buffId);
        broadcastToUsersInGame(userId, resp);
    }

    private void broadcastBuffTick(Integer userId, BuffInstance buff) {
        JSONObject resp = new JSONObject();
        resp.put("event", "buff_tick");
        resp.put("user_id", userId);
        resp.put("buff_id", buff.getBuffId());
        resp.put("effect", buff.getEffect().name());
        resp.put("value", buff.getValue());
        broadcastToUsersInGame(userId, resp);
    }

    private void broadcastToUsersInGame(Integer userId, JSONObject resp) {
        String message = resp.toJSONString();
        for (Map.Entry<Integer, WebSocketServer> entry : WebSocketServer.users.entrySet()) {
            entry.getValue().sendMessage(message);
        }
    }

    public long getTickIntervalMs() {
        return tickIntervalMs;
    }
}
