-- 临时关闭外键检查，防止因潜在的外键约束导致清空失败
SET FOREIGN_KEY_CHECKS = 0;

-- 1. 清空品牌字典表
TRUNCATE TABLE `brand`;

-- 2. 清空商品明细表
TRUNCATE TABLE `product`;

-- 3. 清空合作网点表
TRUNCATE TABLE `outlet`;

-- 4. 清空价格模板主表
TRUNCATE TABLE `priceTemplate`;

-- 5. 清空价格模板明细表
TRUNCATE TABLE `priceTemplateDetail`;

-- 6. 清空网点价格绑定表
TRUNCATE TABLE `outletPriceMapping`;

-- 7. 清空安装订单表
TRUNCATE TABLE `installOrder`;

-- 8. 清空结算对账单主表
TRUNCATE TABLE `statement`;

-- 9. 清空结算单明细表
TRUNCATE TABLE `statementDetail`;

-- 10. 清空订单来源表
TRUNCATE TABLE `orderSource`;

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;