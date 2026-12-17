# -*- coding: utf-8 -*-
"""生成《MiniSpring项目设计文档.docx》。

数据来源：minispring-project 真实源码、docs/测试报告.md、docs/测试执行日志.txt。
个人信息一律使用占位符。
"""
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.style import WD_STYLE_TYPE
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

ROOT = Path(r"C:\Users\MEC\Desktop\软构项目\Software-Development-Project")
FIG = ROOT / "文档专区" / "图"
OUT = ROOT / "MiniSpring项目设计文档.docx"

CN_BODY, CN_HEAD, CN_KAI, EN = "宋体", "黑体", "楷体", "Times New Roman"
TEXT_WIDTH_CM = 16.0


# ----------------------------------------------------------------- 基础工具
def set_run_fonts(run, cn=CN_BODY, en=EN, size=12, bold=None, color=None):
    run.font.name = en
    run.font.size = Pt(size)
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:eastAsia"), cn)
    rfonts.set(qn("w:ascii"), en)
    rfonts.set(qn("w:hAnsi"), en)
    if bold is not None:
        run.font.bold = bold
    if color is not None:
        run.font.color.rgb = color


def style_fonts(style, cn, en, size, bold=None, color=RGBColor(0, 0, 0)):
    style.font.name = en
    style.font.size = Pt(size)
    if bold is not None:
        style.font.bold = bold
    style.font.color.rgb = color
    rpr = style.element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:eastAsia"), cn)
    rfonts.set(qn("w:ascii"), en)
    rfonts.set(qn("w:hAnsi"), en)


def add_field(paragraph, instr, placeholder="1"):
    run = paragraph.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    run._r.append(begin)
    run2 = paragraph.add_run()
    instr_el = OxmlElement("w:instrText")
    instr_el.set(qn("xml:space"), "preserve")
    instr_el.text = instr
    run2._r.append(instr_el)
    run3 = paragraph.add_run()
    sep = OxmlElement("w:fldChar")
    sep.set(qn("w:fldCharType"), "separate")
    run3._r.append(sep)
    run4 = paragraph.add_run(placeholder)
    set_run_fonts(run4, size=10.5)
    run5 = paragraph.add_run()
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run5._r.append(end)


class Doc:
    def __init__(self):
        self.d = Document()
        self._setup_page()
        self._setup_styles()

    # ---- 版式
    def _setup_page(self):
        sec = self.d.sections[0]
        sec.page_width, sec.page_height = Cm(21), Cm(29.7)
        sec.top_margin = sec.bottom_margin = Cm(2.5)
        sec.left_margin = sec.right_margin = Cm(2.5)
        sec.header_distance, sec.footer_distance = Cm(1.5), Cm(1.5)

    def _style(self, name):
        styles = self.d.styles
        try:
            return styles[name]
        except KeyError:
            return styles.add_style(name, WD_STYLE_TYPE.PARAGRAPH)

    def _setup_styles(self):
        st = self.d.styles
        normal = self._style("Normal")
        style_fonts(normal, CN_BODY, EN, 12)
        pf = normal.paragraph_format
        pf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        pf.line_spacing = 1.5
        pf.space_before = Pt(0)
        pf.space_after = Pt(0)
        pf.first_line_indent = Pt(24)

        title = self._style("Title")
        style_fonts(title, CN_HEAD, EN, 18, bold=True)
        title.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
        title.paragraph_format.space_before = Pt(0)
        title.paragraph_format.space_after = Pt(18)
        title.paragraph_format.first_line_indent = Pt(0)

        sub = self._style("Subtitle")
        style_fonts(sub, CN_KAI, EN, 12)
        sub.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
        sub.paragraph_format.space_after = Pt(12)
        sub.paragraph_format.first_line_indent = Pt(0)

        heads = {"Heading 1": (16, 14, 6), "Heading 2": (14, 11, 5), "Heading 3": (12, 9, 4)}
        for name, (size, before, after) in heads.items():
            s = self._style(name)
            style_fonts(s, CN_HEAD, EN, size, bold=True)
            s.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.LEFT
            s.paragraph_format.space_before = Pt(before)
            s.paragraph_format.space_after = Pt(after)
            s.paragraph_format.first_line_indent = Pt(0)
            s.paragraph_format.line_spacing = 1.5
            s.paragraph_format.keep_with_next = True

        cap = self._style("Caption")
        style_fonts(cap, CN_BODY, EN, 10.5)
        cap.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
        cap.paragraph_format.first_line_indent = Pt(0)
        cap.paragraph_format.line_spacing = 1.0

    # ---- 段落
    def h1(self, text):
        p = self.d.add_paragraph(style="Heading 1")
        r = p.add_run(text)
        set_run_fonts(r, CN_HEAD, EN, 16, bold=True)
        return p

    def h2(self, text):
        p = self.d.add_paragraph(style="Heading 2")
        r = p.add_run(text)
        set_run_fonts(r, CN_HEAD, EN, 14, bold=True)
        return p

    def h3(self, text):
        p = self.d.add_paragraph(style="Heading 3")
        r = p.add_run(text)
        set_run_fonts(r, CN_HEAD, EN, 12, bold=True)
        return p

    def p(self, text, indent=True, align=None, space_after=0):
        para = self.d.add_paragraph()
        para.paragraph_format.first_line_indent = Pt(24) if indent else Pt(0)
        if align is not None:
            para.paragraph_format.alignment = align
        para.paragraph_format.space_after = Pt(space_after)
        r = para.add_run(text)
        set_run_fonts(r, CN_BODY, EN, 12)
        return para

    def bullets(self, items):
        for it in items:
            para = self.d.add_paragraph(style="List Bullet")
            para.paragraph_format.first_line_indent = Pt(0)
            para.paragraph_format.left_indent = Pt(24)
            para.paragraph_format.line_spacing = 1.5
            para.paragraph_format.space_after = Pt(0)
            r = para.add_run(it)
            set_run_fonts(r, CN_BODY, EN, 12)

    def code(self, lines):
        for ln in lines:
            para = self.d.add_paragraph()
            para.paragraph_format.first_line_indent = Pt(0)
            para.paragraph_format.left_indent = Pt(21)
            para.paragraph_format.line_spacing = 1.0
            para.paragraph_format.space_after = Pt(0)
            r = para.add_run(ln)
            r.font.name = "Consolas"
            r.font.size = Pt(9.5)
            rpr = r._element.get_or_add_rPr()
            rfonts = OxmlElement("w:rFonts")
            rfonts.set(qn("w:ascii"), "Consolas")
            rfonts.set(qn("w:hAnsi"), "Consolas")
            rfonts.set(qn("w:eastAsia"), CN_BODY)
            rpr.append(rfonts)

    def caption(self, text, above=False):
        para = self.d.add_paragraph(style="Caption")
        para.paragraph_format.space_before = Pt(4)
        para.paragraph_format.space_after = Pt(4 if above else 8)
        para.paragraph_format.keep_with_next = above
        r = para.add_run(text)
        set_run_fonts(r, CN_BODY, EN, 10.5)
        return para

    def figure(self, filename, caption, width_cm=15.5):
        path = FIG / filename
        para = self.d.add_paragraph()
        para.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
        para.paragraph_format.first_line_indent = Pt(0)
        para.paragraph_format.space_before = Pt(6)
        para.paragraph_format.space_after = Pt(2)
        para.paragraph_format.keep_with_next = True
        para.paragraph_format.line_spacing = 1.0
        para.add_run().add_picture(str(path), width=Cm(width_cm))
        self.caption(caption)

    def table(self, headers, rows, caption, widths, aligns=None, font_pt=10.5):
        self.caption(caption, above=True)
        table = self.d.add_table(rows=1, cols=len(headers))
        table.style = "Table Grid"
        table.alignment = WD_TABLE_ALIGNMENT.CENTER
        table.autofit = False
        aligns = aligns or (["center"] + ["left"] * (len(headers) - 1))

        def fill(cell, text, header=False, align="left"):
            cell.text = ""
            para = cell.paragraphs[0]
            para.paragraph_format.first_line_indent = Pt(0)
            para.paragraph_format.left_indent = Pt(0)
            para.paragraph_format.space_before = Pt(2)
            para.paragraph_format.space_after = Pt(2)
            para.paragraph_format.line_spacing = 1.0
            para.paragraph_format.alignment = {
                "center": WD_ALIGN_PARAGRAPH.CENTER,
                "left": WD_ALIGN_PARAGRAPH.LEFT,
                "right": WD_ALIGN_PARAGRAPH.RIGHT,
            }[align]
            run = para.add_run(text)
            set_run_fonts(run, CN_BODY, EN, font_pt, bold=header)

        hdr = table.rows[0]
        for i, h in enumerate(headers):
            fill(hdr.cells[i], h, header=True, align="center")
            shade = OxmlElement("w:shd")
            shade.set(qn("w:fill"), "F2F2F2")
            hdr.cells[i]._tc.get_or_add_tcPr().append(shade)
        trpr = hdr._tr.get_or_add_trPr()
        el = OxmlElement("w:tblHeader")
        el.set(qn("w:val"), "true")
        trpr.append(el)
        el2 = OxmlElement("w:cantSplit")
        trpr.append(el2)

        for row_data in rows:
            row = table.add_row()
            trpr = row._tr.get_or_add_trPr()
            trpr.append(OxmlElement("w:cantSplit"))
            for i, val in enumerate(row_data):
                fill(row.cells[i], str(val), align=aligns[i])

        for row in table.rows:
            for i, w in enumerate(widths):
                row.cells[i].width = Cm(w)
        return table


# ----------------------------------------------------------------- 封面与目录
def build_cover(d: Doc):
    para = d.d.add_paragraph()
    para.paragraph_format.first_line_indent = Pt(0)
    para.paragraph_format.space_before = Pt(90)
    para.paragraph_format.space_after = Pt(6)
    para.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = para.add_run("武汉大学计算机学院")
    set_run_fonts(r, CN_HEAD, EN, 16, bold=False)

    title = d.d.add_paragraph(style="Title")
    title.paragraph_format.space_before = Pt(18)
    r = title.add_run("软件开发框架与设计模式实践")
    set_run_fonts(r, CN_HEAD, EN, 18, bold=True)
    title2 = d.d.add_paragraph(style="Title")
    title2.paragraph_format.space_before = Pt(0)
    r = title2.add_run("综合大作业设计文档")
    set_run_fonts(r, CN_HEAD, EN, 18, bold=True)

    sub = d.d.add_paragraph(style="Subtitle")
    sub.paragraph_format.space_before = Pt(10)
    r = sub.add_run("MiniSpring：轻量 IoC/AOP 框架与场地登记、图书借阅两个演示应用")
    set_run_fonts(r, CN_KAI, EN, 12)
    sub2 = d.d.add_paragraph(style="Subtitle")
    r = sub2.add_run("（文档版本 1.0　代码基线：minispring-project）")
    set_run_fonts(r, CN_KAI, EN, 10.5)

    rows = [
        ("项目名称", "MiniSpring 轻量框架与演示应用"),
        ("团队名称", "【团队名称】"),
        ("课程名称", "软件开发框架与设计模式实践"),
        ("专业与班级", "【专业 / 班级】"),
        ("指导教师", "【指导教师】"),
        ("小组成员", "【成员一：姓名，学号】　分工：【】　贡献率：【】%"),
        ("", "【成员二：姓名，学号】　分工：【】　贡献率：【】%"),
        ("", "【成员三：姓名，学号】　分工：【】　贡献率：【】%"),
        ("完成日期", "【年 / 月 / 日】"),
    ]
    table = d.d.add_table(rows=0, cols=2)
    table.autofit = False
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    for key, val in rows:
        row = table.add_row()
        for i, text in enumerate((key, val)):
            cell = row.cells[i]
            cell.text = ""
            para = cell.paragraphs[0]
            para.paragraph_format.first_line_indent = Pt(0)
            para.paragraph_format.space_before = Pt(6)
            para.paragraph_format.space_after = Pt(6)
            para.paragraph_format.line_spacing = 1.0
            para.paragraph_format.alignment = (
                WD_ALIGN_PARAGRAPH.RIGHT if i == 0 else WD_ALIGN_PARAGRAPH.LEFT
            )
            r = para.add_run(text)
            set_run_fonts(r, CN_BODY, EN, 12)
    for row in table.rows:
        row.cells[0].width = Cm(3.4)
        row.cells[1].width = Cm(11.6)


def build_toc(d: Doc):
    para = d.d.add_paragraph()
    para.paragraph_format.first_line_indent = Pt(0)
    para.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
    para.paragraph_format.space_before = Pt(0)
    para.paragraph_format.space_after = Pt(12)
    r = para.add_run("目　录")
    set_run_fonts(r, CN_HEAD, EN, 16, bold=True)

    p = d.d.add_paragraph()
    p.paragraph_format.first_line_indent = Pt(0)
    p.paragraph_format.line_spacing = 1.0
    add_field(p, r'TOC \o "1-2" \h \z \u', "打开文档后按 F9 或“更新目录”生成页码")
    for r in p.runs:
        set_run_fonts(r, CN_BODY, EN, 12)


# ----------------------------------------------------------------- 正文
def build_body(d: Doc):
    # ============ 1
    d.h1("1　项目目标与边界")
    d.p("MiniSpring 的目标不是复制 Spring 的功能清单，而是在不引入任何第三方容器、代理库或字节码库的前提下，"
        "用 JDK 标准库实现一套可运行的 IoC 容器与方法级 AOP，并证明它足以装配两个真实业务演示。"
        "任务书第七节把验收拆成 T01—T18 十八条可观察行为，本项目的实现与测试都以这十八条为对齐点："
        "凡是任务书能观察到的行为，都要求有对应的自动化用例；凡是测试没有覆盖的行为，文档中不写成“已支持”。")
    d.p("工程按 Maven 多模块组织，分为 minispring-core（容器与 AOP）、demo-venue（场地登记）、"
        "demo-library（图书借阅）和 minispring-tests（JUnit 5 测试）四个模块，"
        "父 POM 统一锁定编译级别 JDK 21、JUnit 5.10.2 与插件版本。核心代码 18 个源文件，"
        "没有任何运行时第三方依赖，因此两个演示能否跑通，只取决于框架本身是否正确。")

    d.h2("1.1　项目定位与判定标准")
    d.p("判定标准分三层。框架行为层看容器是否按定义创建对象、是否守住了作用域与生命周期语义、"
        "是否在代理之后仍能按接口取到 Bean；业务行为层看两个演示的规则与失败路径是否与需求一致；"
        "工程质量层看一条命令能否重复构建、测试是否稳定、文档中的每个数字能否追溯到原始日志。"
        "这三层对应不同的失败代价：框架错误会导致所有演示同时失效，业务错误只影响单个演示，"
        "而文档与代码不一致会让评审无法判断前者是否存在，所以三者都要有证据。")

    d.h2("1.2　技术边界与禁止依赖")
    d.p("边界是设计的一部分。本项目明确不做以下事情，并在代码结构上保证不会“顺手”做：")
    d.bullets([
        "运行时只用 JDK 标准库：反射（java.lang.reflect）、动态代理（java.lang.reflect.Proxy）、集合与基础并发类。"
        "不引入 Spring、Guice、CGLIB、ByteBuddy、AspectJ 等容器或字节码库。",
        "编译目标 JDK 21（父 POM 的 maven.compiler.release=21），构建使用 Maven 3.9，测试使用 JUnit 5.10.2。"
        "不引入 Mockito 等模拟框架，测试替身全部写成独立的测试 Bean，避免“模拟对象的行为”替代“真实实现的行为”。",
        "容器只做构造器注入，必须显式 register；字段注入、setter 注入、注解扫描、懒加载均未实现。",
        "两个演示不接数据库、不发真实邮件与短信，仓库、通知发送器与短信客户端都是进程内的内存实现。",
    ])

    d.h2("1.3　实际完成情况")
    d.p("在 JDK 25 运行、编译目标 21 的环境下执行 mvn -B clean verify，五个模块全部 SUCCESS，"
        "78 个用例 0 失败 0 错误 0 跳过，总耗时约 15 秒。表1 按任务书要求逐项列出实现状态与可核验的证据。")
    d.table(
        ["任务书要求", "状态", "可核验的证据"],
        [
            ("Bean 定义注册与按名/按类型查找", "完成", "RegistrationAndLookupTest，8 个用例"),
            ("单例与原型作用域", "完成", "ScopeAndLifecycleTest，构造与初始化次数可数"),
            ("构造器注入与 @Qualifier 消歧", "完成", "ConstructorInjectionTest、QualifierResolutionTest，共 9 个用例"),
            ("循环构造依赖检测", "完成", "CircularDependencyTest，消息含 a -> b -> a 路径"),
            ("@Init / @Destroy 与销毁顺序", "完成", "ScopeAndLifecycleTest，逆序销毁、失败不中断"),
            ("AOP 代理与拦截器链", "完成", "AopProxyTest，8 个用例含异常路径"),
            ("Bean 访问统计", "完成", "MetricsDecoratorTest，快照 (3, 2, 1)"),
            ("场地登记演示", "完成", "VenueIntegrationTest，5 个用例；VenueDemo 输出正常"),
            ("图书借阅演示", "完成", "4 个测试类共 22 个用例；LibraryDemo 与 LibraryFailureDemo 输出正常"),
            ("异常与失败路径", "完成", "9 组异常场景，消息逐条断言"),
            ("自动化测试与测试文档", "完成", "14 个测试类、78 个用例、3 份测试文档"),
            ("可选扩展（注解扫描、命令模式改造）", "未实现", "第 1.2 节与第 3.4 节说明取舍"),
        ],
        "表1　任务书要求与完成情况对照",
        widths=[5.6, 2.0, 8.4],
        aligns=["left", "center", "left"],
    )

    d.h2("1.4　已知限制")
    d.bullets([
        "只验证单线程语义。访问统计用 synchronized 保护计数，但没有并发用例，因此“并发正确”不作为结论。",
        "只支持构造器注入与两种作用域；不支持字段注入、setter 注入、懒加载与自定义作用域。",
        "没有接入覆盖率工具，本文不提供行覆盖率或分支覆盖率数字，只提供用例与需求的映射关系。",
        "调用轨迹中记录的类名是接口全名而非实现类全名，这是“按接口方法决定是否增强”的设计结果，不是缺陷。",
        "通知、仓库、短信客户端都是内存实现，不涉及网络、凭据与重试，因此不能作为生产可用性证据。",
        "minispring-tests 为做集成测试而依赖两个 demo 模块（test 作用域），这是测试模块的依赖，不影响 core 的边界。",
    ])

    # ============ 2
    d.h1("2　系统结构与四张核心图")
    d.p("四张图分别回答四个问题：模块怎么分、框架内部怎么组织、一个 Bean 怎么被造出来、"
        "一次带增强的业务调用怎么走。图中的类名、方法名与异常消息都取自当前源码，"
        "与第 7 章的测试编号一一对应，便于评审对照。")

    d.h2("2.1　模块划分与依赖方向")
    d.p("四个模块的依赖是单向的：两个 demo 依赖 core，测试模块依赖三者，core 不依赖任何 demo。"
        "这条约束由编译期保证：如果 core 中出现 demo 的包名，构建会直接失败。"
        "测试模块对 demo 的依赖声明为 test 作用域，打包时不会进入运行期，"
        "因此最终交付的源代码包中，业务模块与框架模块的依赖关系仍然干净。")
    d.figure("图1-模块结构与依赖方向.png", "图1　模块结构与依赖方向")

    d.h2("2.2　框架核心结构模型")
    d.p("框架内部按“谁负责什么”分成五个层次。MiniApplicationContext 是外观，只暴露注册、启动、取 Bean、"
        "取统计、关闭五个动作，并守住 NEW→RUNNING→CLOSED 的状态机；BeanFactory 接口把“取 Bean”抽象出来，"
        "MetricsBeanFactory 与 DefaultBeanFactory 都实现它，因此统计能力可以在不改工厂的前提下叠加；"
        "BeanDefinitionRegistry 只保存定义，不碰实例；Scope 决定“直接返回缓存还是新建”；"
        "ProxyFactory 决定“要不要包一层代理”。")
    d.p("这样切分的判据是可测性：如果统计写在工厂里，MetricsDecoratorTest 中“只替换统计层”的用例就无法成立；"
        "如果注册表兼管实例，RegistrationAndLookupTest 里“注册后不构造任何对象”的断言就会失败。"
        "换句话说，职责边界不是审美问题，而是能否用断言把行为钉死的问题。")
    d.figure("图2-框架核心结构模型.png", "图2　框架核心结构模型")

    d.h2("2.3　Bean 的创建与依赖注入时序")
    d.p("一次成功的创建分为四段。第一段是查找：外观把请求交给装饰器，装饰器转给工厂，工厂向注册表按类型检索，"
        "没有匹配就报 Bean not found for type，多于一个就报 Multiple beans found 并列出全部候选名。"
        "第二段是构造：工厂向作用域要实例，作用域未命中时回调 create，先找唯一的 public 构造器，"
        "再逐个参数解析依赖，遇到 @Qualifier 就按名称取，否则按类型找唯一候选，找不到或多于一个都立即报错。"
        "第三段是增强：目标对象构造完成并执行 @Init 之后，才交给 ProxyFactory 判断是否需要代理。"
        "第四段是登记：单例的目标对象进入 singletonTargets 并压入销毁栈，而返回给调用方的是代理。")
    d.p("图的底部给出了同一路径上的四类失败：构造环、构造器不唯一、值类型参数、多候选未消歧。"
        "它们的共同点是都在缓存之前中断，因此不会留下“半成品单例”，这一点由 CircularDependencyTest 中"
        "“二次请求消息一致、失败对象构造两次”的断言间接证明。")
    d.figure("图3-Bean创建与依赖注入时序.png", "图3　Bean 创建与依赖注入时序")

    d.h2("2.4　AOP 与一次借阅调用时序")
    d.p("调用方拿到的是代理，不是 LibraryService 本身。代理在收到 borrow 调用时查目标方法是否标注 @Monitored，"
        "是则构造一次性的 ReflectiveMethodInvocation，按 Logging、Timing 的顺序推进；"
        "每个拦截器都在调用 proceed 之前记录阶段，在返回或抛出之后记录收尾阶段，因此正常路径的轨迹固定为"
        "log-enter、timer-start、target、timer-end、log-exit 五段。")
    d.p("异常路径是这张图的关键。借阅被状态拒绝时，工作流在 requireBorrowable 处抛出 IllegalStateException，"
        "此时既不会写借阅记录也不会发布事件；但两个拦截器的 finally 仍会写入 timer-end 与 log-exit，"
        "所以轨迹依然是五段结构，只是中间的业务动作没有发生。AopProxyTest 用 boom 异常验证了这一点，"
        "异常类型与消息在穿过代理后保持不变。")
    d.figure("图4-AOP代理与借阅调用时序.png", "图4　AOP 代理与借阅调用时序")

    # ============ 3
    d.h1("3　四模型说明")
    d.p("四模型是四种可检查的视角，而不是四段形容词：问题模型说明要解决什么，计算模型给出输入到输出的规则，"
        "执行模型给出时序与失败处理，结构模型给出模块边界与依赖方向。下文每个模型都指向具体类与具体用例，"
        "避免出现“设计了”“实现了”这类无法核对的表述。")

    d.h2("3.1　问题模型")
    d.p("框架层要解决四个问题。其一是对象图装配：谁创建对象、按什么顺序创建、构造参数从哪来，"
        "对应工厂与注册表；其二是横切关注点：日志与耗时不应写进业务方法，对应代理与拦截器链；"
        "其三是可观测性：需要知道一共取了多少次 Bean、成功与失败各几次，对应装饰器与统计快照；"
        "其四是生命周期：初始化与销毁要有着落，销毁过程中某个对象失败不能导致其余对象漏销毁，对应 @Init/@Destroy 与 close 的聚合异常。")
    d.p("业务层要解决四个问题。借期随用户类型变化，对应策略与路由；图书在借或维修时不能借，对应状态对象；"
        "借阅步骤固定但成功后的动作可能增加，对应模板方法与钩子；第三方短信接口的语义与内部接口不一致，对应适配器。"
        "八个问题各自只有一个落点，第 7 章的测试按落点组织用例，因此任何一个落点被改坏，都会有对应用例失败。")

    d.h2("3.2　计算模型")
    d.p("计算模型把规则写成可判定的输入输出：给定输入与当前状态，输出是确定的结果或确定的异常。"
        "本项目有两处规则足够复杂，值得单独成表：按类型取 Bean 的判定，以及借阅天数与状态迁移。")

    d.h3("3.2.1　计算规则一：按类型取 Bean")
    d.table(
        ["输入条件", "输出或异常"],
        [
            ("注册表中无该类型", "MiniSpringException：Bean not found for type: <类型名>"),
            ("恰好一个匹配，且未被代理", "返回该实例；单例命中缓存时不重复构造"),
            ("恰好一个匹配，已被代理，按接口请求", "返回代理对象，接口方法按 @Monitored 决定是否进链"),
            ("恰好一个匹配，已被代理，按实现类请求", "异常提示 is proxied，要求改按接口请求"),
            ("两个及以上匹配", "异常 Multiple beans found，列出全部 Bean 名称"),
            ("容器状态不是 RUNNING", "异常 Cannot getBean while container is <状态>"),
            ("容器已关闭", "异常 Container is closed; cannot getBean"),
        ],
        "表2　计算模型一：按类型取 Bean 的判定规则",
        widths=[6.2, 9.8],
        aligns=["left", "left"],
    )
    d.p("最后两条是刻意保留的限制：代理只实现接口，因此按实现类取必然失败，与其返回一个类型不符的对象，"
        "不如明确报错并给出改法。AopProxyTest 中断言了这条消息，演示程序也一律按接口取 Bean。")

    d.h3("3.2.2　计算规则二：借阅天数与状态迁移")
    d.table(
        ["用户类型", "图书当前状态", "结果"],
        [
            ("STUDENT", "AVAILABLE", "借期 14 天；状态转为 BORROWED；写 1 条记录；发布 1 个事件"),
            ("TEACHER", "AVAILABLE", "借期 30 天；其余同上"),
            ("任意", "BORROWED", "拒绝：图书已借出，无法重复借阅；状态与记录数不变"),
            ("任意", "MAINTENANCE", "拒绝：图书维修中，无法借阅；状态与记录数不变"),
            ("未知类型", "AVAILABLE", "拒绝：未知用户类型: <类型>（IllegalArgumentException）"),
            ("归还：任意", "BORROWED", "状态转回 AVAILABLE"),
            ("归还：任意", "AVAILABLE", "拒绝：图书尚未借出，无法归还"),
        ],
        "表3　计算模型二：借阅与归还的判定规则",
        widths=[2.8, 3.2, 10.0],
        aligns=["center", "center", "left"],
    )
    d.p("这张表就是 LibraryBorrowRulesTest 的断言清单：9 个用例逐条核对了 14 天与 30 天两个数值、"
        "四类拒绝之后状态与记录数不变、以及未知用户类型的异常消息。规则与用例一一对应，"
        "改动任何一条分支都会让对应断言失败。")

    d.h2("3.3　执行模型")
    d.p("执行模型关心“顺序”和“失败怎么传播”，共有四条路径。启动装配：构造容器（内部创建注册表、工厂、装饰器），"
        "逐条 register（仅 NEW 状态允许），调用 start 进入 RUNNING。单次取 Bean：装饰器记账、工厂查定义、"
        "作用域决定取缓存还是创建、构造器递归注入、执行 @Init、按需代理、单例登记。增强调用：代理按链推进，"
        "业务在一个调用栈内完成取书、校验、定借期、迁移、记录、发布事件六件事，返回时逐层收尾。"
        "关闭：close 幂等，按创建逆序执行 @Destroy，单个失败记录后继续，最后汇总抛出聚合异常并附带 suppressed。")
    d.p("四条路径的失败语义不同，需要分别定义。启动阶段的失败是“配置错误”，必须在第一次 getBean 之前暴露；"
        "取 Bean 阶段的失败是“定义或依赖错误”，不能污染已经创建好的单例；调用阶段的失败是“业务拒绝或目标异常”，"
        "必须原样传给调用方且不留脏数据；关闭阶段的失败是“清理不完整”，必须报告但不得中断其余对象的清理。"
        "这四条语义分别对应第 7 章的 DefinitionValidationTest、CircularDependencyTest、LibraryFailureDemo 与 ScopeAndLifecycleTest。")

    d.h2("3.4　结构模型")
    d.p("结构上对外只暴露少量类型：MiniApplicationContext、四个注解、BeanFactory 与 Scope 两个接口、"
        "MethodInterceptor 与 MethodInvocation 两个 AOP 接口；实现类都留在各自包内。"
        "依赖方向单向：demo 依赖 core，tests 依赖三者，core 不反向依赖。"
        "这样的结构使两个演示可以只通过接口取 Bean，也让测试可以在不触碰生产代码的前提下替换任意协作者。")
    d.p("扩展点有四处：AbstractBorrowWorkflow#afterBorrow 允许在借阅成功后追加动作（StandardBorrowWorkflow 用它记录已办清单）；"
        "Scope 允许新增作用域；MethodInterceptor 允许新增拦截器；NoticeSender 允许替换通知渠道。"
        "四处的共同点是“调用方只依赖接口”，因此新增实现不需要修改既有类。")
    d.p("至于为什么不做注解扫描：扫描需要类路径枚举，要么引入第三方库，要么自己写目录遍历，"
        "两种做法都会把“装配关系”从代码里挪到运行期的字符串匹配上，测试也更难精确控制容器内容。"
        "本项目选择显式 register，把装配关系写在演示入口的十行代码里。若将来要加扫描，"
        "只需在注册表之上加一层“扫描器调用 register”，工厂、作用域与代理都不需要改动，结构上已经留出这个位置。")

    d.h2("3.5　模型与测试的对应关系")
    d.table(
        ["模型要素", "对应测试类", "观察到的事实"],
        [
            ("计算规则一（取 Bean）", "RegistrationAndLookupTest、AopProxyTest", "同名同引用；多候选报错；代理后拒绝按实现类取"),
            ("计算规则二（借还）", "LibraryBorrowRulesTest", "14/30 天；拒绝后状态与记录数不变"),
            ("执行模型·启动", "ScopeAndLifecycleTest", "register 后构造事件为 0，start 后才允许取 Bean"),
            ("执行模型·销毁", "ScopeAndLifecycleTest", "逆序销毁；重复 close 不重复回调；失败不中断"),
            ("执行模型·调用", "AopProxyTest、LibraryEventTest", "五段轨迹；异常路径仍记录 timer-end 与 log-exit"),
            ("结构模型·扩展点", "SmsAdapterTest、LibraryContainerIntegrationTest", "换通知实现不改业务代码；轨迹与记录数一致"),
            ("问题模型·可观测性", "MetricsDecoratorTest", "2 成功 1 失败后快照为 (3, 2, 1)"),
            ("问题模型·横切", "AopProxyTest", "未标注 @Monitored 的方法轨迹为空"),
        ],
        "表4　四模型与测试用例的对应关系",
        widths=[4.4, 5.4, 6.2],
        aligns=["left", "left", "left"],
    )

    # ============ 4
    d.h1("4　设计模式应用（十一处）")
    d.p("本章列出十一处模式应用，框架层六处、业务层五处。每处按“问题—类与方法—这样设计的原因—替代方案”四项说明，"
        "第 4.4 节给出矩阵汇总。判断标准不是“类名像某个模式”，而是“去掉这个模式后，代码会不会出现具体的坏味道”："
        "例如去掉 Scope 后工厂需要 if 分支并重新测试全部路径，去掉适配器后业务类会依赖第三方类型。")

    d.h2("4.1　框架层的六处")
    d.h3("4.1.1　工厂：DefaultBeanFactory 的创建职责")
    d.p("问题是“把类变成可用对象”的过程包含找构造器、解析参数、回调初始化、决定是否代理等步骤，"
        "调用方不应该知道这些。DefaultBeanFactory 用 getOrCreate、create、findSinglePublicConstructor、"
        "resolveArguments、instantiate 五个方法把过程拆开，注册表只提供定义，不参与创建。"
        "这样新增一个 Bean 只需多一行 register，工厂代码不动。"
        "替代方案是在容器里写 if-else 手工 new 出固定几个对象，代价是无法支持任意类型与递归依赖，"
        "也无法在测试里临时替换某个协作者。")

    d.h3("4.1.2　策略：Scope 封装取与建的差异")
    d.p("两种作用域的差别只在“缓存与否”，其余流程完全相同。把差异收进 Scope 接口的 get(name, Supplier) 之后，"
        "工厂只需要判断该交给哪个 Scope，不需要知道缓存细节；新增作用域只需新增实现类。"
        "替代方案是在工厂里写 if (scope == SINGLETON) 之类的分支，代价是每加一种作用域都要改工厂，"
        "并重新验证所有与创建相关的用例。")

    d.h3("4.1.3　外观：MiniApplicationContext 收口入口")
    d.p("注册表、工厂、装饰器、代理记录器是四个内部对象，如果直接暴露给业务，演示代码就会依赖框架内部结构，"
        "状态错误的检查也会散落各处。外观把入口收成五个动作，并用私有的三态状态机把“何时允许注册、"
        "何时允许取 Bean、关闭后还能不能取”写死在一处，错误消息也统一为"
        "Cannot <操作> while container is <状态>; expected <状态>。"
        "替代方案是让演示自己 new 工厂，代价是每个演示都要重复状态检查，且测试无法通过统一入口观察状态误用。")

    d.h3("4.1.4　代理：ProxyFactory 生成接口代理")
    d.p("日志与耗时是横切关注点，写进 reserve 或 borrow 会污染业务方法，也会让业务测试被迫观察日志。"
        "ProxyFactory#wrapIfNeeded 在运行期用 JDK 动态代理生成实现同一批接口的新对象，"
        "只有存在 @Monitored 方法时才包装，且只对标注了该注解的方法进链，其余方法直接转发。"
        "替代方案有两个：为每个业务类手写装饰器，代价是包装类数量随业务线性增长；"
        "使用 CGLIB 子类代理，代价是引入第三方库，且对 final 类无效。")

    d.h3("4.1.5　责任链：MethodInterceptor 与 proceed")
    d.p("拦截器需要在目标调用前后各做一件事，并且顺序可配置。MethodInterceptor 只声明 invoke(invocation)，"
        "由 ReflectiveMethodInvocation 用 currentIndex 推进，proceed 时若还有拦截器就交给下一个，"
        "否则反射调用目标并保证只调用一次（重复调用会抛异常）。"
        "替代方案是在代理的 InvocationHandler 里顺序调用两个方法，代价是无法在中途改变顺序，"
        "也没有“目标只执行一次”的结构性保证。")

    d.h3("4.1.6　装饰器：MetricsBeanFactory 叠加统计")
    d.p("统计是“在原有取 Bean 行为之外增加行为”，接口不变，因此适合装饰器。"
        "MetricsBeanFactory 实现 BeanFactory 并持有 delegate，成功计数、失败计数后原样抛出异常，"
        "使统计不影响调用方看到的异常类型与消息。"
        "替代方案是在 DefaultBeanFactory 内加计数字段，代价是工厂职责变重，"
        "并且测试无法只替换统计层来验证“统计失败不影响取 Bean 语义”。")

    d.h2("4.2　业务层的五处")
    d.h3("4.2.1　策略：BorrowPolicy 与 BorrowPolicyRouter")
    d.p("借期由用户类型决定，学生 14 天、教师 30 天。BorrowPolicy 只声明 loanDays()，"
        "StudentPolicy 与 TeacherPolicy 各给一个数值，BorrowPolicyRouter#choose 负责把字符串类型映射到策略，"
        "未知类型抛 IllegalArgumentException。工作流只依赖 BorrowPolicy，不依赖具体用户类型。"
        "替代方案是在工作流里 if (STUDENT) days = 14 else if (TEACHER) days = 30，"
        "代价是每加一类用户都要改工作流并重测整条借阅路径。")

    d.h3("4.2.2　状态：Book 与 BookState")
    d.p("借与还的合法性取决于图书当前状态。BookState 声明 requireBorrowable、borrow、returnBook 三个动作，"
        "AvailableState、BorrowedState、MaintenanceState 各自实现允许或拒绝，并在允许时通过 Book#changeState 迁移。"
        "Book 只做转发，不写判断，因此新增状态只需新增一个类。拒绝消息集中在状态类中，"
        "测试可以直接断言“图书维修中，无法借阅”这类文本。"
        "替代方案是 Book 里放 status 字段加 switch，代价是判断散落在多个方法里，新增状态要改多处。")

    d.h3("4.2.3　模板方法：AbstractBorrowWorkflow")
    d.p("借阅的五个步骤顺序固定：取书、校验可借、定借期、迁移状态、写记录、发事件；顺序一旦被某个子类调换，"
        "就会出现“先记录后校验”的脏数据。因此 borrow 声明为 final，只把“成功之后还可以做什么”"
        "通过 afterBorrow 钩子开放，StandardBorrowWorkflow 用它追加已办清单，不影响主流程。"
        "替代方案是普通方法加注释约定“不要改顺序”，代价是约束只存在于文档里；"
        "或者把整个流程复制到每个子类，代价是重复代码与不一致的失败处理。")

    d.h3("4.2.4　观察者：BorrowEventPublisher")
    d.p("借阅成功之后要做两件事：给用户发通知、写审计记录，将来可能再加积分。"
        "BorrowEventPublisher 只持有 BorrowSucceededListener 列表，publish 时按注册顺序回调；"
        "NoticeListener 依赖 NoticeSender 接口，AuditListener 自己维护审计列表，两者互不感知。"
        "事件对象携带 userId、userType、bookId、loanDays，监听器不需要回查仓库。"
        "替代方案是在工作流里直接 new NoticeListener 并调用，代价是工作流依赖具体通知实现，"
        "新增动作必须修改工作流。")

    d.h3("4.2.5　适配器：SmsNoticeAdapter")
    d.p("第三方短信客户端 LegacySmsClient 是 final 类，方法签名是 pushText(String, String): boolean，"
        "以布尔值表示失败；而内部 NoticeSender 的约定是 send(recipient, message) 失败即抛异常。"
        "适配器在两者之间做语义转换：调用 pushText，返回 false 时抛 IllegalStateException"
        "（短信通知发送失败:<收件人>）。这样业务代码只认识 NoticeSender，"
        "LibraryDemo 在邮件与短信两种装配下运行同一套业务逻辑，业务类零改动。"
        "替代方案是让业务直接依赖 LegacySmsClient，代价是业务被第三方类型绑死，"
        "换渠道要改业务，也无法在测试里用内存实现替换。")

    d.h2("4.3　六组容易混淆的地方")
    d.p("评审常问“这算不算某个模式”，以下六点在本项目中是有明确答案的，也写在这里避免误读。")
    d.bullets([
        "容器单例不等于 GoF 单例：SingletonScope 是“每个容器一份”，容器本身可以有多个实例，也不提供全局访问点。",
        "原型作用域不等于 GoF 原型：没有 clone，每次创建都走同一套构造与注入流程。",
        "枚举加 switch 不构成状态模式：本项目的判断与迁移在三个 BookState 实现里，Book 只转发，新增状态新增类而不改 Book。",
        "没有可变扩展点的固定流程不构成模板方法：本项目的 final borrow 加 afterBorrow 钩子才是模板方法，"
        "仅仅“一个方法里调用几个对象”不算。",
        "顺序调用两个方法不等于责任链：责任链要求每个处理者都持有“继续调用”的能力，本项目由 proceed 与 currentIndex 提供。",
        "装饰器与代理都会“包一层”，区别在意图：装饰器增加职责且接口不变（统计），代理控制访问并为增强提供统一入口（AOP）；"
        "本项目中两者并存，互不替代。",
    ])

    d.h2("4.4　十一处模式应用矩阵")
    d.table(
        ["编号", "模式与位置", "问题", "主要类与接口", "关键方法", "替代方案"],
        [
            ("1", "工厂（框架）", "对象创建步骤多且需统一", "DefaultBeanFactory、BeanDefinitionRegistry",
             "create / findSinglePublicConstructor / instantiate", "容器内手工 new 固定对象"),
            ("2", "策略（框架）", "取 Bean 的缓存策略不同", "Scope、SingletonScope、PrototypeScope",
             "get(name, Supplier) / clear", "工厂内 if 分支判断作用域"),
            ("3", "外观（框架）", "内部对象多、状态需统一守卫", "MiniApplicationContext",
             "register / start / getBean / close", "演示直接使用工厂与注册表"),
            ("4", "代理（框架）", "横切逻辑不应写进业务方法", "ProxyFactory、InvocationHandler",
             "wrapIfNeeded / findTargetMethod", "手写包装类或引入 CGLIB"),
            ("5", "责任链（框架）", "多个前后置动作需可配置顺序", "MethodInterceptor、ReflectiveMethodInvocation",
             "invoke / proceed", "在 handler 里顺序调用固定两个方法"),
            ("6", "装饰器（框架）", "统计需在不改工厂的前提下叠加", "MetricsBeanFactory、BeanAccessStats",
             "getBean / getBeanAccessStats", "在工厂内部维护计数字段"),
            ("7", "策略（业务）", "借期随用户类型变化", "BorrowPolicy、StudentPolicy、TeacherPolicy、BorrowPolicyRouter",
             "loanDays / choose", "工作流内 if-else 判定借期"),
            ("8", "状态（业务）", "借还与维修的合法性依赖当前状态", "Book、BookState、三个状态实现",
             "requireBorrowable / borrow / returnBook", "Book 内 status 加 switch"),
            ("9", "模板方法（业务）", "流程固定但成功后动作可变", "AbstractBorrowWorkflow、StandardBorrowWorkflow",
             "borrow（final）/ afterBorrow", "普通方法加注释约束，或复制流程"),
            ("10", "观察者（业务）", "成功后的多个动作需解耦", "BorrowEventPublisher、BorrowSucceededListener、NoticeListener、AuditListener",
             "publish / onBorrowSucceeded", "工作流直接调用通知与审计"),
            ("11", "适配器（业务）", "第三方接口语义与内部约定不一致", "SmsNoticeAdapter、LegacySmsClient、NoticeSender",
             "send / pushText", "业务直接依赖第三方客户端"),
        ],
        "表5　十一处设计模式应用矩阵",
        widths=[1.1, 2.4, 3.4, 4.4, 3.3, 2.4],
        aligns=["center", "left", "left", "left", "left", "left"],
        font_pt=9,
    )

    # ============ 5
    d.h1("5　场地登记应用")
    d.p("场地登记是框架的第一份“体检报告”：它只用容器装配三个对象，就同时用到了作用域、构造器注入、"
        "限定符消歧、AOP 增强与生命周期，代码量小但覆盖了框架的主要路径。")

    d.h2("5.1　需求与接口")
    d.p("输入是活动编号、场地与负责人，输出是一条回执；要求同一容器内服务为单例、登记总数可查询、"
        "通知必须发出且内容与回执一致。接口 VenueOperations 只有 reserve 与 getRegisteredCount 两个方法；"
        "实现 VenueService 通过构造器注入 VenueStore 与 NoticeSender，后者用 @Qualifier(\"emailNotice\") 指定邮件渠道。"
        "VenueStore 以 activityId:room 的形式追加字符串，因此“登记总数”就是列表长度，便于断言。")

    d.h2("5.2　装配过程")
    d.p("VenueDemo 注册三个单例：venueStore、emailNotice、venueService，然后 start，再按接口连取两次。"
        "第一次取触发完整创建链（工厂找构造器、解析两个依赖、执行 @Init、判断是否代理），第二次直接命中缓存，"
        "因此两次引用相同。这段十行的入口代码就是“装配关系”的完整说明，不需要额外的配置文件。")

    d.h2("5.3　两个注解各自解决什么")
    d.p("@Qualifier 解决多候选。容器里可能同时存在邮件与短信两个 NoticeSender——测试中确实构造了这个场景，"
        "没有限定符时容器会报 Multiple beans found for dependency type …; use @Qualifier，"
        "QualifierResolutionTest 逐条验证了“错误名称”“类型不匹配”“空名称”三类误用的消息。"
        "@Monitored 解决“只增强需要的地方”：VenueService#reserve 标注后进入代理，"
        "而同类的 getRegisteredCount 未标注，调用它时轨迹不增加，这一点由 AopProxyTest 的“未标注方法轨迹为空”用例保证。")

    d.h2("5.4　验收结果")
    d.table(
        ["编号", "场景", "期望", "实测结果"],
        [
            ("V01", "同一容器内两次按接口取服务", "同一实例", "同一服务实例:true"),
            ("V02", "登记 A-801 / 教学楼 201 / 小林", "返回回执", "场地已登记:A-801:教学楼 201"),
            ("V03", "查询登记总数", "1", "场地登记总数:1"),
            ("V04", "通知发送", "收件人与内容与回执一致，仅 1 次", "收件人 [小林]，内容与回执一致，次数 1"),
            ("V05", "AOP 轨迹", "五段固定顺序", "[log-enter, timer-start, target, timer-end, log-exit]"),
        ],
        "表6　场地登记验收场景与实测结果",
        widths=[1.4, 4.4, 4.4, 5.8],
        aligns=["center", "left", "left", "left"],
    )
    d.p("以上结果同时出现在 VenueIntegrationTest 的断言与 VenueDemo 的控制台输出中，"
        "两者用不同的入口验证同一组事实，避免“测试写死、程序没跑”的错觉。")

    # ============ 6
    d.h1("6　图书借阅应用")
    d.p("图书借阅是第二份、也是更完整的一份体检报告：它把策略、状态、模板方法、观察者与适配器放在一条调用链上，"
        "还提供了失败演示入口，用来证明拒绝路径不会留下脏数据。")

    d.h2("6.1　需求与业务规则")
    d.table(
        ["编号", "规则", "落点"],
        [
            ("B01", "借期按用户类型：学生 14 天，教师 30 天", "BorrowPolicy、StudentPolicy、TeacherPolicy"),
            ("B02", "只有 AVAILABLE 状态可借，BORROWED 与 MAINTENANCE 拒绝", "BookState 三个实现"),
            ("B03", "只有 BORROWED 状态可还", "BorrowedState#returnBook"),
            ("B04", "借阅成功写一条记录，可查总数", "BorrowRecordStore、BorrowRecord"),
            ("B05", "成功后发布事件，通知与审计各回调一次", "BorrowEventPublisher、NoticeListener、AuditListener"),
            ("B06", "流程顺序固定，成功后动作可扩展", "AbstractBorrowWorkflow#borrow（final）+ afterBorrow"),
            ("B07", "短信渠道把第三方布尔失败转成异常", "SmsNoticeAdapter#send"),
        ],
        "表7　图书借阅业务规则与实现落点",
        widths=[1.4, 8.2, 6.4],
        aligns=["center", "left", "left"],
    )

    d.h2("6.2　模板方法与状态迁移")
    d.p("borrow 的顺序是取书、校验可借、定借期、迁移状态、写记录、发布事件，最后调用钩子。"
        "顺序本身承担了正确性：校验在迁移之前，所以被拒绝的借阅不会改变状态；迁移在写记录之前，"
        "所以记录出现时图书一定已经处于 BORROWED；写在发布之前，所以监听器看到的记录一定已落库。"
        "LibraryBorrowRulesTest 用“拒绝后状态与记录数不变”的断言把这三条顺序固定下来。")
    d.p("StandardBorrowWorkflow 只在 afterBorrow 里追加一行“用户:书:类型”到已办清单，"
        "既证明钩子可用，也证明子类无法打乱主流程——borrow 是 final 的。")

    d.h2("6.3　策略选择与事件分发")
    d.p("BorrowPolicyRouter#choose 把字符串映射为策略对象，未知类型抛 IllegalArgumentException，"
        "因此“用户类型拼错”会在进入借阅流程之前暴露，而不是悄悄按默认借期处理。"
        "BorrowEventPublisher 按注册顺序回调，两个监听器互不感知：NoticeListener 只依赖 NoticeSender 接口，"
        "AuditListener 自己维护列表；事件负载包含 userId、userType、bookId、loanDays，"
        "监听器不需要回查仓库，因此通知内容与借阅记录不会因为查询时机不同而不一致。")

    d.h2("6.4　第三方短信的适配")
    d.p("LegacySmsClient 模拟一个不可修改的第三方类：final、方法名为 pushText、返回布尔值表示成败。"
        "SmsNoticeAdapter 实现内部 NoticeSender，把 pushText 的 false 转成 IllegalStateException，"
        "消息中带上收件人，便于定位。这样做的直接收益是：LibraryDemo 用同一套业务代码分别在邮件与短信两种装配下运行，"
        "差异只体现在容器里注册了哪个实现，LibraryService、工作流、监听器一行都不用改。"
        "SmsAdapterTest 断言了 false 场景下的异常消息与“pushText 只调用一次”，"
        "并用反射检查 LegacySmsClient 仍是 final、方法签名未变，防止有人为了“好测”去改第三方类。")

    d.h2("6.5　验收结果")
    d.table(
        ["编号", "场景", "期望", "实测结果"],
        [
            ("L01", "学生借 B-1", "借期 14 天", "学生借期:14"),
            ("L02", "教师借 B-2", "借期 30 天", "教师借期:30"),
            ("L03", "两次借阅后记录数", "2", "借阅记录数:2"),
            ("L04", "审计记录", "2 条，格式固定", "AUDIT:U01:B-1:14天"),
            ("L05", "归还 B-1 后状态", "AVAILABLE", "归还后 B-1 状态:AVAILABLE"),
            ("L06", "邮件渠道通知次数", "2", "邮件通知次数:2"),
            ("L07", "短信渠道第三方调用次数", "2", "短信调用次数:2"),
            ("L08", "第三方返回 false", "抛异常且只调用一次", "短信通知发送失败:13800000001；调用 1 次"),
            ("L09", "维修中借阅、重复借阅、重复归还", "全部拒绝且状态不变", "三条拒绝消息与预期一致"),
        ],
        "表8　图书借阅验收场景与实测结果",
        widths=[1.4, 4.6, 4.2, 5.8],
        aligns=["center", "left", "left", "left"],
    )

    # ============ 7
    d.h1("7　测试方案与真实执行结果")
    d.p("测试的目标不是“跑绿”，而是用可重复的方式证明 T01—T18 所描述的行为确实存在。"
        "因此测试只观察公开行为（返回值、异常类型与消息、轨迹、计数），不依赖私有字段；"
        "测试替身写成独立的测试 Bean，而不是用模拟框架伪造行为。")

    d.h2("7.1　测试环境")
    d.table(
        ["项目", "值"],
        [
            ("操作系统", "Windows（本机）"),
            ("JDK", "Temurin 25.0.2；编译目标 --release 21"),
            ("Maven", "Apache Maven 3.9.16"),
            ("测试框架", "JUnit 5.10.2（junit-jupiter 聚合依赖），Surefire 3.2.5"),
            ("外部依赖", "无网络、无数据库、无外部服务"),
        ],
        "表9　测试环境",
        widths=[3.4, 12.6],
        aligns=["left", "left"],
    )
    d.p("环境有一个坑需要记录：本机默认 JAVA_HOME 指向 JDK 17，直接构建会报“不支持发行版本 21”。"
        "所有结果都在显式把 JAVA_HOME 指向 JDK 25 之后取得，测试方案文档也把这一条写成了前置条件。")

    d.h2("7.2　测试策略")
    d.p("策略分三层。框架行为层测容器本身：注册与查找、作用域、构造注入、限定符、循环依赖、定义合法性、代理与统计；"
        "业务规则层测两个演示的判定逻辑，重点在拒绝路径；集成层测“容器装配起来之后还能不能正常工作”，"
        "包括两个演示的端到端流程。")
    d.p("三条编写约定贯穿全部用例：一是只用公开 API 观察，不断言私有状态；二是异常优先，"
        "每个异常用例都断言消息中的关键片段而不是只断言异常类型；三是测试替身独立成类，"
        "33 个测试 Bean 各自只承担一个观察点，避免一个 Bean 同时验证多件事导致失败原因不清。"
        "全部测试没有修改任何生产代码，唯一改动是测试模块的 pom.xml 增加两个 test 作用域依赖。")

    d.h2("7.3　用例与需求映射")
    d.table(
        ["任务书编号", "测试类", "用例数", "关注点"],
        [
            ("T00", "AnnotationContractTest", "2", "四个注解的保留策略与目标"),
            ("T01", "RegistrationAndLookupTest", "8", "注册、按名/按类型查找、同名同引用、注册期异常"),
            ("T02 / T03", "ScopeAndLifecycleTest", "9", "单例复用、原型多次创建、销毁顺序与失败处理"),
            ("T04", "ConstructorInjectionTest", "4", "构造注入、缺依赖、值类型参数、构造器抛异常"),
            ("T05 / T06", "QualifierResolutionTest", "5", "限定符命中、多候选报错、三类误用"),
            ("T07", "CircularDependencyTest", "4", "循环依赖消息与路径、失败后不污染缓存"),
            ("T08", "ScopeAndLifecycleTest", "（含上）", "@Init/@Destroy、重复 close、销毁作用在目标对象"),
            ("T09 / T10 / T11", "AopProxyTest", "8", "五段轨迹、异常路径、注入代理、按实现类取报错"),
            ("T12 / T13", "MetricsDecoratorTest", "6", "统计快照、失败计数、语义不变"),
            ("T14", "VenueIntegrationTest", "5", "场地登记端到端"),
            ("T15", "LibraryBorrowRulesTest", "9", "借期、状态拒绝、重复归还"),
            ("T16", "LibraryEventTest", "5", "事件负载、审计格式、失败不发事件"),
            ("T17", "SmsAdapterTest", "4", "适配器映射、第三方类不可改"),
            ("T18", "LibraryContainerIntegrationTest", "4", "容器装配下的借阅与统计"),
            ("定义合法性", "DefinitionValidationTest", "5", "多构造器、注册接口或抽象类、状态误用"),
        ],
        "表10　任务书编号与测试类的映射",
        widths=[3.4, 6.4, 2.2, 6.0],
        aligns=["left", "left", "center", "left"],
        font_pt=9.5,
    )

    d.h2("7.4　执行记录与结果汇总")
    d.p("主命令与关键输出如下，完整原始输出共 176 行，已归档为 docs/测试执行日志.txt。")
    d.code([
        "$env:JAVA_HOME=\"C:\\Program Files\\Java\\jdk-25\"",
        "cd minispring-project",
        "mvn -B clean verify",
        "",
        "[INFO] Tests run: 78, Failures: 0, Errors: 0, Skipped: 0",
        "[INFO] minispring-project ..... SUCCESS",
        "[INFO] BUILD SUCCESS",
        "[INFO] Total time:  15.096 s",
    ])
    d.table(
        ["层次", "测试类", "用例数", "通过", "失败", "跳过"],
        [
            ("框架", "AnnotationContractTest", "2", "2", "0", "0"),
            ("框架", "RegistrationAndLookupTest", "8", "8", "0", "0"),
            ("框架", "ScopeAndLifecycleTest", "9", "9", "0", "0"),
            ("框架", "ConstructorInjectionTest", "4", "4", "0", "0"),
            ("框架", "QualifierResolutionTest", "5", "5", "0", "0"),
            ("框架", "CircularDependencyTest", "4", "4", "0", "0"),
            ("框架", "DefinitionValidationTest", "5", "5", "0", "0"),
            ("框架", "AopProxyTest", "8", "8", "0", "0"),
            ("框架", "MetricsDecoratorTest", "6", "6", "0", "0"),
            ("集成", "VenueIntegrationTest", "5", "5", "0", "0"),
            ("业务", "LibraryBorrowRulesTest", "9", "9", "0", "0"),
            ("业务", "LibraryEventTest", "5", "5", "0", "0"),
            ("业务", "SmsAdapterTest", "4", "4", "0", "0"),
            ("集成", "LibraryContainerIntegrationTest", "4", "4", "0", "0"),
            ("合计", "14 个测试类", "78", "78", "0", "0"),
        ],
        "表11　测试结果汇总",
        widths=[2.2, 7.0, 1.8, 1.8, 1.6, 1.6],
        aligns=["center", "left", "center", "center", "center", "center"],
        font_pt=9.5,
    )
    d.p("三个演示入口另以独立命令运行，均正常退出：VenueDemo 输出同一实例为 true、回执与五段轨迹；"
        "LibraryDemo 分别在邮件与短信两种装配下输出借期、记录数、审计次数与轨迹；"
        "LibraryFailureDemo 输出三条拒绝消息与适配器失败映射。三者与测试断言互相印证。")

    d.h2("7.5　异常测试")
    d.p("任务书要求至少两组异常测试，本项目做了九组，逐条断言消息中的关键片段。")
    d.table(
        ["异常场景", "实测消息或行为"],
        [
            ("重复注册", "Bean name already registered: ping，原定义未被覆盖"),
            ("缺失 Bean（按名/按类型/构造依赖）", "Bean not found: absent / Bean not found for type: … / Missing dependency …"),
            ("多个 public 构造器", "Bean 'two' must have exactly one public constructor, found 2"),
            ("关闭后获取", "Container is closed; cannot getBean；重复 close 无副作用"),
            ("无接口却标注 @Monitored", "… has @Monitored methods and must implement at least one interface"),
            ("@Monitored 标在 private 方法", "@Monitored method must be public and non-static"),
            ("start 前后状态误用", "Cannot register while container is RUNNING / … expected RUNNING"),
            ("值类型参数、注册接口或抽象类、构造器抛异常", "各自明确报错；构造器异常保留原始异常为 cause"),
            ("@Destroy 方法抛异常", "其余单例继续销毁；close 抛 One or more bean destroy methods failed，原因在 suppressed"),
        ],
        "表12　九组异常测试场景与实测行为",
        widths=[5.0, 11.0],
        aligns=["left", "left"],
        font_pt=9.5,
    )

    d.h2("7.6　执行中的发现与处理")
    d.p("执行过程共有五处值得记录的情况，它们决定了最终用例数是 78 而不是 76。")
    d.p("第一处：首次运行 76 个用例时，AopProxyTest 中“轨迹记录固定链”失败，期望记录的类名是实现类 GreetingService，"
        "实际是接口 Greeting。判定为测试预期写错而非实现缺陷——代理入口拿到的是接口方法，"
        "按接口方法决定是否增强正是设计意图，因此修正断言并在用例内注明语义。")
    d.p("第二处：默认 JAVA_HOME 为 JDK 17 时构建失败，报“不支持发行版本 21”。这是环境问题，"
        "处理办法是在执行前显式指定 JDK 21 及以上，并写入测试方案的前置条件。")
    d.p("第三处：Windows 控制台直接运行演示程序中文乱码。控制台代码页 936 与 UTF-8 不一致，不是程序缺陷，"
        "用 -Dstdout.encoding=UTF-8 捕获后显示正常。")
    d.p("第四处：补覆盖时“@Destroy 抛异常后 close 的 suppressed”用例首次失败。期望 suppressed 中是原始 IllegalStateException，"
        "实际是包装后的 MiniSpringException，原始异常在 cause。本项目把生命周期回调异常统一包装，"
        "符合“报告错误”的要求，因此修正断言为“suppressed 是框架异常、消息指明 bean、cause 是原异常”。")
    d.p("第五处：首轮 76 个用例遗漏了任务书 4.3 的两条细则——@Destroy 抛异常后是否继续清理其余单例、"
        "被代理的单例销毁是否作用在原始目标上。这是覆盖缺口，补了两个用例后从 76 增至 78，"
        "为此新增 DestroyFailingBean 与 MonitoredLifecycleBean 两个测试 Bean。")
    d.p("未通过项为零。整个过程没有为了让测试变绿而修改生产代码，三个模块的源码保持原样。")

    # ============ 8
    d.h1("8　设计决策记录")
    d.p("以下三条决策在实现过程中真正做过比较，并且都能用测试复核。每条按背景、备选、决定、代价、复核五项记录。")

    d.h2("8.1　决策一：访问统计放在装饰器而不是工厂内部")
    d.p("背景与约束：需要统计取 Bean 的总次数、成功与失败次数，且不能影响取 Bean 的返回语义，也不能让失败异常被改写。"
        "备选一是在 DefaultBeanFactory 的 getOrCreate 前后加计数字段；备选二是新增实现 BeanFactory 的装饰器，"
        "由外观持有装饰器作为唯一入口。")
    d.p("决定采用备选二：MetricsBeanFactory 持有 delegate，try 中成功计数、catch 中失败计数后原样抛出。"
        "代价是多一个类、多一层调用，并且“哪些入口算一次请求”需要在外观与工厂之间约定清楚（当前以用户调用为一次）。"
        "复核方式是 MetricsDecoratorTest：2 次成功加 1 次失败后快照恰为 (3, 2, 1)，"
        "失败场景下异常消息未被改写；另有一条用例验证“带依赖的 Bean 首次获取后统计为 (1,1,0)”，"
        "说明递归创建不会重复计数。")

    d.h2("8.2　决策二：单例的目标对象与对外代理分开保存")
    d.p("背景与约束：单例被代理后，调用方拿到的是代理；但生命周期回调必须作用在原始目标上，"
        "按实现类取 Bean 也必须能识别出“这是被代理的对象”并给出明确错误。"
        "备选一是只缓存对外暴露的代理；备选二是缓存目标对象（singletonTargets），另用销毁栈记录顺序。")
    d.p("决定采用备选二：singletonTargets 保存目标，销毁时按栈逆序对目标执行 @Destroy，返回给调用方的是代理。"
        "代价是缓存与返回值不再同一引用，需要在代码与文档中讲清楚。"
        "复核方式是 ScopeAndLifecycleTest 中“被代理单例的销毁作用在目标对象上”与“代理实例两次获取相同”两条用例，"
        "以及 AopProxyTest 中“按实现类取报 is proxied”的消息断言。")

    d.h2("8.3　决策三：通知渠道用适配器隔离，而不是让业务直接调第三方")
    d.p("背景与约束：第三方短信类不可修改（final），以布尔值表示失败；内部通知约定是失败即抛异常；"
        "演示需要在邮件与短信两种装配之间切换而不改业务代码。"
        "备选一是让工作流或服务直接依赖 LegacySmsClient 并判断布尔值；备选二是新增 SmsNoticeAdapter 实现 NoticeSender。")
    d.p("决定采用备选二：适配器负责语义转换，失败消息带收件人。代价是多一层间接，"
        "且需要为“第三方返回 false”这一非异常路径显式设计异常。"
        "复核方式是 SmsAdapterTest 的四个用例（成功转发、false 抛异常、第三方只调用一次、第三方类仍为 final）"
        "与 LibraryDemo 的两种装配输出对比：同一套业务代码，仅注册的实现不同。")

    # ============ 9
    d.h1("9　AI 辅助开发说明")
    d.p("本项目在编码与文档阶段使用了 AI 辅助，使用范围限于：生成测试类骨架与测试 Bean 草稿、"
        "整理文档提纲与图的结构、把零散的执行日志整理成表格。不用于判断“行为是否正确”——"
        "任何关于行为的结论都必须由一次真实执行或一条断言支撑。")
    d.p("有三个片段可以说明这条边界的必要性。第一，AI 初稿把轨迹中的类名写成实现类，"
        "实测输出是接口全名，最终以日志为准修改断言。第二，AI 初稿认为 @Destroy 失败时 suppressed 里是原始异常，"
        "实测是包装后的框架异常，同样以实测为准。第三，构建失败时 AI 建议的“降级编译级别”是错误方向，"
        "真实原因是本机默认 JDK 17，处理方式是提升 JAVA_HOME 而不是降低目标版本。"
        "三次都被同一条规则挡住：先跑，再写。")
    d.p("核对机制有三条：每次改动后执行 mvn -B clean verify，失败则回到代码而不是修改期望值；"
        "文档中所有数字（用例数、耗时、异常消息）都从归档日志与源码复制，不凭记忆填写；"
        "无法验证的说法降级为“未验证”或直接删除。AI 使用比例按课程要求填写：【】。")

    # ============ 10
    d.h1("10　任务分工、贡献率与个人总结")

    d.h2("10.1　分工与贡献率")
    d.table(
        ["成员", "角色", "主要工作", "产出物", "贡献率"],
        [
            ("【成员一】", "【角色】", "【如：容器与 AOP 实现】", "【如：minispring-core】", "【】%"),
            ("【成员二】", "【角色】", "【如：业务演示实现】", "【如：demo-venue、demo-library】", "【】%"),
            ("【成员三】", "测试与文档", "自动化测试、测试文档、设计文档与图", "minispring-tests、docs、本文档、四张图", "【】%"),
        ],
        "表13　任务分工与贡献率",
        widths=[2.6, 2.6, 5.0, 4.4, 1.4],
        aligns=["center", "center", "left", "left", "center"],
        font_pt=9.5,
    )

    d.h2("10.2　测试与文档岗位的交付清单")
    d.p("测试侧交付 14 个测试类、78 个用例、33 个测试 Bean 与 1 个事件记录器，共 49 个测试源文件；"
        "配套三份文档：测试方案与执行步骤（分层策略、T00—T18 设计、七步执行、验收标准）、"
        "测试报告（环境、真实输出、T01—T18 证据、九组异常、发现与处理、已知限制）、"
        "测试执行日志（176 行原始输出）。文档侧交付本文档与四张核心图，图的源文件（SVG 与生成脚本）一并保留，"
        "便于后续修改类名或流程时重新出图。")

    d.h2("10.3　个人总结")
    d.p("这段工作最直接的收获是分清“实现错了”和“期望写错了”。本轮共有两次用例失败，"
        "两次都不是实现缺陷，而是预期与设计语义不一致；如果当时为了让测试变绿去改生产代码，"
        "就会把一个正确的设计改坏。因此现在形成了固定动作：失败先看日志与源码，判定责任方，再决定改哪边。")
    d.p("第二点收获是“数字要有来源”。文档里出现的每一个用例数、每一条异常消息，都能在日志或源码中找到对应行，"
        "这让答辩时的追问可以被当场验证，而不是靠记忆解释。第三点是把失败路径当主路径设计："
        "状态拒绝、第三方返回 false、销毁抛异常这些场景，先写用例再写实现，反而让正常路径的代码更短。")
    d.p("不足也很明确：并发语义没有验证，覆盖率没有量化，注解扫描与懒加载没有实现。"
        "如果继续做，优先补并发用例与覆盖率报告，其次是把“注册表之上加扫描器”的结构位置真正用起来。"
        "个人陈述部分按课程要求补充：【】。")

    # ============ 附录
    d.h1("附录A　复现步骤")
    d.p("环境准备：安装 JDK 21 及以上与 Maven 3.9；确认 JAVA_HOME 指向 JDK 21+，否则会出现“不支持发行版本 21”。")
    d.code([
        "# 1. 构建并运行全部测试",
        "$env:JAVA_HOME=\"C:\\Program Files\\Java\\jdk-25\"",
        "cd minispring-project",
        "mvn -B clean verify",
        "",
        "# 2. 只跑测试模块",
        "mvn -B -pl minispring-tests -am test",
        "",
        "# 3. 运行单个测试类",
        "mvn -B -pl minispring-tests -am test -Dtest=AopProxyTest",
        "",
        "# 4. 运行三个演示（在 minispring-project 下）",
        "java -cp \"minispring-core\\target\\classes;demo-venue\\target\\classes\" edu.course.demo.venue.VenueDemo",
        "java -cp \"minispring-core\\target\\classes;demo-library\\target\\classes\" edu.course.demo.library.LibraryDemo",
        "java -cp \"minispring-core\\target\\classes;demo-library\\target\\classes\" edu.course.demo.library.LibraryFailureDemo",
    ])

    d.h1("附录B　交付物清单")
    d.p("源代码包内包含四个模块的源码、测试源码与三份测试文档；设计文档即本文。清单如下：")
    d.bullets([
        "minispring-core：容器、注册表、作用域、AOP、统计与四个注解，18 个源文件。",
        "demo-venue：场地登记演示，5 个源文件；demo-library：图书借阅演示，21 个源文件。",
        "minispring-tests：test 目录 49 个源文件（含 33 个测试 Bean 与 1 个事件记录器）、README 与 pom.xml。",
        "docs：测试方案与执行步骤.md、测试报告.md、测试执行日志.txt。",
        "文档专区：写作规范与大纲.md、四张图（PNG）及其 SVG 与生成脚本。",
    ])


def main():
    d = Doc()
    build_cover(d)
    d.d.add_section(WD_SECTION.NEW_PAGE)
    build_toc(d)
    body_section = d.d.add_section(WD_SECTION.NEW_PAGE)
    build_body(d)

    # 页脚页码：封面与目录不显示，正文从 1 开始
    for i, sec in enumerate(d.d.sections):
        sec.footer.is_linked_to_previous = False
        footer_p = sec.footer.paragraphs[0]
        footer_p.paragraph_format.first_line_indent = Pt(0)
        footer_p.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER
        for r in list(footer_p.runs):
            r._element.getparent().remove(r._element)
        if i == 2:
            add_field(footer_p, "PAGE", "1")

    sect_pr = body_section._sectPr
    pg = OxmlElement("w:pgNumType")
    pg.set(qn("w:start"), "1")
    sect_pr.append(pg)

    settings = d.d.settings.element
    upd = OxmlElement("w:updateFields")
    upd.set(qn("w:val"), "true")
    settings.append(upd)

    d.d.core_properties.title = "MiniSpring项目设计文档"
    d.d.core_properties.comments = "软件开发框架与设计模式实践综合大作业"
    d.d.save(str(OUT))
    print("saved:", OUT, OUT.stat().st_size)


if __name__ == "__main__":
    main()
