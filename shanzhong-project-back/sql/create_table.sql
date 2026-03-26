CREATE TABLE `user` (
                        `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
                        `userPhone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号(唯一登录凭证)',
                        `userPassword` varchar(512) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
                        `userName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '真实姓名(内部流转展示)',
                        `userAvatar` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户头像',
                        `userProfile` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户简介',
                        `userRole` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'outlet' COMMENT '用户角色：admin(管理员)/finance(财务)/outlet(网点)',
                        `outletId` bigint NOT NULL COMMENT '关联网点id (含总部网点)',
                        `status` tinyint NOT NULL DEFAULT '1' COMMENT '账号状态：1-正常启用，0-冻结/禁用',
                        `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                        `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_userPhone` (`userPhone`),
                        KEY `idx_userName` (`userName`),
                        KEY `idx_outletId` (`outletId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';


-- 1. 品牌字典表
CREATE TABLE `brand` (
                         `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                         `brandName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '品牌名称',
                         `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-启用，0-禁用',
                         `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                         `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品牌字典表';

-- 2. 商品明细表
CREATE TABLE `product` (
                           `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                           `brandId` bigint NOT NULL COMMENT '关联品牌id',
                           `brandName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '品牌名称(冗余)',
                           `modelName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '电瓶型号',
                           `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-上架，0-下架',
                           `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                           `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品明细表';

-- 3. 合作网点表
CREATE TABLE `outlet` (
                          `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                          `outletName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '网点名称',
                          `city` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '所在城市',
                          `contactPerson` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人',
                          `contactPhone` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系电话',
                          `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-正常，0-终止合作',
                          `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                          `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='合作网点表';


-- 4. 价格模板主表
CREATE TABLE `priceTemplate` (
                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                                 `templateName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '模板名称',
                                 `applyMonth` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '生效月份(如2023-10)',
                                 `remark` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注说明',
                                 `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                                 `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                                 PRIMARY KEY (`id`),
                                 UNIQUE KEY `uk_month_name` (`applyMonth`,`templateName`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='价格模板表';

-- 5. 价格模板明细表
CREATE TABLE `priceTemplateDetail` (
                                       `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                                       `templateId` bigint NOT NULL COMMENT '关联模板id',
                                       `productId` bigint NOT NULL COMMENT '关联商品id',
                                       `settlementPrice` decimal(10,2) NOT NULL COMMENT '结算单价',
                                       `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                                       `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       PRIMARY KEY (`id`),
                                       UNIQUE KEY `uk_template_product` (`templateId`,`productId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='价格模板明细表';

-- 6. 网点价格绑定表
CREATE TABLE `outletPriceMapping` (
                                      `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                                      `outletId` bigint NOT NULL COMMENT '关联网点id',
                                      `applyMonth` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '生效月份(如2023-10)',
                                      `templateId` bigint NOT NULL COMMENT '关联模板id',
                                      `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                                      `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                      `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                      PRIMARY KEY (`id`),
                                      UNIQUE KEY `uk_outlet_month` (`outletId`,`applyMonth`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='网点与价格模板绑定表';

-- 7. 安装订单表 (最小业务单元) - 已增加导入批次号、联系人、品牌名称和安装时间
CREATE TABLE `installOrder` (
                                `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                `orderNo` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单流水号 (上游系统的唯一单号)',
                                `importBatchNo` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '导入批次号 (空表示手动新增，用于批量撤回)',
                                `applyMonth` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '核对月份(如2023-10)',
                                `outletId` bigint NOT NULL COMMENT '所属网点id',
                                `outletName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '网点名称 (导入时的名称快照)',
                                `sourceId` bigint NOT NULL COMMENT '订单来源id (关联 orderSource.id)',
                                `sourceName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单来源名称 (导入时的名称快照)',
                                `brandName` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '品牌名称 (导入时的名称快照)',
                                `productId` bigint NOT NULL COMMENT '商品id (关联 product.id)',
                                `modelName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品型号 (导入时的型号快照)',
                                `quantity` int NOT NULL DEFAULT '1' COMMENT '安装数量', -- 【新增】默认数量为1
                                `contactPerson` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人',
                                `contactPhone` varchar(256) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系电话',
                                `contactAddress` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系地址',
                                `installTime` datetime DEFAULT NULL COMMENT '安装时间',
                                `totalAmount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '订单总金额 (系统应收金额 = 单价 * 数量)',
                                `matchStatus` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'UNMATCHED' COMMENT '计价匹配状态: UNMATCHED(未匹配)/MATCHED(已匹配)/LOCKED(已锁定)', -- 【新增】系统计价状态
                                `matchRemark` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '计价匹配失败原因备注', -- 【新增】记录找不到价格的错误信息
                                `reconcileStatus` tinyint NOT NULL DEFAULT '0' COMMENT '核对状态: 0-未核对, 1-已核对无误, 2-异常/有差异',
                                `financeId` bigint DEFAULT NULL COMMENT '当前负责处理的财务人员ID (防并发冲突)', -- 【新增】数据隔离与认领标识
                                `creatorId` bigint NOT NULL COMMENT '创建者/导入者用户id',
                                `editorId` bigint DEFAULT NULL COMMENT '最后修改/核对操作的用户id',
                                `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                                `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                                `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `uk_orderNo` (`orderNo`),
                                KEY `idx_importBatchNo` (`importBatchNo`),
                                KEY `idx_applyMonth` (`applyMonth`),
                                KEY `idx_outletId` (`outletId`),
                                KEY `idx_sourceId` (`sourceId`),
                                KEY `idx_productId` (`productId`),
                                KEY `idx_reconcileStatus` (`reconcileStatus`),
                                KEY `idx_matchStatus` (`matchStatus`), -- 【新增索引】用于高频查询“未匹配”或“已匹配”的订单列表
                                KEY `idx_financeId` (`financeId`) -- 【新增索引】用于财务人员快速拉取属于自己处理的订单
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='核对单/对账单明细表';

-- 8. 结算对账单主表
CREATE TABLE `statement` (
                             `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                             `statementNo` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '对账单流水号',
                             `outletId` bigint NOT NULL COMMENT '归属网点id',
                             `billMonth` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账期月份(如2023-10)',
                             `totalAmount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '总金额',
                             `statementStatus` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT' COMMENT '状态: DRAFT/PENDING_OUTLET/DISPUTED/COMPLETED',
                             `disputeReason` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '驳回原因',
                             `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                             `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                             PRIMARY KEY (`id`),
                             UNIQUE KEY `uk_outlet_month` (`outletId`,`billMonth`,`isDelete`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='结算对账单表';

-- 9. 结算单明细表 (金额快照)
CREATE TABLE `statementDetail` (
                                   `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
                                   `statementId` bigint NOT NULL COMMENT '关联结算单id',
                                   `orderId` bigint NOT NULL COMMENT '关联订单id',
                                   `productId` bigint NOT NULL COMMENT '商品id',
                                   `quantity` int NOT NULL COMMENT '数量',
                                   `appliedPrice` decimal(10,2) NOT NULL COMMENT '当时匹配的单价快照',
                                   `subTotal` decimal(10,2) NOT NULL COMMENT '小计金额',
                                   `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                                   `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                   `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
                                   PRIMARY KEY (`id`),
                                   KEY `idx_statementId` (`statementId`),
                                   KEY `idx_orderId` (`orderId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='结算单明细表';

-- 10.订单来源表
CREATE TABLE `orderSource` (
                               `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
                               `sourceName` varchar(256) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '来源名称 (如: 微信小程序, 抖音直播间)',
                               `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-启用，0-禁用',
                               `editTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑时间',
                               `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (`id`),
                               UNIQUE KEY `uk_sourceName` (`sourceName`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单来源字典表';