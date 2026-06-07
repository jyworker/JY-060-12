# 对话记录：持续性 Buff 系统实现

## 用户需求
请基于现有 Skill、UserSkill、UserUsingSkill 与 Game 线程内技能逻辑，扩展为支持持续性 Buff：例如"5 秒内伤害加成 30%"、"持续回血"。需要在 Game 内新增 Buff 时间轮或 tick 调度、技能效果的可组合配置（JSON schema）、与现有瞬发技能逻辑共存，并兼容前端事件协议不破坏旧客户端。

---

## 实现方案总览

### 一、后端核心实现

#### 1. 数据结构

**BuffEffect.java** - Buff 效果类型枚举
- `DAMAGE_BOOST` - 伤害加成
- `HEAL_OVER_TIME` - 持续回血
- `SPEED_BOOST` - 速度提升
- `DEFENSE_BOOST` - 防御提升
- `COOLDOWN_REDUCTION` - 冷却缩减
- `DAMAGE_REDUCTION` - 伤害减免
- `INVINCIBLE` - 无敌

**BuffInstance.java** - 运行时 Buff 实例
- buffId、userId、effect、value、durationMs、startTimeMs、tickIntervalMs、lastTickTimeMs、sourceSkillId、isActive
- 提供 `isExpired()`、`shouldTick()`、`tick()`、`getRemainingTimeMs()` 等方法

#### 2. Buff 管理器与时间轮调度

**BuffManager.java** - 核心 Buff 管理器
- 100ms tick 调度周期
- 自动过期检测和清理
- Tick 类型 Buff 的触发处理
- Buff 效果叠加计算
- WebSocket 事件广播（`buff_add`、`buff_remove`、`buff_tick`）

#### 3. Skill Buff 配置系统

**BuffConfig.java** - Buff 配置解析器
- JSON Schema 解析和验证
- 内置示例配置生成方法
- 支持多效果组合配置

**Skill.java** - 扩展 `buffConfig` 字段存储 JSON 配置
- 新增 `String buffConfig` 字段

#### 4. 集成到现有系统

**GamePool.java** - 集成 Buff 时间轮调度
- 每 100ms 执行 Buff tick
- 保持原有 1500ms 道具生成逻辑不变

**WebSocketServer.java** - 技能释放时自动应用 Buff
- 向后兼容：仅当请求包含 `skillId` 时才处理 Buff
- 新增 `applySkillBuffs()` 方法

---

### 二、前端核心实现

#### 1. Buff 系统核心

**BuffEffect.js** - Buff 效果配置（含图标和颜色）
**BuffInstance.js** - Buff 实例
**BuffManager.js** - 前端 Buff 管理器

#### 2. 集成到游戏

**GameMap.js** - 初始化 BuffManager
**socket.js** - 监听 Buff 事件（`buff_add`、`buff_remove`、`buff_tick`）
**tank.js** - 坦克 Buff 属性（伤害加成、防御、无敌等）
**fireball.js** - 伤害计算应用防御 Buff 和无敌效果
**skillBase.js** - 扩展支持 `skillId` 和 `buffConfig`

---

### 三、JSON Schema 配置示例

**伤害加成 30%，持续 5 秒：**
```json
{
  "is_instant": false,
  "effects": [
    {
      "effect": "DAMAGE_BOOST",
      "value": 0.3,
      "duration_ms": 5000,
      "tick_interval_ms": 0,
      "is_self_target": true
    }
  ]
}
```

**持续回血，每秒 5 点，持续 5 秒：**
```json
{
  "is_instant": false,
  "effects": [
    {
      "effect": "HEAL_OVER_TIME",
      "value": 5,
      "duration_ms": 5000,
      "tick_interval_ms": 1000,
      "is_self_target": true
    }
  ]
}
```

---

### 四、协议兼容性保证

1. **旧客户端完全兼容**：
   - 不发送 `skillId` 时，不会触发 Buff 逻辑
   - 旧的 `set_show_fireball` 事件参数保持不变
   - 新增的 `buff_*` 事件会被旧客户端忽略

2. **新客户端增强**：
   - 通过 `send_set_show_fireball_with_skill()` 发送 `skillId`
   - 接收并处理 `buff_add`、`buff_remove`、`buff_tick` 事件

---

### 五、新增文件列表

#### 后端文件
- [BuffEffect.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/pojo/BuffEffect.java)
- [BuffInstance.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/consumer/utils/BuffInstance.java)
- [BuffManager.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/consumer/utils/BuffManager.java)
- [BuffConfig.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/consumer/utils/BuffConfig.java)
- [buff-config-schema.json](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/resources/buff-config-schema.json)

#### 前端文件
- [BuffEffect.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/buff/BuffEffect.js)
- [BuffInstance.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/buff/BuffInstance.js)
- [BuffManager.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/buff/BuffManager.js)

#### 修改的文件
- [Skill.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/pojo/Skill.java)
- [GamePool.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/consumer/utils/GamePool.java)
- [WebSocketServer.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/consumer/WebSocketServer.java)
- [AdminController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/controller/admin/AdminController.java)
- [AdminServerImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/backendcloud/backend/src/main/java/com/myweb/backend/service/impl/admin/AdminServerImpl.java)
- [GameMap.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/GameMap.js)
- [socket.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/socket.js)
- [tank.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/tank.js)
- [fireball.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/skill/fireball.js)
- [skillBase.js](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-12/myweb/src/assets/script/skill/skillBase.js)

---

### 六、使用方式

1. 在数据库的 `skill` 表中，为需要 Buff 的技能设置 `buff_config` 字段为 JSON 格式
2. 前端释放技能时，确保传递 `skillId`（现有代码已支持）
3. Buff 会自动应用并通过时间轮调度生效

### 七、验证状态

✅ 后端编译成功
✅ 与现有瞬发技能逻辑共存
✅ 前端事件协议向后兼容
