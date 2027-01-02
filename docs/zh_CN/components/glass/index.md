# Glass 组件

`miuix-glass` 提供玻璃按钮、导航栏与侧边栏、标签栏、菜单、对话框与底部抽屉。

## 组件

| 组件 | 描述 | 常见用途 |
| --- | --- | --- |
| [GlassIconButton](./glassiconbutton) | 圆形玻璃图标按钮 | 工具栏与悬浮操作 |
| [GlassFloatingActionButton](./glassfloatingactionbutton) | 圆形玻璃悬浮操作按钮 | 主要悬浮操作 |
| [GlassFloatingToolbar](./glassfloatingtoolbar) | 悬浮玻璃工具栏容器 | 悬浮操作组 |
| [GlassTextField](./glasstextfield) | 适配半透明玻璃表面的文本输入框 | 对话框与抽屉输入 |
| [GlassSecureTextField](./glasstextfield#密码输入) | 适配半透明玻璃表面的密码输入框 | 对话框中输入密码 |
| [GlassTopAppBar](./glasstopappbar) | 可折叠玻璃顶栏 | 页面标题与操作 |
| [GlassActionBar](./glassnavigationbar#glassactionbar) | 悬浮玻璃操作栏 | 上下文操作 |
| [GlassNavigationBar](./glassnavigationbar) | 悬浮玻璃导航栏 | 主要页面切换 |
| [GlassNavigationRail](./glassnavigationrail) | 折叠后并入导航栏的悬浮玻璃侧边栏 | 宽屏下的页面切换 |
| [GlassSearchOverlay](./glasssearchoverlay) | 带顶部渐进模糊的全屏液态玻璃搜索浮层 | 页内搜索模式 |
| [GlassTabRow](./glasstabrow) | 独立胶囊玻璃标签栏 | 内容分类 |
| [GlassTransformPopup](./glasstransformpopup) | 从按钮变换展开的菜单 | 工具栏更多操作 |
| [GlassPopup](./glasspopup) | 锚定式玻璃菜单 | 操作选择 |
| [GlassSecondaryPopup](./glasssecondarypopup) | 一级菜单旁的二级菜单 | 级联菜单 |
| [GlassIconDropdownMenu](./glassicondropdownmenu) | 从玻璃按钮展开的级联菜单 | 工具栏更多操作 |
| [GlassDropdownPopup](./glassdropdownpopup) | 从设置行展开的玻璃下拉弹窗 | 选项选择 |
| [GlassDropdownPreference](./glassdropdownpreference) | 内置玻璃下拉弹窗的设置行 | 设置选项选择 |
| [GlassDialog](./glassdialog) | 遮罩之上的玻璃对话框 | 提示与确认 |
| [GlassDialogButton](./glassdialog#glassdialogbutton) | 共享对话框材质的操作按钮 | 对话框操作 |
| [GlassBottomSheet](./glassbottomsheet) | 贴底玻璃抽屉 | 补充内容与操作 |
| [GlassCard](./glasscard) | 用于玻璃表面内容的半透明卡片 | 在抽屉与对话框中分组内容 |

## 配置

依赖与背景采样配置见[玻璃表面](/zh_CN/guide/glass#配置)。可选的 `miuix-icons-symbol` 模块通过 `MiuixIcons.Symbol` 提供可变符号图标。

## 使用要求

- 按钮、顶栏、底栏与标签栏可直接用于页面布局。
- 弹窗菜单需要整页 `BoxScope`；锚点上报窗口坐标，弹窗会减去自身宿主的窗口偏移。
- `GlassDialog`、`GlassBottomSheet` 与 `GlassDropdownPreference` 需要 Miuix [Scaffold](../basic/scaffold)。

背景采样不能包含玻璃表面自身，见[背景采样](/zh_CN/guide/glass#background-sampling)。

## 相关文档

- [材质](/zh_CN/guide/material)：渲染原语、材质定义与边缘描边。
- [玻璃表面](/zh_CN/guide/glass)：表面、修饰符与背景采样。
- [图标系统](/zh_CN/guide/icons)：Glass 图标的引入与字重。
