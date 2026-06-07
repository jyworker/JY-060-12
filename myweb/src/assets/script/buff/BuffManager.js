import { BuffInstance } from './BuffInstance.js';
import { BuffEffect, BuffEffectConfig } from './BuffEffect.js';

export class BuffManager {
    constructor(gamemap) {
        this.gamemap = gamemap;
        this.buffs = new Map();
        this.tanks = this.gamemap.tanks;
    }

    addBuff(data) {
        const buff = new BuffInstance(data);
        this.buffs.set(buff.buffId, buff);
        this.applyBuffEffect(buff);
        return buff;
    }

    removeBuff(buffId) {
        const buff = this.buffs.get(buffId);
        if (buff) {
            this.removeBuffEffect(buff);
            this.buffs.delete(buffId);
        }
    }

    handleBuffTick(data) {
        const buff = this.buffs.get(data.buff_id);
        if (buff && buff.effect === BuffEffect.HEAL_OVER_TIME) {
            const currentTime = Date.now();
            if (buff.shouldTick(currentTime)) {
                buff.tick(currentTime);
                this.applyHealTick(buff);
            }
        }
    }

    applyBuffEffect(buff) {
        switch (buff.effect) {
            case BuffEffect.DAMAGE_BOOST:
                this.applyDamageBoost(buff);
                break;
            case BuffEffect.SPEED_BOOST:
                this.applySpeedBoost(buff);
                break;
            case BuffEffect.DEFENSE_BOOST:
                this.applyDefenseBoost(buff);
                break;
            case BuffEffect.INVINCIBLE:
                this.applyInvincible(buff);
                break;
        }
    }

    removeBuffEffect(buff) {
        switch (buff.effect) {
            case BuffEffect.DAMAGE_BOOST:
                this.removeDamageBoost(buff);
                break;
            case BuffEffect.SPEED_BOOST:
                this.removeSpeedBoost(buff);
                break;
            case BuffEffect.DEFENSE_BOOST:
                this.removeDefenseBoost(buff);
                break;
            case BuffEffect.INVINCIBLE:
                this.removeInvincible(buff);
                break;
        }
    }

    applyDamageBoost(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.damageBoost = (tank.damageBoost || 0) + buff.value;
                break;
            }
        }
    }

    removeDamageBoost(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.damageBoost = Math.max(0, (tank.damageBoost || 0) - buff.value);
                break;
            }
        }
    }

    applySpeedBoost(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.speedBoost = (tank.speedBoost || 0) + buff.value;
                break;
            }
        }
    }

    removeSpeedBoost(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.speedBoost = Math.max(0, (tank.speedBoost || 0) - buff.value);
                break;
            }
        }
    }

    applyDefenseBoost(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.defenseBoost = (tank.defenseBoost || 0) + buff.value;
                break;
            }
        }
    }

    removeDefenseBoost(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.defenseBoost = Math.max(0, (tank.defenseBoost || 0) - buff.value);
                break;
            }
        }
    }

    applyInvincible(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.isInvincible = true;
                break;
            }
        }
    }

    removeInvincible(buff) {
        const hasOtherInvincible = this.hasBuffEffect(buff.userId, BuffEffect.INVINCIBLE, buff.buffId);
        if (!hasOtherInvincible) {
            for (let tank of this.tanks) {
                if (parseInt(tank.id) === buff.userId) {
                    tank.isInvincible = false;
                    break;
                }
            }
        }
    }

    applyHealTick(buff) {
        for (let tank of this.tanks) {
            if (parseInt(tank.id) === buff.userId) {
                tank.HP = Math.min(tank.maxHP, tank.HP + buff.value);
                if (tank.is_me === "me_A") {
                    this.gamemap.store.commit("updateMeAHP", tank.HP);
                } else if (tank.is_me === "me_B") {
                    this.gamemap.store.commit("updateMeBHP", tank.HP);
                }
                break;
            }
        }
    }

    hasBuffEffect(userId, effect, excludeBuffId = null) {
        const currentTime = Date.now();
        for (let buff of this.buffs.values()) {
            if (parseInt(buff.userId) === userId && 
                buff.effect === effect && 
                !buff.isExpired(currentTime) &&
                buff.buffId !== excludeBuffId) {
                return true;
            }
        }
        return false;
    }

    getBuffValue(userId, effect) {
        let total = 0;
        const currentTime = Date.now();
        for (let buff of this.buffs.values()) {
            if (parseInt(buff.userId) === userId && 
                buff.effect === effect && 
                !buff.isExpired(currentTime)) {
                total += buff.value;
            }
        }
        return total;
    }

    getUserBuffs(userId) {
        const currentTime = Date.now();
        const userBuffs = [];
        for (let buff of this.buffs.values()) {
            if (parseInt(buff.userId) === userId && !buff.isExpired(currentTime)) {
                userBuffs.push(buff);
            }
        }
        return userBuffs;
    }

    update() {
        const currentTime = Date.now();
        const toRemove = [];
        for (let buff of this.buffs.values()) {
            if (buff.isExpired(currentTime)) {
                toRemove.push(buff.buffId);
            }
        }
        for (let buffId of toRemove) {
            this.removeBuff(buffId);
        }
    }

    render(ctx, L) {
    }

    clear() {
        this.buffs.clear();
    }
}
