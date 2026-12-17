# minispring-tests · 测试模块说明

本模块是唯一存放自动化测试的地方：只包含测试代码与测试专用 Bean，没有生产代码。
被测对象是 `minispring-core`、`demo-venue`、`demo-library` 三个模块。

## 目录结构

```
minispring-tests/
├── pom.xml                          # core 依赖 + 两个 demo 依赖（test 作用域）+ junit-jupiter
└── src/test/java/
    ├── edu/course/minispring/           # 框架层测试（T00—T13）
    │   ├── AnnotationContractTest.java
    │   ├── RegistrationAndLookupTest.java
    │   ├── ScopeAndLifecycleTest.java
    │   ├── ConstructorInjectionTest.java
    │   ├── QualifierResolutionTest.java
    │   ├── CircularDependencyTest.java
    │   ├── DefinitionValidationTest.java
    │   ├── AopProxyTest.java
    │   ├── MetricsDecoratorTest.java
    │   └── support/                     # 33 个独立测试 Bean + Recorder 事件记录器
    ├── edu/course/demo/venue/
    │   └── VenueIntegrationTest.java    # T14 / V01 / V02
    └── edu/course/demo/library/
        ├── LibraryFixture.java          # 邮件 / 短信两种渠道的容器装配夹具
        ├── LibraryBorrowRulesTest.java  # T15 / B01—B05
        ├── LibraryEventTest.java        # T16 / B06
        ├── SmsAdapterTest.java          # T17 / L07 / L08
        └── LibraryContainerIntegrationTest.java  # T18 / L06
```

## 运行方式

JDK 必须是 21 及以上（父 POM 设置了 `maven.compiler.release=21`）。

```powershell
# 在 minispring-project 目录执行
mvn -B clean verify                                  # 构建 + 全部测试（验收命令）
mvn -B -pl minispring-tests -am test                 # 只跑测试
mvn -B -pl minispring-tests test -Dtest=AopProxyTest # 只跑某个类
```

结果查看：`minispring-tests/target/surefire-reports/`。

## 当前结果（2026-12-17）

`mvn -B clean verify` → `BUILD SUCCESS`，`Tests run: 78, Failures: 0, Errors: 0, Skipped: 0`（14 个测试类）。
完整结果、T01—T18 追踪矩阵与异常测试清单见 `../docs/测试报告.md`；方案与分步命令见 `../docs/测试方案与执行步骤.md`；
原始构建日志见 `../docs/测试执行日志.txt`。

## 编写测试的三条约定

1. **不用 `System.out` 断言**：调用次数与顺序一律通过 `support/Recorder`、`EmailNoticeSender.count()`、
   `LegacySmsClient.calls()`、`InvocationTraceRecorder` 等可观察替身验证。
2. **每个用例独立容器**：`@BeforeEach` 新建 `MiniApplicationContext`，`@AfterEach` 关闭；
   静态记录器在 `@BeforeEach` 里 `Recorder.reset()`。
3. **不改生产代码迁就测试**：断言与实现冲突时，先判断是需求理解错还是实现缺陷；实现缺陷要如实记入
   `docs/测试报告.md` 的“未通过项”，不能靠放宽断言掩盖。

## 已知限制

- 只覆盖单线程语义（任务书不要求并发）。
- 未接入 JaCoCo，无覆盖率数字。
- `LibraryFixture` 只在 `test` 作用域依赖 demo 模块，`minispring-core` 不依赖任何 demo。
- `InvocationTraceRecorder` 记录的 `className` 是代理入口收到的接口全名，不是实现类全名。
