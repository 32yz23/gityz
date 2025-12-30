# 设备管理系统（设计模式示例）

这是一个简洁的 Java 桌面应用示例，演示了若干设计模式：
- 工厂模式：`DeviceFactory`
- 单例模式：`DeviceManager`
- 装饰器模式：`WarrantyDecorator`（给设备添加保修信息）
- 策略模式：`SortStrategy`、`NameSortStrategy`、`TypeSortStrategy`
- 观察者模式：`DeviceListener`，UI 监听 `DeviceManager` 更新

构建与运行：

```powershell
mvn package
java -jar target/device-manager-1.0-SNAPSHOT-jar-with-dependencies.jar
```

（项目使用 FlatLaf 美化 Swing 界面）
