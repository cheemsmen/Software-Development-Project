# MiniSpring 当前进展

更新日期：2026-12-12  
项目目录：`minispring-project/`

## 已完成

- 建立 Maven 多模块骨架，配置 JDK 21、JUnit 5。
- 当前模块为 `minispring-core` 和空的 `minispring-tests`。
- 核心 Java 包为 `edu.course.minispring`，共 13 个源文件。
- 完成 BeanDefinition、显式注册、名称唯一校验、NEW/RUNNING/CLOSED 状态控制。
- 完成按名称和类型查找，以及缺失、歧义错误处理。
- 完成唯一 public 构造器依赖注入和 `@Qualifier`。
- 完成 singleton、prototype 两种作用域。
- 完成构造器循环依赖检测，并在失败后清理创建标记。
- 完成 `@Init`、`@Destroy`，singleton 按初始化顺序逆序销毁，重复 `close()` 不重复清理。
- singleton 分别保存原始目标对象和对外对象，便于下一位在此基础上加入 JDK 代理。

核心入口是 `MiniApplicationContext`，主要创建与生命周期逻辑在 `DefaultBeanFactory`。

## 尚未完成

- AOP：`@Monitored`、`ProxyFactory`、日志和计时拦截器。
- `MetricsBeanFactory` 和 `getBeanAccessStats()`。
- 所有 JUnit 测试；测试由团队第四个人统一编写。
- `demo-venue`、`demo-library`、README、设计文档和最终提交包。

## 当前验证

```powershell
cd minispring-project
mvn clean package -DskipTests
```

当前构建结果为 `BUILD SUCCESS`。`-DskipTests` 表示按分工跳过测试，不代表测试已经通过。

## 下一位继续

第二个人应在现有 `BeanFactory`、singleton 原始对象/对外对象结构上加入 AOP 和访问统计。不要修改业务边界，也不要让 `minispring-core` 依赖任何 demo 模块。
