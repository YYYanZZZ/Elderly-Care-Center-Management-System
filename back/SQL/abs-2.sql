/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80400 (8.4.0)
 Source Host           : localhost:3306
 Source Schema         : abs-2

 Target Server Type    : MySQL
 Target Server Version : 80400 (8.4.0)
 File Encoding         : 65001

 Date: 07/07/2025 16:42:16
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for bed
-- ----------------------------
DROP TABLE IF EXISTS `bed`;
CREATE TABLE `bed`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '床位ID',
  `room_id` int UNSIGNED NULL DEFAULT NULL COMMENT '房间号',
  `bed_number` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '床位号',
  `status` int NULL DEFAULT 0 COMMENT '床位状态 0空闲 1占用 2外出 3维修',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '床位价格（元/月）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_building_room_bed`(`room_id` ASC, `bed_number` ASC) USING BTREE COMMENT '唯一标识一个床位',
  INDEX `status`(`status` ASC, `update_time` ASC) USING BTREE,
  CONSTRAINT `r` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 58 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '床位信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of bed
-- ----------------------------
INSERT INTO `bed` VALUES (1, 21, '1', 1, 197.96, '2004-01-17 06:54:13', '2025-07-01 21:21:56');
INSERT INTO `bed` VALUES (2, 22, '1', 2, 691.86, '2021-11-15 05:48:55', '2025-06-16 20:56:47');
INSERT INTO `bed` VALUES (3, 23, '1', 1, 956.12, '2019-09-03 03:03:07', '2025-07-01 10:26:19');
INSERT INTO `bed` VALUES (4, 24, '1', 0, 102.49, '2025-01-04 04:48:36', '2025-06-08 12:44:39');
INSERT INTO `bed` VALUES (5, 25, '1', 0, 583.50, '2004-07-05 18:29:56', '2025-06-08 12:45:19');
INSERT INTO `bed` VALUES (6, 26, '1', 0, 241.29, '2019-03-14 06:13:40', '2025-06-08 12:45:41');
INSERT INTO `bed` VALUES (7, 27, '1', 1, 432.30, '2014-02-20 19:50:40', '2025-07-01 21:21:49');
INSERT INTO `bed` VALUES (8, 28, '1', 1, 127.95, '2017-07-20 04:02:36', '2025-07-01 10:28:19');
INSERT INTO `bed` VALUES (9, 28, '2', 0, 19.84, '2020-02-19 09:43:03', '2025-06-08 12:47:45');
INSERT INTO `bed` VALUES (10, 29, '1', 0, 283.16, '2009-09-04 11:13:23', '2025-06-08 12:47:55');
INSERT INTO `bed` VALUES (11, 21, '2', 0, 2222.00, '2025-06-08 12:38:39', '2025-06-12 11:34:10');
INSERT INTO `bed` VALUES (12, 21, '3', 0, 2222.00, '2025-06-08 12:39:17', '2025-06-08 13:34:11');
INSERT INTO `bed` VALUES (13, 22, '2', 0, NULL, '2025-06-08 12:43:47', '2025-06-08 16:23:50');
INSERT INTO `bed` VALUES (14, 22, '3', 0, NULL, '2025-06-08 12:43:53', '2025-06-08 12:43:53');
INSERT INTO `bed` VALUES (15, 24, '2', 0, NULL, '2025-06-08 12:44:36', '2025-06-08 12:44:36');
INSERT INTO `bed` VALUES (16, 24, '3', 0, NULL, '2025-06-08 12:44:57', '2025-06-08 12:44:57');
INSERT INTO `bed` VALUES (17, 25, '2', 0, NULL, '2025-06-08 12:45:26', '2025-06-08 12:45:26');
INSERT INTO `bed` VALUES (18, 25, '3', 0, NULL, '2025-06-08 12:45:31', '2025-06-08 12:45:31');
INSERT INTO `bed` VALUES (19, 26, '2', 0, NULL, '2025-06-08 12:45:46', '2025-06-08 12:45:46');
INSERT INTO `bed` VALUES (20, 26, '3', 0, NULL, '2025-06-08 12:45:50', '2025-06-08 12:45:50');
INSERT INTO `bed` VALUES (21, 27, '2', 0, NULL, '2025-06-08 12:47:20', '2025-06-08 12:47:20');
INSERT INTO `bed` VALUES (22, 29, '2', 0, NULL, '2025-06-08 12:48:00', '2025-06-08 12:48:00');
INSERT INTO `bed` VALUES (23, 29, '3', 0, NULL, '2025-06-08 12:48:07', '2025-06-08 12:48:07');
INSERT INTO `bed` VALUES (24, 29, '4', 0, NULL, '2025-06-08 12:48:11', '2025-06-08 12:48:11');
INSERT INTO `bed` VALUES (25, 30, '1', 0, NULL, '2025-06-08 12:48:23', '2025-06-08 12:48:26');
INSERT INTO `bed` VALUES (26, 30, '2', 0, NULL, '2025-06-08 12:48:29', '2025-06-08 12:48:29');
INSERT INTO `bed` VALUES (27, 30, '3', 0, NULL, '2025-06-08 12:48:34', '2025-06-08 12:48:34');
INSERT INTO `bed` VALUES (28, 41, '1', 1, NULL, '2025-06-08 12:48:50', '2025-06-08 13:38:58');
INSERT INTO `bed` VALUES (29, 42, '1', 0, NULL, '2025-06-08 12:52:53', '2025-06-08 12:52:53');
INSERT INTO `bed` VALUES (30, 42, '2', 0, NULL, '2025-06-08 12:52:57', '2025-06-08 12:52:57');
INSERT INTO `bed` VALUES (31, 43, '1', 0, NULL, '2025-06-08 12:53:31', '2025-06-08 12:53:31');
INSERT INTO `bed` VALUES (32, 44, '1', 0, NULL, '2025-06-08 12:53:35', '2025-06-08 12:53:35');
INSERT INTO `bed` VALUES (33, 44, '2', 0, NULL, '2025-06-08 12:53:37', '2025-06-08 12:53:37');
INSERT INTO `bed` VALUES (34, 44, '3', 0, NULL, '2025-06-08 12:53:40', '2025-06-08 12:53:40');
INSERT INTO `bed` VALUES (35, 45, '1', 0, NULL, '2025-06-08 12:53:45', '2025-06-08 12:53:45');
INSERT INTO `bed` VALUES (36, 45, '2', 0, NULL, '2025-06-08 12:53:48', '2025-06-08 12:53:48');
INSERT INTO `bed` VALUES (37, 45, '3', 0, NULL, '2025-06-08 12:53:50', '2025-06-08 12:53:50');
INSERT INTO `bed` VALUES (38, 45, '4', 0, NULL, '2025-06-08 12:53:52', '2025-06-08 12:53:55');
INSERT INTO `bed` VALUES (39, 46, '1', 0, NULL, '2025-06-08 12:53:58', '2025-06-08 12:53:58');
INSERT INTO `bed` VALUES (40, 47, '1', 0, NULL, '2025-06-08 12:54:05', '2025-06-08 12:54:05');
INSERT INTO `bed` VALUES (41, 48, '2', 0, NULL, '2025-06-08 12:54:09', '2025-06-08 12:54:09');
INSERT INTO `bed` VALUES (42, 49, '1', 0, NULL, '2025-06-08 12:54:16', '2025-06-08 12:54:16');
INSERT INTO `bed` VALUES (43, 49, '2', 0, NULL, '2025-06-08 12:54:23', '2025-06-08 12:54:23');
INSERT INTO `bed` VALUES (44, 49, '3', 0, NULL, '2025-06-08 12:54:26', '2025-06-08 12:54:26');
INSERT INTO `bed` VALUES (45, 50, '1', 0, NULL, '2025-06-08 12:54:29', '2025-06-08 12:54:29');
INSERT INTO `bed` VALUES (46, 50, '2', 0, NULL, '2025-06-08 12:54:32', '2025-06-08 12:54:32');
INSERT INTO `bed` VALUES (47, 50, '3', 0, NULL, '2025-06-08 12:54:35', '2025-06-08 12:54:35');
INSERT INTO `bed` VALUES (48, 50, '4', 0, NULL, '2025-06-08 12:54:38', '2025-06-08 12:54:38');
INSERT INTO `bed` VALUES (49, 51, '1', 0, NULL, '2025-06-08 12:56:54', '2025-06-16 21:09:09');
INSERT INTO `bed` VALUES (50, 51, '2', 0, NULL, '2025-06-08 12:56:57', '2025-06-16 21:10:18');
INSERT INTO `bed` VALUES (51, 51, '3', 0, NULL, '2025-06-08 12:57:08', '2025-06-08 12:57:08');
INSERT INTO `bed` VALUES (52, 52, '1', 1, NULL, '2025-06-08 12:57:12', '2025-07-07 14:27:26');
INSERT INTO `bed` VALUES (53, 52, '2', 0, NULL, '2025-06-08 12:57:14', '2025-06-08 12:57:14');
INSERT INTO `bed` VALUES (54, 53, '1', 0, NULL, '2025-06-08 12:57:18', '2025-06-08 12:57:18');
INSERT INTO `bed` VALUES (55, 54, '1', 0, NULL, '2025-06-08 12:57:22', '2025-06-08 12:57:22');
INSERT INTO `bed` VALUES (56, 54, '2', 0, NULL, '2025-06-08 12:57:24', '2025-06-08 12:57:24');
INSERT INTO `bed` VALUES (57, 54, '3', 0, NULL, '2025-06-08 12:57:31', '2025-06-08 12:57:31');

-- ----------------------------
-- Table structure for building
-- ----------------------------
DROP TABLE IF EXISTS `building`;
CREATE TABLE `building`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '楼栋ID',
  `name` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '楼栋名称（如606号楼）',
  `floor_count` tinyint UNSIGNED NOT NULL COMMENT '楼层数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '楼栋信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of building
-- ----------------------------
INSERT INTO `building` VALUES (1, '606', 10, '2005-11-18 14:36:01');
INSERT INTO `building` VALUES (2, '607', 2, '2025-06-08 17:56:32');

-- ----------------------------
-- Table structure for customer_diet_configuration
-- ----------------------------
DROP TABLE IF EXISTS `customer_diet_configuration`;
CREATE TABLE `customer_diet_configuration`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `customer_id` int UNSIGNED NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `cycle_Id` int UNSIGNED NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `qwe`(`customer_id` ASC) USING BTREE,
  INDEX `zxc`(`cycle_Id` ASC) USING BTREE,
  CONSTRAINT `qwe` FOREIGN KEY (`customer_id`) REFERENCES `abs`.`customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of customer_diet_configuration
-- ----------------------------
INSERT INTO `customer_diet_configuration` VALUES (1, 91, NULL, '我看看', 4);
INSERT INTO `customer_diet_configuration` VALUES (2, 87, NULL, NULL, 4);
INSERT INTO `customer_diet_configuration` VALUES (3, 86, NULL, NULL, 4);
INSERT INTO `customer_diet_configuration` VALUES (4, 85, NULL, NULL, 4);
INSERT INTO `customer_diet_configuration` VALUES (5, 1, NULL, NULL, 4);
INSERT INTO `customer_diet_configuration` VALUES (6, 89, NULL, '111111111', 4);

-- ----------------------------
-- Table structure for cycle_diet_detail
-- ----------------------------
DROP TABLE IF EXISTS `cycle_diet_detail`;
CREATE TABLE `cycle_diet_detail`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `cycle_id` int UNSIGNED NULL DEFAULT NULL,
  `week_day` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `category` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `food_id` int UNSIGNED NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `aaaa`(`food_id` ASC) USING BTREE,
  INDEX `bbbb`(`cycle_id` ASC) USING BTREE,
  CONSTRAINT `aaaa` FOREIGN KEY (`food_id`) REFERENCES `food` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 28 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cycle_diet_detail
-- ----------------------------
INSERT INTO `cycle_diet_detail` VALUES (11, 4, '周一', '早餐', 1, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (12, 4, '周一', '午餐', 3, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (13, 4, '周一', '晚餐', 4, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (14, 4, '周一', '早餐', 3, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (15, 4, '周二', '早餐', 1, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (16, 4, '周二', '午餐', 5, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (17, 4, '周二', '午餐', 11, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (18, 4, '周二', '晚餐', 12, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (19, 4, '周二', '晚餐', 8, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (20, 4, '周三', '早餐', 13, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (21, 4, '周三', '午餐', 4, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (22, 4, '周三', '午餐', 10, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (23, 4, '周三', '午餐', 7, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (24, 4, '周三', '晚餐', 1, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (25, 4, '周三', '早餐', 4, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (26, 4, '周三', '晚餐', 12, '1', '');
INSERT INTO `cycle_diet_detail` VALUES (27, 4, '周四', '早餐', 4, '1', '');

-- ----------------------------
-- Table structure for diet_cycle
-- ----------------------------
DROP TABLE IF EXISTS `diet_cycle`;
CREATE TABLE `diet_cycle`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `cycle_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `cycle_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `start_date` datetime NULL DEFAULT NULL,
  `end_date` datetime NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of diet_cycle
-- ----------------------------
INSERT INTO `diet_cycle` VALUES (4, '秋季饮食配置', '正常', '2025-06-01 00:00:00', '2025-07-29 00:00:00', '启用', '2025-06-17 17:52:22', '2025-06-17 17:52:22');
INSERT INTO `diet_cycle` VALUES (7, '夏季', '低油低盐', '2025-07-02 00:00:00', '2025-09-06 00:00:00', '启用', '2025-07-02 10:05:57', '2025-07-02 10:05:57');

-- ----------------------------
-- Table structure for floor
-- ----------------------------
DROP TABLE IF EXISTS `floor`;
CREATE TABLE `floor`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `building_id` int UNSIGNED NOT NULL,
  `floor_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `b`(`building_id` ASC) USING BTREE,
  CONSTRAINT `gvf` FOREIGN KEY (`building_id`) REFERENCES `building` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 43 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of floor
-- ----------------------------
INSERT INTO `floor` VALUES (21, 1, '1');
INSERT INTO `floor` VALUES (22, 1, '2');
INSERT INTO `floor` VALUES (23, 1, '3');
INSERT INTO `floor` VALUES (24, 1, '4');
INSERT INTO `floor` VALUES (25, 1, '5');
INSERT INTO `floor` VALUES (26, 1, '6');
INSERT INTO `floor` VALUES (27, 1, '7');
INSERT INTO `floor` VALUES (28, 1, '8');
INSERT INTO `floor` VALUES (29, 1, '9');
INSERT INTO `floor` VALUES (30, 1, '10');
INSERT INTO `floor` VALUES (41, 2, '1');
INSERT INTO `floor` VALUES (42, 2, '2');

-- ----------------------------
-- Table structure for food
-- ----------------------------
DROP TABLE IF EXISTS `food`;
CREATE TABLE `food`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `food_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `ingredients` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `adjustment_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `care_need_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of food
-- ----------------------------
INSERT INTO `food` VALUES (1, '板面', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (2, '大米粥', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (3, '水煮鱼', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (4, '豆浆', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (5, '大米饭', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (6, '糙米饭', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (7, '白面馒头', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (8, '粗粮馒头', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (9, '红烧肉', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (10, '炖酸菜', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (11, '糖醋鱼', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (12, '白菜土豆丝', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (13, '辣椒炒肉拌面', NULL, '启用', NULL, NULL);
INSERT INTO `food` VALUES (14, '砂锅粥', NULL, '启用', NULL, NULL);

-- ----------------------------
-- Table structure for room
-- ----------------------------
DROP TABLE IF EXISTS `room`;
CREATE TABLE `room`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '房间ID',
  `room_number` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '房间号',
  `room_type` int NULL DEFAULT NULL COMMENT '房间类型',
  `total_beds` tinyint UNSIGNED NOT NULL DEFAULT 1 COMMENT '总床位数',
  `available_beds` tinyint UNSIGNED NOT NULL DEFAULT 1 COMMENT '可用床位数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `floor` int UNSIGNED NULL DEFAULT NULL COMMENT '所属楼层',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `f`(`floor` ASC, `room_number` ASC) USING BTREE,
  CONSTRAINT `rr` FOREIGN KEY (`floor`) REFERENCES `floor` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 55 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '房间信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of room
-- ----------------------------
INSERT INTO `room` VALUES (21, 'A101', 1, 3, 2, '2005-10-12 22:04:12', 21);
INSERT INTO `room` VALUES (22, 'A201', 1, 3, 2, '2008-08-18 09:21:38', 22);
INSERT INTO `room` VALUES (23, 'A301', 1, 1, 0, '2016-07-09 04:19:33', 23);
INSERT INTO `room` VALUES (24, 'A401', 1, 3, 3, '2012-12-30 11:41:48', 24);
INSERT INTO `room` VALUES (25, 'A501', 1, 3, 3, '2020-07-07 18:59:18', 25);
INSERT INTO `room` VALUES (26, 'A601', 1, 3, 3, '2022-07-13 19:29:20', 26);
INSERT INTO `room` VALUES (27, 'A701', 1, 2, 0, '2000-06-01 09:09:56', 27);
INSERT INTO `room` VALUES (28, 'A801', 1, 2, 1, '2007-06-13 16:19:34', 28);
INSERT INTO `room` VALUES (29, 'A901', 1, 4, 4, '2015-09-03 10:50:11', 29);
INSERT INTO `room` VALUES (30, 'A1001', 1, 3, 3, '2006-12-24 14:22:45', 30);
INSERT INTO `room` VALUES (41, 'A102', 1, 1, 0, '2025-06-08 11:06:33', 21);
INSERT INTO `room` VALUES (42, 'A202', NULL, 2, 2, '2025-06-08 12:49:25', 22);
INSERT INTO `room` VALUES (43, 'A302', NULL, 1, 1, '2025-06-08 12:49:51', 23);
INSERT INTO `room` VALUES (44, 'A402', NULL, 3, 3, '2025-06-08 12:49:58', 24);
INSERT INTO `room` VALUES (45, 'A502', NULL, 4, 4, '2025-06-08 12:50:05', 25);
INSERT INTO `room` VALUES (46, 'A602', NULL, 1, 1, '2025-06-08 12:50:14', 26);
INSERT INTO `room` VALUES (47, 'A702', NULL, 2, 2, '2025-06-08 12:50:24', 27);
INSERT INTO `room` VALUES (48, 'A802', NULL, 1, 1, '2025-06-08 12:50:40', 28);
INSERT INTO `room` VALUES (49, 'A902', NULL, 3, 3, '2025-06-08 12:50:49', 29);
INSERT INTO `room` VALUES (50, 'A1002', NULL, 4, 4, '2025-06-08 12:51:04', 30);
INSERT INTO `room` VALUES (51, 'A103', NULL, 3, 3, '2025-06-08 12:55:37', 21);
INSERT INTO `room` VALUES (52, 'A104', NULL, 2, 1, '2025-06-08 12:55:44', 21);
INSERT INTO `room` VALUES (53, 'A203', NULL, 1, 1, '2025-06-08 12:56:03', 22);
INSERT INTO `room` VALUES (54, 'A204', NULL, 3, 3, '2025-06-08 12:56:12', 22);

SET FOREIGN_KEY_CHECKS = 1;
