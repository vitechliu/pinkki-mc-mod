import { defineConfig } from 'vitepress'

export default defineConfig({
  lang: 'zh-CN',
  title: 'PinkkiCore Wiki',
  description: 'PinkkiCore 玩家指南：道具、合成、结构、多方块与 Boss。',
  base: '/pinkki-mc-mod/',
  cleanUrls: true,
  themeConfig: {
    nav: [
      { text: '首页', link: '/' },
      { text: '开始阅读', link: '/guide' }
    ],
    sidebar: [
      { text: '序章', items: [
        { text: '模组简介', link: '/guide' },
        { text: '瓜巴手册', link: '/handbook' },
        { text: '项目版本与模组依赖', link: '/guide#versions' }
      ] },
      { text: '基础材料', link: '/items', items: [
        { text: '瓜巴', link: '/items#guaba' },
        { text: '雷霆瓜巴', link: '/items#thunder-guaba' },
        { text: '云梦与瓜巴云梦', link: '/items#cloud-dream' },
        { text: '冥梦与瓜巴冥梦', link: '/items#nether-dream' },
        { text: '旮旯之魂', link: '/items#galgame-soul' },
        { text: '魔人之魂', link: '/items#demon-soul' },
        { text: '忘我锭与忘我之魂', link: '/zone#materials' },
        { text: '圣天之魂', link: '/sunseed#sunavalon-soul' }
      ] },
      { text: '道具', link: '/tools', items: [
        { text: '粉红矿', link: '/tools#pink-ore' },
        { text: '张哥之爱', link: '/galgame#zhang-fav' },
        { text: '牛魔材料', link: '/niumo#pinkki-nm' },
        { text: '沉默之核', link: '/silence#silence-core' },
        { text: '愁神之泪', link: '/jiaochou-cat#sorrow-tear' },
        { text: '蛇蛇皮', link: '/tools#snake-skin' },
        { text: '碎玻璃与雨水', link: '/tools#rain-materials' },
        { text: '爪子与爪巴', link: '/tools#zhaoba' },
        { text: '新蛋', link: '/tools#new-egg' },
        { text: '星可酱与星可酱面包', link: '/tools#xingke-sauce-bread' },
        { text: '码丽丝<代码>TB-11', link: '/tools#maliss-tb-11' },
        { text: '串子', link: '/yue-tian-han#chuan-zi' },
        { text: '饼蛙的橘子', link: '/tools#bingwa-orange' },
        { text: '杂鱼与熟杂鱼', link: '/tools#za-fish' },
        { text: '瓜巴杂鱼', link: '/tools#guaba-za-fish' },
        { text: '瓜巴之源', link: '/white-saint#guaba-source' },
        { text: '瓜巴之魂', link: '/white-saint#guaba-soul' },
        { text: '瓜巴幸运方块', link: '/tools#guaba-lucky-block' },
        { text: '瓜巴床', link: '/tools#guaba-bed' },
        { text: '瓜巴龙蛋', link: '/tools#guaba-dragon-eggs' },
        { text: '刷怪蛋', link: '/tools#spawn-eggs' }
      ] },
      { text: '工作方块', link: '/work-blocks', items: [
        { text: '瓜巴工作台', link: '/guaba-workbench' },
        { text: '瓜巴充电桩', link: '/work-blocks#guaba-charging-station' },
        { text: '瓜巴中子态素压缩机', link: '/work-blocks#guaba-neutron-compressor' },
        { text: '瓜巴墨囊榨汁机', link: '/work-blocks#guaba-ink-juicer' },
        { text: '石中剑', link: '/galgame#sword-in-stone' },
        { text: '旮旯游戏机', link: '/galgame#galgame-arcade' },
        { text: '牛魔台', link: '/niumo#niumo-table' },
        { text: '牛魔加工线', link: '/niumo#niumo-line' },
        { text: '圣天树仪式', link: '/sunseed#ritual' },
        { text: '伍神像', link: '/work-blocks#wu-statue' }
      ] },
      { text: '武器与饰品', link: '/equipment', items: [
        { text: '瓜巴剑', link: '/equipment#guaba-sword' },
        { text: '瓜巴弓', link: '/equipment#guaba-bow' },
        { text: '无声之刃', link: '/silence#silent-blade' },
        { text: '牛魔刀', link: '/niumo#niumato' },
        { text: '牛魔棒', link: '/niumo#niumo-rod' },
        { text: '牛魔合金刀', link: '/niumo#alloy-blade' },
        { text: '粉饰', link: '/equipment#accessories' },
        { text: '瓜巴头套', link: '/equipment#guaba-hood' },
        { text: '粉红之祝', link: '/equipment#pink-blessing' },
        { text: '六花的花伞', link: '/equipment#rikka-parasol' },
        { text: '碎雨相', link: '/equipment#shattered-rain' },
        { text: '伍咒之戒', link: '/equipment#ring-of-five-curses' },
        { text: '最爱之人', link: '/galgame#favorite-person' },
        { text: '旮旯之心', link: '/galgame#galgame-heart' },
        { text: '牛魔头盔', link: '/niumo#niumo-helmet' },
        { text: '牛魔绸鬓', link: '/niumo#niumo-whiskers' },
        { text: '爱猫之人', link: '/jiaochou-cat#cat-lover' },
        { text: '忘我系列粉饰', link: '/zone#accessories' },
        { text: '卫戍终端与盟约', link: '/garrison-terminal' },
        { text: '反串手镯', link: '/yue-tian-han#counter-bracelet' },
        { text: '圣天之胫', link: '/sunseed#greaves' }
      ] },
      { text: '药水效果', items: [
        { text: '瓜巴药水', link: '/guaba-potions' },
        { text: '雷霆瓜巴药水', link: '/guaba-potions#thunder-guaba' },
        { text: '旮旯', link: '/galgame#galgame' },
        { text: '牛魔效果', link: '/niumo#niumo' }
      ] },
      { text: '忘我界', link: '/zone', items: [
        { text: '进画与回程', link: '/zone#travel' },
        { text: '衔尾蛇与太空酱', link: '/zone#boss' },
        { text: '忘我锭与忘我之魂', link: '/zone#materials' },
        { text: '忘我系列粉饰', link: '/zone#accessories' }
      ] },
      { text: '生物', link: '/bosses', items: [
        { text: '墨汁噫麵', link: '/bosses#ink-pasta' },
        { text: '张小弟与张哥', link: '/galgame#zhang' },
        { text: '牛人', link: '/niumo#bullman' },
        { text: '又菜又爱玩', link: '/niumo#lao-cai' },
        { text: '瓜巴龙与变种', link: '/bosses#guaba-dragons' },
        { text: '粉红妹', link: '/bosses#pinkki' },
        { text: '瓜巴影融', link: '/bosses#guaba-yingrong' },
        { text: '饼蛙', link: '/bosses#bingwa' },
        { text: '阵营与特殊敌对', link: '/bosses#factions' },
        { text: '浇愁猫', link: '/bosses#jiaochou-cat' },
        { text: '牢寒', link: '/yue-tian-han#yue-tian-han' },
        { text: '小白', link: '/white-saint#little-white-rat' },
        { text: '白圣帝君', link: '/white-saint#white-saint-emperor' },
        { text: '默感', link: '/silence#mo-gan' },
        { text: '衔尾蛇与太空酱', link: '/zone#boss' },
        { text: '槌子蛇', link: '/bosses#hammer-snake' },
        { text: '野外遇见与掉落', link: '/bosses#wildlife' },
        { text: 'Specter 交易', link: '/sunseed#specter' }
      ] },
      { text: '世界结构', link: '/structures' },
      { text: '圣种系列', link: '/sunseed' },
      { text: '合成与加工', link: '/recipes' },
      { text: '更新记录', link: '/changelog' }
    ],
    search: { provider: 'local', options: { locales: { root: { translations: {
      button: { buttonText: '搜索文档', buttonAriaLabel: '搜索文档' },
      modal: { noResultsText: '没有找到相关内容', resetButtonTitle: '清除搜索',
        footer: { selectText: '选择', navigateText: '切换', closeText: '关闭' } }
    } } } } },
    socialLinks: [{ icon: 'github', link: 'https://github.com/vitechliu/pinkki-mc-mod' }],
    outline: { label: '本页目录' },
    docFooter: { prev: '上一页', next: '下一页' },
    sidebarMenuLabel: '目录',
    returnToTopLabel: '返回顶部',
    darkModeSwitchLabel: '外观',
    footer: { message: 'PinkkiCore · Minecraft Java 版模组', copyright: 'MIT License' }
  }
})
