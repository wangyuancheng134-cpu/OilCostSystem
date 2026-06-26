# 采油厂作业成本管理系统

这是一个基于 Java Swing 和 SQL Server 的作业成本管理系统示例，包含项目查询、新增、编辑、删除、事务、触发器、存储过程和游标统计等功能。

## 运行环境

- JDK 11 或更高版本
- SQL Server
- Windows 推荐使用 IntelliJ IDEA 或命令行运行

项目已包含 SQL Server JDBC 驱动：

- `lib/mssql-jdbc-12.4.2.jre11.jar`
- `lib/jtds-1.3.1.jar`

## 初始化数据库

1. 打开 SQL Server Management Studio。
2. 使用管理员账号连接本机 SQL Server。
3. 执行 `database/init.sql`，脚本会创建数据库 `zyxt`、数据表、触发器、存储过程和示例数据。

默认数据库连接配置在 `src/DBUtil.java`：

```text
URL: jdbc:sqlserver://localhost:1433;databaseName=zyxt;encrypt=false;trustServerCertificate=true;
USER: sa
PASSWORD: 123456
```

如果本机账号密码不同，可以通过环境变量覆盖：

```bat
set OIL_DB_URL=jdbc:sqlserver://localhost:1433;databaseName=zyxt;encrypt=false;trustServerCertificate=true;
set OIL_DB_USER=sa
set OIL_DB_PASSWORD=你的密码
```

## 命令行运行

在项目根目录执行：

```bat
scripts\run.bat
```

脚本会先编译 `src` 中的 Java 文件，再启动 `MainFrame`。

也可以手动执行：

```bat
mkdir target\classes
javac -encoding UTF-8 -cp "lib/*" -d target\classes src\*.java
java -Dfile.encoding=UTF-8 -cp "target\classes;lib/*" MainFrame
```

## IntelliJ IDEA 运行

1. 用 IntelliJ IDEA 打开项目根目录。
2. 将 `src` 设置为 Sources Root。
3. 将 `lib` 目录下的 jar 添加为项目依赖。
4. 运行 `MainFrame.main()`。

## 功能说明

- 主界面查询 `作业项目表` 数据。
- 根据预算单位前缀筛选项目。
- 新增项目时使用事务，并通过触发器自动计算结算金额。
- 支持编辑和删除项目。
- 调用 `usp_GetProjectSummaryByUnit` 存储过程，使用游标统计指定单位前缀下的项目数量、预算金额、结算金额和未结算金额。
