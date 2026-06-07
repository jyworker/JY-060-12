export class BuffInstance {
    constructor(data) {
        this.buffId = data.buff_id;
        this.userId = data.user_id;
        this.effect = data.effect;
        this.value = data.value;
        this.durationMs = data.duration_ms;
        this.startTimeMs = data.start_time_ms;
        this.tickIntervalMs = data.tick_interval_ms;
        this.sourceSkillId = data.source_skill_id;
        this.isActive = true;
        this.lastTickTimeMs = this.startTimeMs;
    }

    isExpired(currentTimeMs) {
        return currentTimeMs - this.startTimeMs >= this.durationMs;
    }

    shouldTick(currentTimeMs) {
        if (this.tickIntervalMs <= 0) return false;
        return currentTimeMs - this.lastTickTimeMs >= this.tickIntervalMs;
    }

    tick(currentTimeMs) {
        this.lastTickTimeMs = currentTimeMs;
    }

    getRemainingTimeMs(currentTimeMs) {
        return Math.max(0, this.durationMs - (currentTimeMs - this.startTimeMs));
    }

    getRemainingSeconds(currentTimeMs) {
        return Math.ceil(this.getRemainingTimeMs(currentTimeMs) / 1000);
    }
}
