# 玩家 Wiki 维护

玩家 Wiki 使用 VitePress 1.6.4，源文件放在 `wiki/`，开发资料仍放在 `docs/`。这是独立的文档构建，不需要编译或启动 Minecraft。

## 本地操作

使用 Node.js 24 和 npm，在仓库根目录执行：

```bash
npm ci
npm run wiki:dev
```

构建和预览发行页面：

```bash
npm run wiki:build
npm run wiki:preview
```

命令输出带 `/pinkki-mc-mod/` 的本地地址。预览默认只绑定回环地址。`node_modules/`、Wiki 缓存和构建产物不提交；`package-lock.json` 必须提交，CI 使用 `npm ci`。

## 内容同步

每次面向玩家的玩法变更，在同一次提交中更新对应条目及 `wiki/changelog.md`。道具、配方、结构、多方块、生物与 Boss 均适用；移除功能也必须删除或标记旧说明，并修正相关链接。

正式条目只在必要时简洁注明适用 Minecraft 版本与 mod 版本。开发进度、实现/发布状态、测试与验收记录放在 `docs/`，不写进玩家章节；未提供的功能不描述为可用玩法，不从主版本推断次要目标支持情况。

新增条目时按序章、基础材料、道具、工作方块、武器与饰品、药水效果、生物和世界结构同步 `wiki/.vitepress/config.mts` 的导航或从分类页添加入口。基础材料页（`/items`）只收录主版本提供装备模组联动的材料，普通矿物与合成原料归入道具（`/tools`）。安装依赖与版本范围集中在序章，保留已有条目的页面地址和锚点。图片随文档提交并使用相对链接。开发与适配记录按 `docs/changes/` 流程维护。

## 玩家内容与配方图

面向玩家的正文只写获取、用途、操作与必要限制，不堆砌内部 ID、实现细节、测试记录、重复消耗说明、配方书解锁机制或泛化免责声明。技术信息、开发进度和测试验收事项放在 `docs/`。饼蛙刷怪蛋等简单道具只写注册 ID 和功能，不扩写颜色、计划或重复的获取说明。

合成页使用 `wiki/.vitepress/theme/components/CraftingRecipe.vue` 展示真实图标、合成格、产物和数量，材料名称可通过图标悬停和图下说明查看。组件支持无序、有序和动力合成，牛魔刀按实际配方展示三列四行。牛魔加工线使用 `CreateProcessing.vue` 读取粉碎、搅拌、冲压、洗涤、序列装配及锻造配方。瓜巴工作台使用 `GuabaConversion.vue` 展示实际加工配方 JSON，设备图标由 `scripts/render-workbench-icon.py` 从已入包的真实模型贴图生成等距投影，保持与设计源一致。

`wiki/recipes.md` 直接导入 1.20.1 游戏配方 JSON；修改材料或产物时同步图标映射即可，不另写一份材料数量。瓜巴图标复用 mod 资源，原版西瓜片取自 Minecraft 1.20.1 客户端资源，泥土、泥巴图标由该版本原版方块贴图作等距投影生成（非游戏截图）。这些 Minecraft 素材属于 Mojang，不纳入项目 MIT 许可。新增配方仍需核对图标、布局、数量及链接。

分类链接指向同名总览，具体条目保留独立锚点。变种在系列内介绍，召唤或转化所需的操作写在生物条目中，配方链接到对应道具。修改目录后运行 `python3 -m unittest scripts.tests.test_guide -k sidebar`，核对工作方块、武器与饰品、药水效果和生物四栏的标题、顺序和落点。

[瓜巴充电桩](../designs/guaba-charging-station/README.md)和[旮旯游戏机](../designs/zhang-galgame/README.md)的图标由各自的设计脚本读取模型面和贴图 UV，逐像素判断遮挡。避雷针和附魔台的图标由充电桩目录的 `icons.py` 使用本地原版 1.20.1 资源生成。

游戏内手册正文由本目录的玩家页面构建生成，维护方式见 [独立引导手册](guidebook.md)。修改入册正文需要重新构建并部署 1.20.1 JAR；纯网页导航或未入册页面调整无需构建 mod。断链和未支持的组件会阻止生成，不能只维护网页而忽略离线手册适配。

瓜巴药水使用 `GuabaBrewing.vue` 读取 `versions/1.20.1/src/main/resources/data/pinkkicore/guaba_potions.json`，与 Java 酿造注册共用定义；数值表同样读取定义。药水瓶、药液遮罩、酿造台、红石粉、荧石粉图标取自原版 1.20.1 客户端资源，药液由 CSS 着色；Minecraft 素材不纳入 MIT 许可。该定义是 JAR 启动时读取的配置，不提供数据包热重载。同步玩家条目、图标和更新记录后构建 Wiki。

## GitHub Pages

仓库 Settings → Pages → Source 选择 **GitHub Actions**，用户已完成该设置。`.github/workflows/wiki.yml` 在 `main` 上的 Wiki 源码、主版本配方数据、依赖或自身配置变更时构建并部署；PR 仅构建，不发布。也可在 `main` 上手动运行 **Build and deploy Wiki**。

默认网址为 <https://vitechliu.github.io/pinkki-mc-mod/>；配置中的 `base` 与仓库路径一致。更换仓库名或自定义域名时同步调整。工作流使用仓库自带 Token，无需新增个人 Token。

Pages 工作流独立于 mod 构建与 Release；发布 Wiki 不发布 mod，也不部署或重启游戏服务端。Wiki 构建失败（包括无效内部页面链接）会阻止该次文档部署；它不能自动判断说明与游戏行为是否一致，仍需审查内容。

## 验证范围

本地构建通过不代表远端 Pages 已发布。提交并推送后，需要查看 Wiki 工作流及部署网址才能确认在线结果。占位 Wiki 不涉及游戏功能变更，无需创建版本适配待办或运行游戏测试。

当前稳定版工具链的 `npm audit` 报告 3 项开发依赖告警（2 moderate、1 high，涉及 Vite/esbuild），暂无该稳定依赖范围内的自动修复。开发与预览服务器仅绑定 `127.0.0.1`；GitHub Pages 仅接收构建后的静态文件。这不代表开发依赖告警已修复，后续应随 VitePress 稳定版升级复查。预览使用 Vite CLI，避免 VitePress 1.x 预览命令忽略 host 参数。

雷霆瓜巴复用相同酿造组件，使用 `<GuabaBrewing thunder />` 选择定义中的 `thunder.brewing`；其属性表以 `<table data-effect="thunder_guaba">` 标记。手册编译器将两种药水的 `brewing`、`potion_stats` 块记录为对应效果 ID，客户端按 ID 筛选实际注册酿造配方，并把雷霆属性幅度乘 `thunder.amplitude_multiplier`。添加同类组件参数时同步手册编译器和渲染，不能只添加网页展示。
