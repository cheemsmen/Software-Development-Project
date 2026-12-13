# MiniSpring Core AOP 与 Bean 访问统计实现说明

## 1. 负责范围与严格边界

### 1.1 负责范围
基于《`MiniSpring_综合大作业任务书.docx`》与 `PROJECT_STATUS.md` 的阶段基线，本次工作聚焦于 `minispring-project/minispring-core` 中剩余的核心框架能力补全：

1. **R2（AOP 核心与容器集成）**：实现 `@Monitored` 注解、基于责任链模式的拦截器体系（`MethodInvocation`、`MethodInterceptor`、`ReflectiveMethodInvocation`、`InvocationTraceRecorder`、`LoggingInterceptor`、`TimingInterceptor`）、基于 JDK 动态代理的 `ProxyFactory`，以及与 `DefaultBeanFactory` 的完整生命周期集成。
2. **R3（Bean 访问统计装饰器）**：实现只读不可变快照 `BeanAccessStats`、装饰器工厂 `MetricsBeanFactory`，并在 `MiniApplicationContext` 中完成装配与只读状态暴露。
3. **R4（审计加固与工程交付）**：采纳关键设计审计修复并解决并发与继承边界问题；通过仓库外独立 scratch 验证集完成黑盒验证；完成 Antigravity IDE 启动验证/排查指引（R1）及本实现说明文档。

### 1.2 严格边界遵守情况
按照团队分工约定，本次实现严格恪守以下边界：
- **不编写业务 Demo**：未创建 `demo-venue`、`demo-library` 或任何业务场景类；`minispring-core` 零外部 IoC/AOP 依赖，也未依赖任何 demo 模块。
- **不编写正式或临时 JUnit 测试**：`minispring-project/minispring-tests` 保持仅含 `pom.xml` 的洁净状态（无 `src/` 目录及残留测试文件）。
- **不越权修改非本阶段文档/归档**：未在仓库或 `minispring-project/` 中生成 `README.md`、`MiniSpring项目设计文档.docx` 或最终提交压缩包。

---

## 2. 模块文件清单与整体架构

### 2.1 文件清单（共 23 个核心源文件：新增 10 个，修改 3 个）

在原有 13 个源文件基础上，本次新增 10 个文件、修改 3 个文件，均位于 `minispring-project/minispring-core/src/main/java/edu/course/minispring/`：

| 类别 | 包路径 | 类/接口名 | 职责说明 |
| :--- | :--- | :--- | :--- |
| 新增 | `annotation` | `@Monitored` | 标记 Bean 实现类上需要被日志+计时监控拦截的 `public` 实例方法 |
| 新增 | `aop` | `MethodInvocation` | 方法调用抽象接口，封装 `proceed()`、方法元数据、参数与目标对象 |
| 新增 | `aop` | `MethodInterceptor` | 责任链拦截器函数式接口（`invoke(MethodInvocation)`） |
| 新增 | `aop` | `InvocationTraceRecorder` | 线程安全的执行轨迹记录器，提供可观测的阶段顺序与耗时快照 |
| 新增 | `aop` | `ReflectiveMethodInvocation` | 每次调用新建的责任链推进器，控制单次目标调用与异常解包 |
| 新增 | `aop` | `LoggingInterceptor` | 外层日志拦截器（记录 `log-enter` / `log-exit`） |
| 新增 | `aop` | `TimingInterceptor` | 内层计时拦截器（记录 `timer-start` / `timer-end` 与纳秒耗时） |
| 新增 | `aop` | `ProxyFactory` | JDK 动态代理工厂，按需代理、校验接口与方法可见性、选择性拦截 |
| 新增 | `edu.course.minispring` | `BeanAccessStats` | 不可变统计快照 `record`，校验非负计数与总数守恒不变量 |
| 新增 | `bean` | `MetricsBeanFactory` | `BeanFactory` 装饰器，线程安全统计外部 `getBean` 成功/失败次数 |
| 修改 | `definition` | `BeanDefinitionRegistry` | 注册期拒绝接口、抽象类、基本类型、数组、枚举与注解类型 |
| 修改 | `bean` | `DefaultBeanFactory` | 集成 `ProxyFactory`、生命周期编排、具体类查找/注入拦截与 `lifecycleLock` 同步 |
| 修改 | `edu.course.minispring` | `MiniApplicationContext` | 装配 `MetricsBeanFactory(DefaultBeanFactory)` 并暴露统计与轨迹访问器 |

### 2.2 整体架构与设计模式

```text
调用方
  │
  ▼
MiniApplicationContext (Facade / 状态机: NEW -> RUNNING -> CLOSED)
  ├── getBeanAccessStats() ──────────────┐
  ├── getInvocationTraceRecorder() ──┐   │
  └── getBean(...) / close()         │   │
        │                            │   ▼
        ▼                            │  MetricsBeanFactory (Decorator, statsLock)
DefaultBeanFactory (lifecycleLock)   │    └── 仅统计外部 getBean(String / Class<T>)
  ├── 构造器 DI (内部 getOrCreate 不经过 MetricsBeanFactory)
  ├── @Init (作用于原始 target)       │
  ├── ProxyFactory ◄─────────────────┘
  │     └── JDK Dynamic Proxy (仅当存在有效 @Monitored 公开方法时创建)
  │           └── ReflectiveMethodInvocation (Per-call Chain of Responsibility)
  │                 └── LoggingInterceptor -> TimingInterceptor -> target
  ├── singletonTargets (保存原始 target，供 close() 逆序执行 @Destroy)
  └── SingletonScope / PrototypeScope (缓存对外暴露实例：代理或原始对象)
```

---

## 3. AOP 实现原理与关键设计（R2）

### 3.1 注解与责任链核心契约

1. **`@Monitored`**（`edu.course.minispring.annotation.Monitored`）
   使用 `@Retention(RetentionPolicy.RUNTIME)` 与 `@Target(ElementType.METHOD)`，用于标注 Bean 实现类的 `public` 实例方法。

2. **`MethodInvocation` 与 `MethodInterceptor`**
   - `MethodInvocation` 暴露 `proceed()`、`getMethod()`、`getArguments()` 与 `getTarget()`。
   - `MethodInterceptor` 为 `@FunctionalInterface`，通过 `invoke(MethodInvocation invocation)` 接收下游链路并决定前置、后置或异常收尾逻辑。

3. **`ReflectiveMethodInvocation`**
   - **每次调用独立新建实例**：在 `ProxyFactory` 的 `InvocationHandler` 中，每次命中 `@Monitored` 方法都会构造一个全新的 `ReflectiveMethodInvocation`，内部维护独立的 `currentIndex = 0` 与 `targetInvoked = false`，彻底隔离并发或重入调用的状态。
   - **单次目标执行守卫**：`proceed()` 依次推进拦截器链；到达链尾（`currentIndex == interceptors.size()`）时，先检查并置位 `if (targetInvoked) throw new MiniSpringException(...)`，再通过 `method.invoke(target, arguments)` 调用目标对象，确保同一次调用中即便拦截器异常重复调用 `proceed()`，目标方法也至多执行一次。
   - **`InvocationTargetException` 解包与兜底**：调用接口 `Method`（保证包私有实现类也能正常虚拟分派）时捕获 `InvocationTargetException`，若 `exception.getCause() != null` 则直接原样重抛原始异常；若极少数情况下 `cause == null`，则兜底抛出 `new MiniSpringException("Target method invocation failed", exception)`。`IllegalAccessException` 同样包装为 `MiniSpringException`。
   - **防御性拷贝**：构造器对非空 `interceptors` 执行 `List.copyOf`、对 `arguments` 执行 `clone()`（`null` 转为共用空数组），`getArguments()` 返回副本以防止拦截器篡改原参数数组造成意外污染。

### 3.2 可观测轨迹与固定拦截链

1. **`InvocationTraceRecorder`**
   - 为避免仅依赖 `System.out.println` 导致测试与监控难以断言，`InvocationTraceRecorder` 内部使用私有锁 `lock` 对 `record(...)`、`getPhases()`、`getEntries()` 与 `clear()` 同步，并始终返回 `List.copyOf(...)` 不可变快照。
   - 记录不可变条目 `TraceEntry(String phase, String className, String methodName, long durationNanos)`（非计时阶段 `durationNanos = -1L`），同时在进入目标方法前由 `ReflectiveMethodInvocation` 记录 `"target"` 阶段（当 `recorder != null` 时）。

2. **`LoggingInterceptor`（外层）与 `TimingInterceptor`（内层）**
   - `ProxyFactory()` 与 `ProxyFactory(InvocationTraceRecorder)` 固定装配 `[new LoggingInterceptor(recorder), new TimingInterceptor(recorder)]`。
   - `LoggingInterceptor` 先记录 `"log-enter"`，在 `try { return invocation.proceed(); } finally { recorder.record("log-exit", invocation.getMethod()); }` 中退出。
   - `TimingInterceptor` 先取 `System.nanoTime()` 并记录 `"timer-start"`，在 `try { return invocation.proceed(); } finally { long elapsedNanos = Math.max(0L, System.nanoTime() - startNanos); recorder.record("timer-end", invocation.getMethod(), elapsedNanos); }` 中完成计时。
   - **固定轨迹**：
     - 正常调用：`log-enter -> timer-start -> target -> timer-end -> log-exit`。
     - 目标方法抛出运行时异常时：`InvocationTargetException` 在链尾被解包为原异常向上传播，先触发内层 `TimingInterceptor` 的 `finally` 记录 `timer-end`，再触发外层 `LoggingInterceptor` 的 `finally` 记录 `log-exit`，最终原异常不丢失、不二次包装地抛出给调用方。

### 3.3 `ProxyFactory` 按需代理与选择性拦截

`ProxyFactory` 提供三个构造器：`ProxyFactory()`（默认创建内部 `InvocationTraceRecorder`）、`ProxyFactory(InvocationTraceRecorder)`（校验非空 `recorder`）以及 `ProxyFactory(List<MethodInterceptor>, InvocationTraceRecorder)`（校验拦截器列表及元素非空，允许自定义无记录器链）。`wrapIfNeeded(Object target)` 的核心逻辑如下：

1. **合法性校验与 `@Monitored` 探测（`hasMonitoredMethods`）**：
   - 先沿 `targetClass` 向上遍历至 `Object.class` 之前的所有 `declaredMethods`，若任意带 `@Monitored` 的方法不是 `public` 或为 `static`，立即抛出 `MiniSpringException`。
   - 再遍历 `targetClass.getMethods()`（排除 `Object.class` 声明的方法），判断是否仍存在实际生效的公开 `@Monitored` 方法。这样既能拦截父类非法非公开/静态注解，又能在子类重写父类 `@Monitored` 方法且不保留注解时正确判定为无需拦截，不会误建多余代理。
   - 若无任何生效 `@Monitored` 方法，直接返回原始 `target`，不创建 JDK 动态代理。
2. **接口收集与无接口报错（`collectInterfaces`）**：
   - 沿 `targetClass` 及其父类继承链收集全部接口至 `LinkedHashSet`（去重且保序）。
   - 若 `interfaces.isEmpty()`，立即抛出明确 `MiniSpringException`（指明带 `@Monitored` 方法的 Bean 必须实现至少一个接口）。
3. **动态代理分派策略**：
   - 使用 `targetClass.getClassLoader()`（为 `null` 时回退 `ProxyFactory.class.getClassLoader()`）调用 `Proxy.newProxyInstance`，并将跨包不可见接口导致的 `IllegalArgumentException` 包装为 `MiniSpringException`。
   - `Object` 方法（`method.getDeclaringClass() == Object.class`，即 `equals`、`hashCode`、`toString`）：通过 `invokeDirect` 直接反射转发给 `target`，不触发拦截器链。
   - 业务接口方法：通过 `findTargetMethod(targetClass, method)` 查找实现类对应的 `public` 方法；仅当 `implMethod != null && implMethod.isAnnotationPresent(Monitored.class)` 时创建 `ReflectiveMethodInvocation` 并执行责任链；其余未标注方法走 `invokeDirect` 直接转发（同样解包 `InvocationTargetException`），不生成任何轨迹记录。

### 3.4 `DefaultBeanFactory` 生命周期集成与并发保护

1. **双构造器与生命周期顺序**：
   - 保留 `DefaultBeanFactory(BeanDefinitionRegistry)` 委托至 `DefaultBeanFactory(BeanDefinitionRegistry, ProxyFactory)`（校验非空 `registry` 与 `proxyFactory`），并暴露 `getProxyFactory()`。
   - `create(BeanDefinition definition)` 严格执行以下顺序：
     1. 构造器循环依赖检测（基于 `creating` 与 `creationPath`）。
     2. `findSinglePublicConstructor` -> `resolveArguments` -> `instantiate` 创建原始对象 `target`。
     3. `invokeLifecycleMethods(beanName, target, Init.class, "init")` 在**原始对象**上执行 `@Init`。
     4. `Object exposed = proxyFactory.wrapIfNeeded(target);` 在 `@Init` 之后按需生成代理。
     5. 仅在 `wrapIfNeeded` 成功后，若为 `ScopeType.SINGLETON`，才写入 `singletonTargets.put(beanName, target)` 与 `destroyOrder.addLast(beanName)`，并返回 `exposed` 供 `SingletonScope` 对外缓存。
   - `close()` 按 `destroyOrder` 逆序从 `singletonTargets` 取出**原始对象**执行 `@Destroy`（因为 JDK 动态代理仅实现业务接口，不暴露实现类上的 `@Destroy` 方法），并收集所有销毁异常通过 `addSuppressed` 汇总抛出。

2. **接口注入与具体实现类查找/注入拒绝**：
   - 当被代理 Bean 按其实现的业务接口注入其他 Bean 时，`parameter.getType().isInstance(dependencyInstance)` 为 `true`，注入的仍然是代理对象。
   - 在 `getBean(Class<T> type)` 与 `resolveArguments(Constructor<?>)` 中，获取 `bean` / `dependencyInstance` 后显式校验 `isInstance`：若请求或构造参数声明的是被代理 Bean 的具体实现类（而非其接口），立即抛出清晰的 `MiniSpringException` 提示改用已实现接口，避免直接返回或向 `Constructor.newInstance` 传入不匹配类型引发底层 `IllegalArgumentException`。

3. **`lifecycleLock` 并发安全**：
   - 在 `DefaultBeanFactory` 中引入 `private final Object lifecycleLock = new Object();`，对 `getOrCreate(BeanDefinition)` 与 `close()` 加锁同步。
   - 这消除了多线程并发首次获取冷 singleton 或并发创建 prototype 时对 `creating`、`creationPath`（`ArrayDeque`）、`singletonTargets`、`destroyOrder` 及 `SingletonScope` 内部 `LinkedHashMap` 的竞态条件；同时同线程递归构造器 DI 对 `lifecycleLock` 可重入，且 `MetricsBeanFactory` 在调用 `delegate` 时不持有 `statsLock`，因此不存在任何死锁风险。

---

## 4. Bean 访问统计实现原理（R3）

### 4.1 不可变快照 `BeanAccessStats`
`edu.course.minispring.BeanAccessStats` 定义为不可变 Java `record`：
```java
public record BeanAccessStats(
        long totalRequests,
        long successfulRequests,
        long failedRequests)
```
紧凑构造器在创建瞬间强制校验：`totalRequests`、`successfulRequests`、`failedRequests` 均不可小于 `0`，且必须满足 `totalRequests == successfulRequests + failedRequests`，违背任意约束即抛出 `MiniSpringException`。

### 4.2 `MetricsBeanFactory` 装饰器
`edu.course.minispring.bean.MetricsBeanFactory implements BeanFactory` 通过组合包装非空 `BeanFactory delegate`（传 `null` 抛 `MiniSpringException`）：

- **精确的外部计数语义**：
  - `getBean(String name)` 与 `getBean(Class<T> type)` 各自直接调用 `delegate` 的对应重载（两者互不嵌套调用，避免二次计数）。
  - 在 `try { ... } catch (Throwable throwable)` 中若调用失败，调用 `recordFailure()` 后立即原样 `throw throwable`（绝不吞掉任何异常或改变异常类型）；正常返回后调用 `recordSuccess()` 并返回结果。
  - **严格不计数的路径**：`DefaultBeanFactory` 内部构造器依赖注入调用私有方法 `getOrCreate(...)`，绕过 `MetricsBeanFactory`，因此一次外部 `getBean` 触发多层依赖注入时仅计 `1` 次请求；此外，`register()`、`start()`、`close()` 以及 `getBeanAccessStats()` 均不增加任何计数，且保留 singleton/prototype 单例复用、原型多例及 AOP 代理语义不变。
- **无死锁并发设计**：
  - 使用独立私有锁 `private final Object statsLock = new Object();` 仅保护 `recordSuccess()`、`recordFailure()` 与 `getBeanAccessStats()` 的读写。
  - `statsLock` **绝不**跨越 `delegate.getBean(...)` 或 `delegate.close()` 持有，既避免与 `DefaultBeanFactory.lifecycleLock` 形成锁序反转，又保证 `getBeanAccessStats()` 在高并发写入下读取到原子一致的 `(successfulRequests + failedRequests, successfulRequests, failedRequests)` 快照。

### 4.3 `MiniApplicationContext` 接线
`MiniApplicationContext` 在构造器中初始化：
```java
this.registry = new BeanDefinitionRegistry();
this.defaultBeanFactory = new DefaultBeanFactory(registry);
this.beanFactory = new MetricsBeanFactory(defaultBeanFactory);
```
外部 `getBean(String)` 与 `getBean(Class<T>)` 在 `requireRunning("getBean")` 校验通过后委托给 `beanFactory`（即 `MetricsBeanFactory`）。同时新增两个只读/诊断访问方法（保留全部原有公共 API 签名不变）：
- `public BeanAccessStats getBeanAccessStats()`：在 `NEW`、`RUNNING`、`CLOSED` 任意状态下均可读取当前统计快照。
- `public InvocationTraceRecorder getInvocationTraceRecorder()`：返回 `defaultBeanFactory.getProxyFactory().getRecorder()`，方便测试与诊断观测 AOP 轨迹。

---

## 5. 审计加固与开放项决策（R4）

### 5.1 采纳的代码审计加固与审查修复

| 编号 | 加固/修复项 | 落地位置 | 解决的问题 |
| :--- | :--- | :--- | :--- |
| 1 | `resolveArguments` 代理类型校验 | `DefaultBeanFactory.resolveArguments` | 防止构造器依赖声明具体实现类时传入 JDK 代理导致 `Constructor.newInstance` 泄漏底层 `IllegalArgumentException`，改为提前抛出清晰 `MiniSpringException` |
| 2 | 代理创建失败状态清理 | `DefaultBeanFactory.create` | 将 `singletonTargets` 与 `destroyOrder` 登记延后至 `wrapIfNeeded` 之后，确保无接口或非法 `@Monitored` 导致创建失败时不污染 `SingletonScope` 与销毁队列，并在 `finally` 复位 `creating` 与 `creationPath` |
| 3 | 非 `public` / `static` 注解方法拒绝 | `DefaultBeanFactory.validateLifecycleMethods`、`ProxyFactory.hasMonitoredMethods` | 原先 `getMethods()` 会静默忽略非公开注解方法、甚至允许 `public static` 生命周期方法执行；现沿类层次扫描 `declaredMethods` 显式拒绝非 `public` 或 `static` 的 `@Init`、`@Destroy`、`@Monitored` |
| 4 | 注册期非法类型拒绝 | `BeanDefinitionRegistry.register` | 在原有接口/抽象类校验基础上，显式拒绝 `isPrimitive()`、`isArray()`、`isEnum()`、`isAnnotation()`，使枚举等无效类型在 `register` 阶段即快速失败（`record` 与普通具体类不受影响） |
| 5 | 冷并发竞态修复 | `DefaultBeanFactory` (`lifecycleLock`) | 消除多线程并发首次获取未初始化 singleton/prototype 引起的 `ArrayDeque` `NoSuchElementException` 与虚假循环依赖报错 |
| 6 | 继承重写 `@Monitored` 语义修复 | `ProxyFactory.hasMonitoredMethods` | 校验声明合法性后改为基于 `targetClass.getMethods()` 判断是否存在有效 `@Monitored` 方法，确保子类重写去掉父类 `@Monitored` 时不再创建无用代理 |

### 5.2 运行验证策略与文档落位决策
- **独立 scratch 验证策略**：因 `minispring-tests` 归属测试同学负责且不得残留任何测试源码，所有运行态黑盒验证均编写在系统临时目录的独立 scratch 测试夹具中，以 `javac --release 21` 与 `java -ea` 针对 `minispring-core/target/classes` 执行并在验证结束后清理，确保仓库工作树零测试污染。
- **本文档命名与路径选择**：将本文档命名为 `AOP_AND_METRICS_IMPLEMENTATION.md` 并置于仓库根目录（与 `PROJECT_STATUS.md` 同级），既保持 `minispring-project/` Maven 工程纯净，又明确区分于后续由专门同学统筹撰写的项目总 `README.md` 与课程设计 Word 文档。

---

## 6. 构建、验证与 Antigravity IDE 启动说明（R1 + 验收证据）

### 6.1 构建与运行时验证结果

1. **Maven 构建验证**：
   在 `minispring-project/` 执行：
   ```powershell
   mvn clean package -DskipTests
   ```
   结果：`BUILD SUCCESS`（总耗时 `2.025 s`，`minispring-core` 成功基于 JDK 21 编译全部 `23` 个源文件并打成 `minispring-core-1.0-SNAPSHOT.jar`，`minispring-tests` 保持空模块）。
2. **独立黑盒运行验证（`java -ea`）**：
   通过独立 scratch 测试套件对 IoC 基线、AOP 代理与轨迹、异常处理、生命周期顺序、具体类拒绝、装饰器计数隔离、审计边界以及多线程并发安全进行验证，**连续两轮执行均实现 `33/33` 全部通过**，核心覆盖点包括：
   - IoC 基线回归：singleton 缓存复用、prototype 每次新建、构造器注入与 `@Qualifier`、构造器循环依赖路径报错与失败后清理、`@Init`/`@Destroy` 逆序销毁与幂等 `close()`。
   - AOP 与轨迹验证：无 `@Monitored` 类不代理；有 `@Monitored` 且实现接口的类生成 JDK 代理；无接口 `@Monitored` 在 `getBean` 时立即抛 `MiniSpringException` 且不污染单例缓存；普通方法与 `Object` 的 `equals`/`hashCode`/`toString` 直接转发不进轨迹；拦截方法产生精确轨迹 `log-enter -> timer-start -> target -> timer-end -> log-exit`；目标抛出运行时异常时解包 `InvocationTargetException` 原样抛出且 `timer-end`、`log-exit` 逆序完成；跨父类接口收集与子类重写去注解不代理。
   - 生命周期与类型安全：执行顺序严格满足 `构造器 -> @Init(原始对象) -> ProxyFactory -> 对外代理`，`close()` 时 `@Destroy` 作用于原始对象；接口注入保持代理对象；`getBean(Impl.class)` 与构造器参数声明具体实现类均抛 `MiniSpringException`。
   - 统计与线程安全：`BeanAccessStats` 非负与总数守恒校验；外部 `getBean(String)` / `getBean(Class<T>)` 成功与失败均准确记 `1` 次且不吞异常；内部多层依赖注入、`register`、`start`、`close`、`getBeanAccessStats` 均记 `0` 次；8 线程并发冷启动、代理拦截与统计快照一致性压测零异常通过。
   - 边界与审计检查：`minispring-tests/` 下仅存在 `pom.xml`，无 `src/` 目录；无 `demo-venue`、`demo-library`、`README.md` 或 `.docx` 新建文件；`minispring-core` 零外部/demo 依赖。

### 6.2 Antigravity IDE GUI 启动说明与排查步骤（R1）

1. **当前启动状态**：
   已直接调用 `E:\Softwares\Antigravity IDE\Antigravity IDE.exe` 并传入当前项目工作区路径 `E:\真的是学习资料\软件开发与设计\大作业\Software-Development-Project`，GUI 主窗口已成功唤起并显示在桌面与任务栏。
2. **为何直接运行 `bin\antigravity-ide.cmd` 可能看不到任务栏窗口**：
   查看 `E:\Softwares\Antigravity IDE\bin\antigravity-ide.cmd` 可知，该脚本内部设置了 `ELECTRON_RUN_AS_NODE=1` 并调用 `"%~dp0..\Antigravity IDE.exe" "%~dp0..\resources\app\out\cli.js" %*`（以 Node CLI 模式启动，再由 `cli.js` 向已存在或新建的 Electron 主进程转发参数）。在无控制台桌面会话、非交互子进程或参数传递未附带新窗口标记时，`cli.js` 可能快速退出或未能激活前台窗口，从而出现任务栏不显示窗口的现象。
3. **手动启动与排查步骤**：
   - **推荐方式（直接拉起 GUI 主进程）**：
     ```powershell
     Start-Process "E:\Softwares\Antigravity IDE\Antigravity IDE.exe" -ArgumentList '"E:\真的是学习资料\软件开发与设计\大作业\Software-Development-Project"'
     ```
     或直接在资源管理器双击 `E:\Softwares\Antigravity IDE\Antigravity IDE.exe`，进入界面后选择 `File -> Open Folder...` 打开 `E:\真的是学习资料\软件开发与设计\大作业\Software-Development-Project`。
   - **若仍未看到窗口的排查步骤**：
     1. 检查任务管理器是否存在残留的 `Antigravity IDE.exe` 后台进程；若有无窗口僵尸进程，可结束该进程后重新执行上述 `Start-Process` 命令。
     2. 若系统存在多显示器或窗口最小化到托盘，在任务栏图标按 `Alt + Tab` 或 `Win + Left/Right` 将窗口移回主屏。
     3. 若坚持使用命令行脚本 `bin\antigravity-ide.cmd`，建议在普通交互式终端（非沙箱环境）中附带 `--new-window` 参数执行：`& "E:\Softwares\Antigravity IDE\bin\antigravity-ide.cmd" --new-window "E:\真的是学习资料\软件开发与设计\大作业\Software-Development-Project"`。

---

## 7. 团队交接说明

供后续编写 `minispring-tests`、`demo-venue`、`demo-library`、`README.md` 与最终设计文档的同学参考：

1. **核心公开 API 汇总（`edu.course.minispring`）**：
   - `MiniApplicationContext`：保留 `register(String, Class<?>, ScopeType)`、`start()`、`getBean(String)`、`getBean(Class<T>)`、`close()`；新增只读/诊断方法 `getBeanAccessStats()` 与 `getInvocationTraceRecorder()`。
   - `BeanAccessStats`：`totalRequests()`、`successfulRequests()`、`failedRequests()`。
   - `@Monitored`：只能标注在 `public` 非 `static` 方法上，且目标 Bean 必须实现至少一个业务接口；代理生效后，外部查找与构造器注入必须使用接口类型而非实现类类型。
   - `InvocationTraceRecorder`：测试中可通过 `context.getInvocationTraceRecorder().getPhases()` / `getEntries()` / `clear()` 直接断言切面轨迹与纳秒耗时，无需劫持 `System.out`。
2. **编写测试与 Demo 时的注意事项**：
   - 使用 `register(...)` 注册类时不可传入接口、抽象类、枚举、注解、数组或基本类型。
   - Bean 类上的 `@Init` 与 `@Destroy` 方法必须保持 `public`、非 `static`、无参、返回 `void`。
   - 若直接测试 `DefaultBeanFactory` 与 `MetricsBeanFactory` 组合，请注意 `MetricsBeanFactory` 仅对外层 `getBean` 计数，在通过 `MiniApplicationContext` 获取 Bean 时无需额外手动包装。
