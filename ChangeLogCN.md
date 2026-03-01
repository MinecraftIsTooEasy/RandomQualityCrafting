v0.0.1
核心机制
合成所有可损坏工具（剑、镐、斧、盔甲等）时，自动为其随机赋予品质。

品质范围从 wretched 到 legendary，概率可在配置文件中调整。

工具的实际耐久值根据品质乘以对应倍率（默认 0.5× 至 3.5×）。

铁砧重铸：将一把满耐久的工具放入铁砧第一个槽位，第二个槽位放入对应材质的锭，可触发重铸。

重铸后的工具保留原附魔，品质重新随机，耐久恢复满值。

重铸消耗一个锭，不消耗经验，需要铁砧材质不低于工具材质（例如铁砧只能重铸铁及以下材质工具）。

禁用原版合成台右键切换品质的功能。

配置文件
配置文件位于 config/RandomQualityCrafting_config.json。

probabilities：定义八种品质的生成概率（默认值：wretched 5%，poor 10%，average 65%，fine 10%，excellent 5%，superb 3%，masterwork 1.5%，legendary 0.5%）。

attributes：每种品质对应的耐久倍率（默认值：wretched 0.5，poor 0.75，average 1.0，fine 1.5，excellent 2.0，superb 2.5，masterwork 3.0，legendary 3.5）。

enableRecast：是否启用铁砧重铸功能（默认 true）。

enableITECompatibility：是否开启与 MITE-ITE 模组的兼容模式（默认 true）。开启后若检测到 ITE 模组，将自动禁用随机品质和重铸功能以避免冲突；关闭则强制启用功能，但可能引发不稳定。

登录提示
玩家登录时显示当前配置下的期望耐久倍率（相对于原版）。

若检测到 ITE 模组且兼容模式开启，会提示“ITE兼容模式已开启，随机品质和重铸功能已禁用”。

若检测到 ITE 模组且兼容模式关闭，会警告“ITE兼容模式已关闭，可能引发冲突”。

兼容性
依赖 FishModLoader ≥ 3.4.2。

与 MITE-ITE 模组部分兼容：建议保持 enableITECompatibility = true，此时随机品质和重铸功能会自动关闭，确保游戏稳定。如需体验本模组全部功能，可关闭兼容模式，但风险自负。

与其他修改品质、合成或铁砧的模组可能冲突，请根据实际情况调整。

其他
优化工具提示中的耐久显示，使其与实际耐久系数一致。

首次启动自动生成默认配置文件。