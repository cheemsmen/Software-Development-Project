# -*- coding: utf-8 -*-
"""生成设计文档四张核心图的 SVG 与 HTML 包装文件（供 Edge 无头截图转 PNG）。"""
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent
SRC = OUT / "src"
SRC.mkdir(parents=True, exist_ok=True)

FONT = "'Microsoft YaHei','SimHei',sans-serif"
BOX_FILL = "#EDF2FA"
BOX_STROKE = "#3F6398"
KEY_FILL = "#FDF1E3"
KEY_STROKE = "#C1772F"
TEXT = "#1F2937"
MUTED = "#4B5563"
ARROW = "#3F4A5A"


def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def box(x, y, w, h, lines, fill=BOX_FILL, stroke=BOX_STROKE, dash=None, lw=2.4,
        title_size=26, body_size=18, gap=28, top_pad=None, anchor="middle"):
    parts = [f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="12" ry="12" '
             f'fill="{fill}" stroke="{stroke}" stroke-width="{lw}"'
             + (f' stroke-dasharray="{dash}"' if dash else "") + '/>']
    cx = x + w / 2 if anchor == "middle" else x + 18
    if top_pad is None:
        total = title_size + gap * (len(lines) - 1)
        cy = y + h / 2 - total / 2 + title_size * 0.78
    else:
        cy = y + top_pad
    for i, ln in enumerate(lines):
        size = title_size if i == 0 else body_size
        weight = "bold" if i == 0 else "normal"
        color = TEXT if i == 0 else MUTED
        parts.append(f'<text x="{cx}" y="{cy:.1f}" font-family="{FONT}" font-size="{size}" '
                     f'font-weight="{weight}" fill="{color}" text-anchor="{anchor}">{esc(ln)}</text>')
        cy += gap
    return "\n".join(parts)


def label(x, y, s, size=15, color=MUTED, anchor="middle", weight="normal", bg=None, pad=6):
    out = ""
    if bg:
        w = len(s) * size * 0.78 + pad * 2
        if anchor == "middle":
            bx = x - w / 2
        elif anchor == "end":
            bx = x - w
        else:
            bx = x
        out += (f'<rect x="{bx:.0f}" y="{y - size:.0f}" width="{w:.0f}" '
                f'height="{size * 1.55:.0f}" fill="{bg}" rx="4"/>')
    out += (f'<text x="{x}" y="{y}" font-family="{FONT}" font-size="{size}" fill="{color}" '
            f'text-anchor="{anchor}" font-weight="{weight}">{esc(s)}</text>')
    return out


def arrow_marker(mid="ah"):
    return (f'<defs><marker id="{mid}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" '
            f'markerHeight="7" orient="auto-start-reverse">'
            f'<path d="M 0 0 L 10 5 L 0 10 z" fill="{ARROW}"/></marker></defs>')


def poly(pts, dash=None, mid="ah"):
    p = " ".join(f"{x},{y}" for x, y in pts)
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<polyline points="{p}" fill="none" stroke="{ARROW}" stroke-width="2.2"{d} '
            f'marker-end="url(#{mid})"/>')


def line(x1, y1, x2, y2, dash=None, width=2.2, color=ARROW):
    d = f' stroke-dasharray="{dash}"' if dash else ""
    return (f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="{color}" '
            f'stroke-width="{width}"{d}/>')


def svg(w, h, body):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" '
            f'viewBox="0 0 {w} {h}">\n<rect width="{w}" height="{h}" fill="#FFFFFF"/>\n'
            f'{arrow_marker()}\n{body}\n</svg>')


# ---------------------------------------------------------------- 图1 模块结构
def fig1():
    W, H = 1400, 780
    b = [box(380, 60, 640, 118, ["minispring-tests",
                                 "JUnit 5 测试模块：14 个测试类 / 78 个用例 / 33 个测试 Bean",
                                 "pom.xml 中 demo 依赖为 test 作用域"], fill=KEY_FILL, stroke=KEY_STROKE),
         box(60, 300, 540, 118, ["demo-venue", "场地登记演示：VenueService / VenueStore / 通知发送",
                                 "以接口 VenueOperations 对外暴露"]),
         box(800, 300, 540, 118, ["demo-library", "图书借阅演示：工作流 / 策略 / 状态 / 事件 / 适配器",
                                  "以接口 LibraryOperations 对外暴露"]),
         box(380, 560, 640, 140, ["minispring-core", "IoC 容器（注册、创建、注入、作用域、生命周期）",
                                  "AOP 动态代理 + 访问统计；18 个源文件，无第三方运行时依赖"])]
    b += [poly([(560, 178), (560, 240), (330, 240), (330, 300)]),
          poly([(840, 178), (840, 240), (1070, 240), (1070, 300)]),
          label(430, 232, "依赖（test 作用域）", bg="#FFFFFF"),
          label(970, 232, "依赖（test 作用域）", bg="#FFFFFF"),
          poly([(330, 418), (330, 500), (620, 500), (620, 560)]),
          poly([(1070, 418), (1070, 500), (780, 500), (780, 560)]),
          label(430, 492, "依赖（compile）", bg="#FFFFFF"),
          label(970, 492, "依赖（compile）", bg="#FFFFFF"),
          label(700, 740, "箭头表示 Maven 模块依赖方向：上层依赖下层，下层不引用上层任何类型；"
                          "核心模块不出现任何 demo 包名", 16)]
    return svg(W, H, "\n".join(b))


# ---------------------------------------------------------------- 图2 核心结构
def fig2():
    W, H = 1500, 1050
    b = [box(380, 40, 740, 130, ["MiniApplicationContext（外观）",
                                 "register / start / getBean / getBeanAccessStats / close",
                                 "私有状态 state：NEW → RUNNING → CLOSED"]),
         box(760, 210, 330, 110, ["«interface» BeanFactory", "getBean(String)",
                                  "getBean(Class<T>) / close()"],
             fill="#FFFFFF", dash="7 5", body_size=17, gap=26),
         box(100, 420, 400, 150, ["MetricsBeanFactory（装饰器）", "implements BeanFactory，delegate 委托",
                                  "成功 / 失败计数（synchronized）", "getBeanAccessStats()"]),
         box(1000, 420, 450, 170, ["DefaultBeanFactory（工厂）", "registry / proxyFactory",
                                   "singletonTargets / destroyOrder / creating",
                                   "两个 Scope 实现：Singleton / Prototype"])]
    b += [poly([(700, 170), (700, 195), (300, 195), (300, 420)]),
          label(520, 208, "持有：容器只通过它取 Bean", bg="#FFFFFF"),
          poly([(500, 495), (1000, 495)]),
          label(750, 483, "delegate 委托：真实创建与缓存在此完成", bg="#FFFFFF"),
          poly([(300, 420), (300, 355), (820, 355), (820, 320)], dash="7 5"),
          poly([(1230, 420), (1230, 355), (1030, 355), (1030, 320)], dash="7 5"),
          label(560, 346, "实现", 14, bg="#FFFFFF"),
          label(1170, 346, "实现", 14, bg="#FFFFFF"),
          box(60, 700, 380, 140, ["BeanDefinitionRegistry", "register / get / require / findByType",
                                  "BeanDefinition(name, class, scope)"], title_size=21, body_size=17, gap=26),
          box(480, 700, 380, 140, ["«interface» Scope（策略）", "get(name, Supplier) 取或建",
                                   "SingletonScope / PrototypeScope"], body_size=17, gap=26),
          box(900, 690, 540, 200, ["ProxyFactory（动态代理）", "wrapIfNeeded(target)：无 @Monitored 返回原对象",
                                   "拦截器链 Logging → Timing（责任链）",
                                   "ReflectiveMethodInvocation#proceed 推进",
                                   "InvocationTraceRecorder 记录五段轨迹"], body_size=17)]
    b += [poly([(1225, 590), (1225, 645), (250, 645), (250, 700)]),
          poly([(670, 645), (670, 700)]),
          poly([(1170, 645), (1170, 690)]),
          label(450, 638, "读取定义 / 按类型查询", 14, bg="#FFFFFF"),
          label(760, 636, "创建、缓存与销毁", 14, bg="#FFFFFF"),
          label(1020, 680, "wrapIfNeeded 增强", 14, bg="#FFFFFF"),
          box(60, 900, 520, 96, ["注解（运行期反射读取）", "@Init / @Destroy / @Monitored / @Qualifier"],
              fill="#FFFFFF", dash="7 5", body_size=17, gap=26, top_pad=42, title_size=22),
          box(620, 900, 340, 96, ["BeanAccessStats", "(总请求, 成功, 失败)"],
              fill="#FFFFFF", dash="7 5", body_size=17, gap=26, top_pad=42, title_size=22),
          box(1000, 920, 440, 76, ["MiniSpringException", "所有非法状态与配置错误的统一出口"],
              fill="#FFFFFF", dash="7 5", body_size=16, gap=24, top_pad=32, title_size=22)]
    return svg(W, H, "\n".join(b))


# ---------------------------------------------------------------- 时序图公共件
def lifeline(cx, head_top, head_w, head_h, name, sub, body_bottom,
             fill=BOX_FILL, stroke=BOX_STROKE, name_size=16):
    x = cx - head_w / 2
    parts = [f'<rect x="{x}" y="{head_top}" width="{head_w}" height="{head_h}" rx="10" ry="10" '
             f'fill="{fill}" stroke="{stroke}" stroke-width="2.2"/>',
             f'<text x="{cx}" y="{head_top + 34}" font-family="{FONT}" font-size="{name_size}" '
             f'font-weight="bold" fill="{TEXT}" text-anchor="middle">{esc(name)}</text>']
    if sub:
        parts.append(f'<text x="{cx}" y="{head_top + 58}" font-family="{FONT}" font-size="14" '
                     f'fill="{MUTED}" text-anchor="middle">{esc(sub)}</text>')
    parts.append(line(cx, head_top + head_h, cx, body_bottom, dash="6 6", width=1.8, color="#9AA7B8"))
    return "\n".join(parts)


def msg(y, x_from, x_to, text, dash=None, size=15, idx=None, color=TEXT, lx=None, anchor="middle"):
    prefix = f"{idx} " if idx else ""
    txt = prefix + text
    parts = []
    if abs(x_to - x_from) < 6:
        parts.append(f'<path d="M {x_from} {y} h 44 v 26 h -44" fill="none" stroke="{ARROW}" '
                     f'stroke-width="2" marker-end="url(#ah)"/>')
        parts.append(label(x_from + 54, y + 16, txt, size, color, anchor="start", bg="#FFFFFF"))
        return "\n".join(parts)
    d = f' stroke-dasharray="{dash}"' if dash else ""
    parts.append(f'<line x1="{x_from}" y1="{y}" x2="{x_to}" y2="{y}" stroke="{ARROW}" '
                 f'stroke-width="2"{d} marker-end="url(#ah)"/>')
    px = (x_from + x_to) / 2 if lx is None else lx
    parts.append(label(px, y - 12, txt, size, color, bg="#FFFFFF", anchor=anchor))
    return "\n".join(parts)


# ---------------------------------------------------------------- 图3 Bean 创建与注入
def fig3():
    W, H = 1800, 1460
    bottom = 1350
    xs = [110, 360, 610, 865, 1120, 1370, 1630]
    b = [lifeline(xs[0], 40, 190, 86, "调用方", "App / Demo", bottom),
         lifeline(xs[1], 40, 240, 86, "MiniApplicationContext", "外观", bottom),
         lifeline(xs[2], 40, 230, 86, "MetricsBeanFactory", "装饰器", bottom),
         lifeline(xs[3], 40, 240, 86, "DefaultBeanFactory", "工厂", bottom),
         lifeline(xs[4], 40, 230, 86, "BeanDefinitionRegistry", "注册表", bottom),
         lifeline(xs[5], 40, 200, 86, "Scope", "单例 / 原型", bottom),
         lifeline(xs[6], 40, 220, 86, "ProxyFactory", "动态代理", bottom)]
    y = 180
    step = 55
    seq = [
        (xs[0], xs[1], "register(\"venueService\", VenueService.class, SINGLETON)", None),
        (xs[1], xs[4], "写入 BeanDefinition（只登记，不创建对象）", None),
        (xs[0], xs[1], "start()：state 由 NEW 变为 RUNNING", None),
        (xs[0], xs[1], "getBean(VenueOperations.class)", None),
        (xs[1], xs[2], "getBean(type)", None),
        (xs[2], xs[3], "delegate.getBean(type)（失败则记一次失败）", None),
        (xs[3], xs[4], "findByType(type)", None),
        (xs[4], xs[3], "唯一匹配；多个则抛 Multiple beans found", "7 5"),
        (xs[3], xs[5], "get(name, objectFactory)", None),
        (xs[5], xs[3], "单例已存在则直接返回；本次未命中", "7 5"),
        (xs[3], xs[3], "findSinglePublicConstructor → resolveArguments（逐参数递归 getOrCreate）", None),
        (xs[3], xs[4], "按参数类型查依赖 / @Qualifier 取指定名称", None),
        (xs[3], xs[3], "instantiate → 调用 @Init 方法", None),
        (xs[3], xs[6], "wrapIfNeeded(target)", None),
        (xs[6], xs[3], "返回代理；无 @Monitored 方法则返回原对象", "7 5"),
        (xs[3], xs[5], "单例缓存：target 与对外暴露的代理分开保存", None),
        (xs[3], xs[2], "返回 Bean（记一次成功）", "7 5"),
        (xs[2], xs[1], "原样返回", "7 5"),
        (xs[1], xs[0], "得到同一单例（二次请求直接命中缓存）", "7 5"),
    ]
    for i, (a, c, t, dash) in enumerate(seq, start=1):
        b.append(msg(y, a, c, t, dash=dash, idx=str(i)))
        y += step
    fy = y + 40
    b.append(f'<rect x="600" y="{fy}" width="1120" height="180" rx="10" fill="#F7F9FC" '
             f'stroke="#8A94A6" stroke-width="2" stroke-dasharray="8 6"/>')
    notes = ["异常分支（同一路径上的四类失败）",
             "构造环 → “Circular constructor dependency: a -&gt; b -&gt; a”，半成品不进入缓存",
             "无唯一 public 构造器 / 值类型参数 → 明确报错并指明 bean 名与构造器",
             "多候选依赖未写 @Qualifier → 消息列出全部候选名并提示 use @Qualifier",
             "以上异常均向上穿透装饰器，失败计数 +1，异常类型与消息不被改写"]
    for i, t in enumerate(notes):
        size = 17 if i == 0 else 16
        weight = "bold" if i == 0 else "normal"
        color = TEXT if i == 0 else MUTED
        b.append(f'<text x="625" y="{fy + 32 + i * 28}" font-family="{FONT}" font-size="{size}" '
                 f'font-weight="{weight}" fill="{color}">{t}</text>')
    return svg(W, H, "\n".join(b))


# ---------------------------------------------------------------- 图4 AOP 与借阅调用
def fig4():
    W, H = 1940, 1320
    bottom = 1200
    xs = [105, 295, 485, 675, 865, 1055, 1245, 1435, 1625, 1830]
    b = [lifeline(xs[0], 40, 175, 86, "调用方", "App", bottom),
         lifeline(xs[1], 40, 178, 86, "LibraryOperations", "JDK 动态代理", bottom,
                  fill=KEY_FILL, stroke=KEY_STROKE, name_size=15),
         lifeline(xs[2], 40, 178, 86, "LoggingInterceptor", "前置 / 后置", bottom, name_size=15),
         lifeline(xs[3], 40, 178, 86, "TimingInterceptor", "前置 / 后置", bottom, name_size=15),
         lifeline(xs[4], 40, 178, 86, "LibraryService", "目标对象", bottom, name_size=15),
         lifeline(xs[5], 40, 178, 86, "AbstractBorrowWorkflow", "模板方法", bottom, name_size=14),
         lifeline(xs[6], 40, 170, 86, "Book / BookStore", "状态对象", bottom, name_size=15),
         lifeline(xs[7], 40, 170, 86, "BorrowPolicyRouter", "策略选择", bottom, name_size=15),
         lifeline(xs[8], 40, 178, 86, "记录存储 / 事件发布", "Store · Publisher", bottom, name_size=15),
         lifeline(xs[9], 40, 170, 86, "监听器", "通知 / 审计", bottom, name_size=15)]
    y = 175
    step = 50
    seq = [
        (xs[0], xs[1], "borrow(\"U01\", \"STUDENT\", \"B-1\")", None),
        (xs[1], xs[2], "invoke(invocation)：仅 @Monitored 方法进入链", None),
        (xs[2], xs[2], "record(\"log-enter\")", None),
        (xs[2], xs[3], "proceed()", None),
        (xs[3], xs[3], "record(\"timer-start\")", None),
        (xs[3], xs[4], "proceed()：记 target 后调用目标", None),
        (xs[4], xs[5], "borrow(userId, userType, bookId)", None),
        (xs[5], xs[6], "require(bookId) → requireBorrowable()", None),
        (xs[5], xs[7], "choose(userType) → loanDays()", None),
        (xs[5], xs[6], "borrow()：AVAILABLE → BORROWED", None),
        (xs[5], xs[8], "save(record) → publish(event)", None),
        (xs[8], xs[9], "onBorrowSucceeded(event)：通知与审计各一次", None,
         {"lx": 1912, "anchor": "end"}),
        (xs[5], xs[4], "返回 BorrowRecord", "7 5"),
        (xs[3], xs[3], "record(\"timer-end\")：finally 中执行", None),
        (xs[2], xs[2], "record(\"log-exit\")：finally 中执行", None),
        (xs[1], xs[0], "返回 BorrowRecord / 抛出原异常", "7 5",
         {"lx": 470, "anchor": "end"}),
    ]
    for item in seq:
        a, c, t, dash = item[0], item[1], item[2], item[3]
        extra = item[4] if len(item) > 4 else {}
        b.append(msg(y, a, c, t, dash=dash, **extra))
        y += step
    fy = y + 40
    b.append(f'<rect x="380" y="{fy}" width="1500" height="150" rx="10" fill="#F7F9FC" '
             f'stroke="#8A94A6" stroke-width="2" stroke-dasharray="8 6"/>')
    notes = ["opt 状态拒绝分支（图书维修中、已借出重复借阅）",
             "requireBorrowable / borrow 抛 IllegalStateException → 不产生借阅记录，也不发布事件",
             "TimingInterceptor 与 LoggingInterceptor 的 finally 仍写入 timer-end 与 log-exit，轨迹保持五段结构",
             "异常穿过拦截器链回到调用方，类型与消息不被改写；访问统计只记一次失败"]
    for i, t in enumerate(notes):
        size = 17 if i == 0 else 16
        weight = "bold" if i == 0 else "normal"
        color = TEXT if i == 0 else MUTED
        b.append(f'<text x="405" y="{fy + 32 + i * 30}" font-family="{FONT}" font-size="{size}" '
                 f'font-weight="{weight}" fill="{color}">{t}</text>')
    return svg(W, H, "\n".join(b))


def main():
    figs = {"图1-模块结构与依赖方向": fig1(), "图2-框架核心结构模型": fig2(),
            "图3-Bean创建与依赖注入时序": fig3(), "图4-AOP代理与借阅调用时序": fig4()}
    for name, content in figs.items():
        (SRC / f"{name}.svg").write_text(content, encoding="utf-8")
        m = content.split('width="')[1].split('"')[0]
        n = content.split('height="')[1].split('"')[0]
        html = ("<!DOCTYPE html><html><head><meta charset='utf-8'>"
                "<style>html,body{margin:0;padding:0;background:#fff;}</style></head><body>"
                + content + "</body></html>\n")
        (SRC / f"{name}.html").write_text(html, encoding="utf-8")
        print(f"{name}: {m}x{n}")


if __name__ == "__main__":
    main()
