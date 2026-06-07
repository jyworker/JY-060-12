export const BuffEffect = {
    DAMAGE_BOOST: 'DAMAGE_BOOST',
    HEAL_OVER_TIME: 'HEAL_OVER_TIME',
    SPEED_BOOST: 'SPEED_BOOST',
    DEFENSE_BOOST: 'DEFENSE_BOOST',
    COOLDOWN_REDUCTION: 'COOLDOWN_REDUCTION',
    DAMAGE_REDUCTION: 'DAMAGE_REDUCTION',
    INVINCIBLE: 'INVINCIBLE'
};

export const BuffEffectConfig = {
    [BuffEffect.DAMAGE_BOOST]: {
        name: '伤害加成',
        icon: '⚔️',
        color: '#ff6b6b'
    },
    [BuffEffect.HEAL_OVER_TIME]: {
        name: '持续回血',
        icon: '💚',
        color: '#51cf66'
    },
    [BuffEffect.SPEED_BOOST]: {
        name: '速度提升',
        icon: '⚡',
        color: '#ffd43b'
    },
    [BuffEffect.DEFENSE_BOOST]: {
        name: '防御提升',
        icon: '🛡️',
        color: '#74c0fc'
    },
    [BuffEffect.COOLDOWN_REDUCTION]: {
        name: '冷却缩减',
        icon: '⏱️',
        color: '#da77f2'
    },
    [BuffEffect.DAMAGE_REDUCTION]: {
        name: '伤害减免',
        icon: '🔰',
        color: '#69db7c'
    },
    [BuffEffect.INVINCIBLE]: {
        name: '无敌',
        icon: '✨',
        color: '#ffd700'
    }
};
