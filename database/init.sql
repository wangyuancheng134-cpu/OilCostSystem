IF DB_ID(N'zyxt') IS NULL
BEGIN
    CREATE DATABASE zyxt;
END
GO

USE zyxt;
GO

IF OBJECT_ID(N'dbo.trg_CalcSettleAmount', N'TR') IS NOT NULL
    DROP TRIGGER dbo.trg_CalcSettleAmount;
GO

IF OBJECT_ID(N'dbo.usp_GetProjectSummaryByUnit', N'P') IS NOT NULL
    DROP PROCEDURE dbo.usp_GetProjectSummaryByUnit;
GO

IF OBJECT_ID(N'dbo.作业项目表', N'U') IS NOT NULL
    DROP TABLE dbo.作业项目表;
GO

CREATE TABLE dbo.作业项目表 (
    作业编号 NVARCHAR(30) NOT NULL PRIMARY KEY,
    预算单位 NVARCHAR(50) NOT NULL,
    井号 NVARCHAR(50) NOT NULL,
    预算金额 DECIMAL(18, 2) NOT NULL,
    预算人 NVARCHAR(50) NOT NULL,
    预算日期 DATE NOT NULL,
    开工日期 DATE NULL,
    完工日期 DATE NULL,
    施工单位 NVARCHAR(100) NULL,
    施工内容 NVARCHAR(200) NULL,
    材料费 DECIMAL(18, 2) NOT NULL DEFAULT 0,
    人工费 DECIMAL(18, 2) NOT NULL DEFAULT 0,
    设备费 DECIMAL(18, 2) NOT NULL DEFAULT 0,
    其它费用 DECIMAL(18, 2) NOT NULL DEFAULT 0,
    结算金额 DECIMAL(18, 2) NOT NULL DEFAULT 0,
    结算人 NVARCHAR(50) NULL,
    结算日期 DATE NULL,
    入账金额 DECIMAL(18, 2) NOT NULL DEFAULT 0,
    入账人 NVARCHAR(50) NULL,
    入账日期 DATE NULL
);
GO

CREATE TRIGGER dbo.trg_CalcSettleAmount
ON dbo.作业项目表
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE p
    SET 结算金额 = ISNULL(p.材料费, 0)
                + ISNULL(p.人工费, 0)
                + ISNULL(p.设备费, 0)
                + ISNULL(p.其它费用, 0)
    FROM dbo.作业项目表 p
    INNER JOIN inserted i ON p.作业编号 = i.作业编号;
END;
GO

CREATE PROCEDURE dbo.usp_GetProjectSummaryByUnit
    @unitCode NVARCHAR(50)
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE
        @projectCount INT = 0,
        @totalBudget DECIMAL(18, 2) = 0,
        @totalSettle DECIMAL(18, 2) = 0,
        @budget DECIMAL(18, 2),
        @settle DECIMAL(18, 2);

    DECLARE project_cursor CURSOR LOCAL FAST_FORWARD FOR
        SELECT 预算金额, 结算金额
        FROM dbo.作业项目表
        WHERE 预算单位 LIKE @unitCode + N'%';

    OPEN project_cursor;
    FETCH NEXT FROM project_cursor INTO @budget, @settle;

    WHILE @@FETCH_STATUS = 0
    BEGIN
        SET @projectCount = @projectCount + 1;
        SET @totalBudget = @totalBudget + ISNULL(@budget, 0);
        SET @totalSettle = @totalSettle + ISNULL(@settle, 0);

        FETCH NEXT FROM project_cursor INTO @budget, @settle;
    END

    CLOSE project_cursor;
    DEALLOCATE project_cursor;

    SELECT
        @unitCode AS 单位代码,
        @projectCount AS 项目数量,
        @totalBudget AS 总预算金额,
        @totalSettle AS 总结算金额,
        @totalBudget - @totalSettle AS 未结算金额;
END;
GO

INSERT INTO dbo.作业项目表 (
    作业编号, 预算单位, 井号, 预算金额, 预算人, 预算日期,
    开工日期, 完工日期, 施工单位, 施工内容,
    材料费, 人工费, 设备费, 其它费用,
    结算人, 结算日期, 入账金额, 入账人, 入账日期
) VALUES
(N'ZY2026001', N'112201采油一队', N'W-001', 8000.00, N'张三', '2026-06-01', '2026-06-05', '2026-06-08', N'施工一队', N'油井维护', 1000, 500, 200, 100, N'李四', '2026-06-09', 1800, N'王五', '2026-06-10'),
(N'ZY2026002', N'112201采油一队', N'W-002', 12000.00, N'张三', '2026-06-03', '2026-06-07', '2026-06-11', N'施工二队', N'设备检修', 1500, 800, 600, 300, N'李四', '2026-06-12', 3200, N'王五', '2026-06-13'),
(N'ZY2026003', N'112202采油二队', N'W-003', 9500.00, N'赵六', '2026-06-04', '2026-06-09', '2026-06-14', N'施工一队', N'管线维护', 1200, 700, 400, 200, N'李四', '2026-06-15', 2500, N'王五', '2026-06-16');
GO
