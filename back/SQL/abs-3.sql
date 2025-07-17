/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80400 (8.4.0)
 Source Host           : localhost:3306
 Source Schema         : abs-3

 Target Server Type    : MySQL
 Target Server Version : 80400 (8.4.0)
 File Encoding         : 65001

 Date: 07/07/2025 16:42:24
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for care_record
-- ----------------------------
DROP TABLE IF EXISTS `care_record`;
CREATE TABLE `care_record`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `caregiver_id` int UNSIGNED NULL DEFAULT NULL,
  `record_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `care_start_time` datetime NULL DEFAULT NULL,
  `care_end_time` datetime NULL DEFAULT NULL,
  `detail_id` int UNSIGNED NULL DEFAULT NULL,
  `quantity` int UNSIGNED NULL DEFAULT NULL,
  `customer_id` int UNSIGNED NULL DEFAULT NULL,
  `mark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `is_deleted` int NULL DEFAULT NULL COMMENT '0没删 1删了',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `aaaaaaaabc`(`caregiver_id` ASC) USING BTREE,
  INDEX `aaaaaaaaaa`(`detail_id` ASC) USING BTREE,
  INDEX `bbbbbb`(`customer_id` ASC) USING BTREE,
  CONSTRAINT `aaaaaaaabc` FOREIGN KEY (`caregiver_id`) REFERENCES `abs`.`user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `bbbbbb` FOREIGN KEY (`customer_id`) REFERENCES `abs`.`customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of care_record
-- ----------------------------
INSERT INTO `care_record` VALUES (1, 4, '30min', '2025-06-09 20:11:17', '2025-06-30 20:11:20', 11, 1, 87, '老人挺好的', 0);
INSERT INTO `care_record` VALUES (7, 4, '2.0小时', '2025-06-11 14:07:56', '2025-06-11 16:07:56', 15, 2, 1, '两小时两次', 0);
INSERT INTO `care_record` VALUES (8, 4, '1.0小时', '2025-06-11 17:12:31', '2025-06-11 18:12:31', 16, 1, 1, '', 1);
INSERT INTO `care_record` VALUES (9, 18, '24.0小时', '2025-06-15 00:00:00', '2025-06-16 00:00:00', 19, 1, 85, '', 0);

-- ----------------------------
-- Table structure for client_additional_project
-- ----------------------------
DROP TABLE IF EXISTS `client_additional_project`;
CREATE TABLE `client_additional_project`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `customer_id` int UNSIGNED NULL DEFAULT NULL,
  `project_id` int UNSIGNED NULL DEFAULT NULL,
  `quantity` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `start_date` datetime NULL DEFAULT NULL,
  `end_date` datetime NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `cccc`(`customer_id` ASC) USING BTREE,
  INDEX `aaaaaaaa`(`project_id` ASC) USING BTREE,
  CONSTRAINT `aaaaaaaa` FOREIGN KEY (`project_id`) REFERENCES `nursing_project` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `cccc` FOREIGN KEY (`customer_id`) REFERENCES `abs`.`customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of client_additional_project
-- ----------------------------
INSERT INTO `client_additional_project` VALUES (6, 87, 4, '5', '2025-06-11 00:00:00', '2025-06-30 00:00:00', '启用', '2025-06-09 14:12:29', NULL);
INSERT INTO `client_additional_project` VALUES (7, 85, 4, '1', '2025-06-09 00:00:00', '2025-06-29 00:00:00', '启用', '2025-06-09 14:48:05', NULL);

-- ----------------------------
-- Table structure for client_nursing_config
-- ----------------------------
DROP TABLE IF EXISTS `client_nursing_config`;
CREATE TABLE `client_nursing_config`  (
  `customer_id` int UNSIGNED NULL DEFAULT NULL,
  `level_id` int UNSIGNED NULL DEFAULT NULL,
  `start_date` datetime NULL DEFAULT NULL,
  `end_date` datetime NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `c`(`customer_id` ASC) USING BTREE,
  INDEX `ll`(`level_id` ASC) USING BTREE,
  CONSTRAINT `c` FOREIGN KEY (`customer_id`) REFERENCES `abs`.`customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `ll` FOREIGN KEY (`level_id`) REFERENCES `nursing_level` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of client_nursing_config
-- ----------------------------
INSERT INTO `client_nursing_config` VALUES (86, 3, '2025-06-01 11:19:18', '2025-06-09 00:22:47', '2025-06-09 00:22:52', 4);
INSERT INTO `client_nursing_config` VALUES (87, 5, '2025-06-03 00:00:00', '2025-06-16 00:00:00', '2025-06-10 22:34:16', 10);

-- ----------------------------
-- Table structure for client_project_detail
-- ----------------------------
DROP TABLE IF EXISTS `client_project_detail`;
CREATE TABLE `client_project_detail`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `customer_id` int UNSIGNED NULL DEFAULT NULL,
  `project_id` int UNSIGNED NULL DEFAULT NULL,
  `level_id` int UNSIGNED NULL DEFAULT NULL,
  `quantity` int NULL DEFAULT NULL,
  `start_date` datetime NULL DEFAULT NULL,
  `end_date` datetime NULL DEFAULT NULL,
  `is_deleted` int NULL DEFAULT 0 COMMENT '0没删 1删了',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `cccccc`(`customer_id` ASC) USING BTREE,
  INDEX `ccccccccc`(`project_id` ASC) USING BTREE,
  INDEX `aaaaaaaaaaa`(`level_id` ASC) USING BTREE,
  CONSTRAINT `aaaaaaaaaaa` FOREIGN KEY (`level_id`) REFERENCES `nursing_level` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `cccccc` FOREIGN KEY (`customer_id`) REFERENCES `abs`.`customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `ccccccccc` FOREIGN KEY (`project_id`) REFERENCES `nursing_project` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 28 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of client_project_detail
-- ----------------------------
INSERT INTO `client_project_detail` VALUES (15, 1, 4, 2, 44, '2025-06-09 12:17:51', '2025-06-30 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (16, 1, 3, 2, 3, '2025-06-09 12:17:51', '2025-06-30 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (17, 1, 2, 2, 8, '2025-06-10 19:46:33', '2025-06-30 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (18, 1, 1, 2, 10, '2025-06-10 19:48:03', '2025-06-30 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (19, 85, 1, 5, 1, '2025-06-01 00:00:00', '2025-07-31 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (20, 87, 3, 5, 22, '2025-06-03 00:00:00', '2025-07-02 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (21, 87, 1, 5, 5, '2025-06-03 00:00:00', '2025-06-30 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (22, 87, 2, 3, 1, '2025-06-10 22:32:51', '2025-06-30 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (23, 85, 3, 5, 2, '2025-06-01 00:00:00', '2025-07-31 00:00:00', 0);
INSERT INTO `client_project_detail` VALUES (24, 87, 4, 5, 5, NULL, '2025-06-30 00:00:00', 1);
INSERT INTO `client_project_detail` VALUES (25, 87, 4, 5, 5, '2025-06-04 00:00:00', '2025-06-30 00:00:00', 0);

-- ----------------------------
-- Table structure for level_project
-- ----------------------------
DROP TABLE IF EXISTS `level_project`;
CREATE TABLE `level_project`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `level_id` int UNSIGNED NULL DEFAULT NULL,
  `project_id` int UNSIGNED NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `aaa`(`level_id` ASC) USING BTREE,
  INDEX `bbb`(`project_id` ASC) USING BTREE,
  CONSTRAINT `aaa` FOREIGN KEY (`level_id`) REFERENCES `nursing_level` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `bbb` FOREIGN KEY (`project_id`) REFERENCES `nursing_project` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of level_project
-- ----------------------------
INSERT INTO `level_project` VALUES (6, 3, 2, '2025-06-08 21:50:36');
INSERT INTO `level_project` VALUES (10, 3, 3, '2025-06-08 22:07:14');
INSERT INTO `level_project` VALUES (12, 2, 4, '2025-06-09 11:36:26');
INSERT INTO `level_project` VALUES (15, 2, 3, '2025-06-09 11:45:17');
INSERT INTO `level_project` VALUES (16, 5, 1, '2025-06-09 14:47:28');
INSERT INTO `level_project` VALUES (17, 5, 3, '2025-06-09 14:47:28');

-- ----------------------------
-- Table structure for nursing_level
-- ----------------------------
DROP TABLE IF EXISTS `nursing_level`;
CREATE TABLE `nursing_level`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `level_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '护理级别名称（如 “一级护理”）',
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '状态（停用，启用）',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `is_deleted` int NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of nursing_level
-- ----------------------------
INSERT INTO `nursing_level` VALUES (2, '二级护理', '停用', '2025-06-08 19:01:52', '2025-06-17 10:41:05', 0);
INSERT INTO `nursing_level` VALUES (3, '一级护理', '启用', '2025-06-10 19:30:35', '2025-06-08 19:30:38', 0);
INSERT INTO `nursing_level` VALUES (4, '三级护理', '启用', '2025-06-08 19:35:49', '2025-06-08 19:35:49', 0);
INSERT INTO `nursing_level` VALUES (5, '四级护理', '启用', '2025-06-09 14:47:23', '2025-06-09 14:47:23', 0);
INSERT INTO `nursing_level` VALUES (8, '五级护理', '启用', '2025-07-01 10:05:12', '2025-07-01 10:05:12', 0);

-- ----------------------------
-- Table structure for nursing_project
-- ----------------------------
DROP TABLE IF EXISTS `nursing_project`;
CREATE TABLE `nursing_project`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '项目名称',
  `price` decimal(10, 2) NULL DEFAULT NULL,
  `execution_cycle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '执行周期（如 “每天”“每周”）',
  `execution_times` int NULL DEFAULT NULL COMMENT '每日 / 周执行次数',
  `status` varchar(1100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '状态（停用，启用）',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `is_deleted` int NULL DEFAULT NULL COMMENT '0是没删除 1是删除了',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of nursing_project
-- ----------------------------
INSERT INTO `nursing_project` VALUES (1, '吸氧', 50.00, '每小时', 1, '启用', '2025-06-08 19:53:34', '2025-07-01 09:58:49', 0);
INSERT INTO `nursing_project` VALUES (2, '电击', 100.00, '每小时', 1, '启用', '2025-06-08 20:35:31', '2025-06-08 20:35:34', 0);
INSERT INTO `nursing_project` VALUES (3, '推拿', 120.00, '每天', 1, '启用', '2025-06-08 21:35:48', '2025-06-08 21:35:51', 0);
INSERT INTO `nursing_project` VALUES (4, '针灸', 200.00, '每周', 1, '启用', '2025-06-08 22:07:42', '2025-06-08 22:07:42', 0);
INSERT INTO `nursing_project` VALUES (5, '按摩', 89.00, '每周', 1, '启用', '2025-07-01 09:59:03', '2025-07-01 09:59:12', 0);
INSERT INTO `nursing_project` VALUES (6, '1111111', 111.00, '每天', 111, '启用', '2025-07-01 09:59:27', '2025-07-01 09:59:27', 1);
INSERT INTO `nursing_project` VALUES (7, '22', 222.00, '每周', 1111, '启用', '2025-07-01 11:14:49', '2025-07-01 11:14:49', 1);

SET FOREIGN_KEY_CHECKS = 1;
