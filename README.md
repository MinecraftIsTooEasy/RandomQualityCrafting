# RandomQualityCrafting
Minecraft 模组 - 合成物品时随机生成品质

## 联动 API

其他模组可以把自定义物品类注册到本模组已有的词缀池。注册会对该类的实例及其子类生效，多个池可以同时注册。

```java
import com.github.hahahha.randomqualitycrafting.api.AffixPoolApi;

AffixPoolApi.registerItemClass(MyPickaxe.class, AffixPoolApi.PICKAXE);
AffixPoolApi.registerItemClass(MyWeapon.class, AffixPoolApi.WEAPON);

// 给整个自定义工具类及其子类额外开放指定词缀
AffixPoolApi.addAffixesToItemClass(MySpecialTool.class, "area_mining", "prosperity");

// 给单个物品额外开放指定词缀，不影响同类的其他物品
AffixPoolApi.addAffixesToItem(MySpecialTool.INSTANCE, "area_mining", "prosperity");
```

可用类别池包括 `WEAPON`、`TOOL`、`PICKAXE`、`ARMOR`、`HELMET`、`CHEST`、`LEGGINGS` 和 `BOOTS`。已有 `universal` 类型的词缀无需注册类别池，任何物品都可以抽到。`PICKAXE` 会同时获得工具类词缀，护具部位池会同时获得护具类词缀。

`addAffixesToItemClass` 对指定类及其子类的物品开放词缀，`addAffixesToItem` 则只影响传入的单个物品实例。词缀 ID 使用本模组现有配置中的 ID，多个调用会累加。可分别用 `clearItemClassAffixes` 和 `clearItemAffixes` 清除额外词缀注册；类别池注册仍可用 `unregisterItemClass` 移除。

