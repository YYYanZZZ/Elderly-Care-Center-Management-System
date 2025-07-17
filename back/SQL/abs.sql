/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80400 (8.4.0)
 Source Host           : localhost:3306
 Source Schema         : abs

 Target Server Type    : MySQL
 Target Server Version : 80400 (8.4.0)
 File Encoding         : 65001

 Date: 07/07/2025 16:42:09
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for check_in_record
-- ----------------------------
DROP TABLE IF EXISTS `check_in_record`;
CREATE TABLE `check_in_record`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `customer_id` int UNSIGNED NOT NULL,
  `check_in_time` datetime NULL DEFAULT NULL,
  `contract_end_time` datetime NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `cutomer_id`(`customer_id` ASC) USING BTREE,
  CONSTRAINT `cutomer_id` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 74 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of check_in_record
-- ----------------------------
INSERT INTO `check_in_record` VALUES (64, 1, '2025-06-03 13:02:38', '2025-06-17 00:00:00', '2025-06-08 13:02:43');
INSERT INTO `check_in_record` VALUES (65, 85, '2025-06-08 05:07:07', '2025-06-29 16:00:00', '2025-06-08 13:07:24');
INSERT INTO `check_in_record` VALUES (66, 86, '2025-06-11 13:10:11', '2025-08-10 13:10:14', '2025-06-08 13:10:19');
INSERT INTO `check_in_record` VALUES (67, 87, '2025-06-09 16:00:00', '2025-06-29 16:00:00', '2025-06-08 13:34:11');
INSERT INTO `check_in_record` VALUES (69, 89, '2025-06-13 10:03:24', '2025-07-01 00:00:00', '2025-06-13 10:03:30');
INSERT INTO `check_in_record` VALUES (71, 91, '2025-06-29 16:00:00', '2026-06-29 16:00:00', '2025-06-16 21:45:50');
INSERT INTO `check_in_record` VALUES (72, 92, '2025-07-30 16:00:00', '2026-07-30 16:00:00', '2025-07-01 10:26:19');
INSERT INTO `check_in_record` VALUES (73, 93, '2025-07-26 16:00:00', '2025-07-31 00:00:00', '2025-07-01 10:28:19');

-- ----------------------------
-- Table structure for check_out_apply
-- ----------------------------
DROP TABLE IF EXISTS `check_out_apply`;
CREATE TABLE `check_out_apply`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `customer_id` int UNSIGNED NULL DEFAULT NULL,
  `caregiver_id` int UNSIGNED NULL DEFAULT NULL,
  `out_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `apply_time` datetime NULL DEFAULT NULL,
  `approve_status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `approve_time` datetime NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `approve_user_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `is_confirmed` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `is_back` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `caregiverid`(`caregiver_id` ASC) USING BTREE,
  INDEX `customerid`(`customer_id` ASC) USING BTREE,
  CONSTRAINT `caregiverid` FOREIGN KEY (`caregiver_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `customerid` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of check_out_apply
-- ----------------------------
INSERT INTO `check_out_apply` VALUES (5, 87, 1, '保留床位', '出去旅游一年', '2025-06-08 13:39:51', '通过', '2025-06-08 13:41:06', '注意安全', '王大锤', '确认', '是');
INSERT INTO `check_out_apply` VALUES (9, 86, 18, '正常退住', '先走了', '2025-06-16 20:52:34', '通过', '2025-06-16 20:56:47', '123', '王大锤', NULL, NULL);
INSERT INTO `check_out_apply` VALUES (12, 91, 4, '保留床位', '123', '2025-07-01 21:35:54', '通过', '2025-07-02 09:54:27', '可以', '威龙', '确认', '是');
INSERT INTO `check_out_apply` VALUES (13, 91, 4, '保留床位', '出去一下', '2025-07-07 14:44:23', '通过', '2025-07-07 14:44:31', '', '威龙', '确认', NULL);

-- ----------------------------
-- Table structure for customer
-- ----------------------------
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '身份证号',
  `gender` enum('男','女') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '性别',
  `age` int NOT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `family_contact` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `bed_id` int UNSIGNED NULL DEFAULT NULL,
  `caregiver_id` int UNSIGNED NULL DEFAULT NULL,
  `is_care` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `updata_time` datetime NULL DEFAULT NULL,
  `blood_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id` DESC) USING BTREE,
  INDEX `caregiver`(`caregiver_id` ASC) USING BTREE,
  INDEX `bed`(`bed_id` ASC) USING BTREE,
  CONSTRAINT `bed` FOREIGN KEY (`bed_id`) REFERENCES `abs-2`.`bed` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `caregiver` FOREIGN KEY (`caregiver_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 94 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of customer
-- ----------------------------
INSERT INTO `customer` VALUES (93, '123123', '123123', '男', 55, '18746188823', '1231231111', 8, NULL, '否', '在住', '2025-07-01 10:28:19', NULL, 'A型');
INSERT INTO `customer` VALUES (92, '111111111', '1111', '男', 55, '11111111111111', '11111111', 3, NULL, '否', '在住', '2025-07-01 10:26:19', NULL, 'B型');
INSERT INTO `customer` VALUES (91, '王叔', '23123123123123123', '男', 55, '1233333333333', '1233333333333', 52, 4, '是', '在住', '2025-06-16 21:45:50', '2025-07-07 15:23:36', 'A型');
INSERT INTO `customer` VALUES (89, '王大妈', '22333132232', '女', 79, '111', '222', 7, 4, '是', '在住', NULL, '2025-06-16 20:49:11', 'B型');
INSERT INTO `customer` VALUES (87, '张大爷', '230181197002014312', '男', 55, '123223123213', '111111111123343', 28, 4, '是', '在住', '2025-06-08 13:34:11', '2025-07-07 13:32:58', 'B型');
INSERT INTO `customer` VALUES (86, '张大娘', '222111158802123557', '女', 66, '10252230212', '10252245369', NULL, NULL, '否', '正常退住', '2025-06-08 13:09:49', '2025-06-16 20:56:47', 'O型');
INSERT INTO `customer` VALUES (85, '李叔叔', '210111195606091212', '男', 59, '17545520212', '17522551122', 2, 4, '是', '外出', '2025-06-08 13:07:24', '2025-06-12 11:34:10', 'AB型');
INSERT INTO `customer` VALUES (1, '张阿姨', '230111195502124713', '女', 83, '13800001212', '17502120212', 1, 4, '否', '在住', '2025-06-08 13:01:04', '2025-07-01 20:58:27', 'A型');

-- ----------------------------
-- Table structure for go_out_play
-- ----------------------------
DROP TABLE IF EXISTS `go_out_play`;
CREATE TABLE `go_out_play`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `customer_id` int UNSIGNED NOT NULL,
  `caregiver_id` int UNSIGNED NULL DEFAULT NULL,
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `go_out_time` datetime NULL DEFAULT NULL,
  `expected_return_time` datetime NULL DEFAULT NULL,
  `apply_time` datetime NULL DEFAULT NULL,
  `approve_status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `approve_time` datetime NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `approve_user_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `comeback_time` datetime NULL DEFAULT NULL,
  `is_confirmed` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `customer_id`(`customer_id` ASC) USING BTREE,
  INDEX `caregiver_id`(`caregiver_id` ASC) USING BTREE,
  CONSTRAINT `caregiver_id` FOREIGN KEY (`caregiver_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `customer_id` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of go_out_play
-- ----------------------------
INSERT INTO `go_out_play` VALUES (9, 89, 4, '出去玩', '2025-06-16 12:48:32', '2025-06-29 16:00:00', '2025-07-01 21:21:48', '通过', '2025-06-16 20:49:11', '12321', '113', '2025-07-29 16:00:00', '确认');
INSERT INTO `go_out_play` VALUES (10, 1, 4, '123', '2025-06-16 12:54:29', '2025-06-29 16:00:00', '2025-07-01 21:21:56', '通过', '2025-07-01 20:47:26', '可以', '威龙', '2025-07-30 16:00:00', '确认');
INSERT INTO `go_out_play` VALUES (13, 91, 4, '溜达一下', '2025-07-01 13:31:12', '2025-07-30 16:00:00', '2025-07-01 21:32:29', '通过', '2025-07-01 21:31:59', '', '威龙', '2025-07-30 16:00:00', '确认');
INSERT INTO `go_out_play` VALUES (14, 91, 4, '想出去看孙子', '2025-07-07 06:08:42', '2025-07-15 16:01:00', '2025-07-07 14:27:26', '通过', '2025-07-07 14:10:00', '', '威龙', '2025-07-21 16:00:00', '确认');
INSERT INTO `go_out_play` VALUES (15, 91, 4, '123', '2025-07-07 06:17:32', '2025-07-29 16:00:02', '2025-07-07 14:17:42', '待审核', NULL, '', NULL, NULL, NULL);

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` tinyint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` enum('admin','caregiver','personnel','reception','daily') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `description` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `role_name`(`role_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 'admin', '系统管理员，拥有所有权限');
INSERT INTO `role` VALUES (2, 'caregiver', '健康管家，负责日常护理');
INSERT INTO `role` VALUES (3, 'personnel', '人事经理');
INSERT INTO `role` VALUES (4, 'reception', '客户接待员');
INSERT INTO `role` VALUES (5, 'daily', '日常主管');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号',
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `real_name` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号（护工必填）',
  `role_id` tinyint UNSIGNED NOT NULL COMMENT '角色ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `role_id`(`role_id` ASC) USING BTREE,
  CONSTRAINT `user_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `user_chk_1` CHECK ((`role_id` <> 2) or (`phone` is not null))
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'admin', '系统管理员', '17545580212', 1, '2025-06-04 10:01:55');
INSERT INTO `user` VALUES (2, 'admin1', 'admin1', '管理员1', '1111', 1, '2025-06-04 10:01:55');
INSERT INTO `user` VALUES (3, 'admin2', 'admin2', '管理员2', NULL, 1, '2025-06-04 10:01:55');
INSERT INTO `user` VALUES (4, 'wuwei', '789012', '吴伟', '13517178907', 2, '2025-06-04 10:01:55');
INSERT INTO `user` VALUES (5, 'Ku Wai Lam', 'uDPEWYIY1C', '馬世榮', '109475924', 1, '2009-01-31 11:57:33');
INSERT INTO `user` VALUES (6, 'Li Xiuying', 'rwvcDb4Rk9', '鐘永權', '16197328037', 1, '2000-02-10 08:42:09');
INSERT INTO `user` VALUES (7, 'Kong Chun Yu', 'M4AhaCS52L', '邵明詩', '15206473503', 2, '2018-03-22 13:08:38');
INSERT INTO `user` VALUES (8, 'Liu Yunxi', '5noHrC7DcN', '郭俊宇', '7690149090', 1, '2000-05-30 17:22:05');
INSERT INTO `user` VALUES (9, 'Ando Takuya', 'bSHqXLKlBz', '田村蒼士', '76904068942', 1, '2000-10-10 16:48:20');
INSERT INTO `user` VALUES (11, 'Hao Xiuying', 'lnQmg2Iyux', '袁詩涵', '13584545546', 2, '2004-12-06 10:02:29');
INSERT INTO `user` VALUES (12, 'Jiang Jiehong', 'zDYveooVn5', '熊嘉伦', '17556407386', 2, '2018-05-07 19:54:41');
INSERT INTO `user` VALUES (13, 'Wu Yuning', 'SJUpHFc589', '苏云熙', '7696693913', 1, '2019-02-10 13:34:44');
INSERT INTO `user` VALUES (14, 'Liao Rui', 'ucrWiqacDm', '金子大地', '108771748', 2, '2005-07-21 22:19:41');
INSERT INTO `user` VALUES (17, '111111111', '1111111111111111', '11111111111111', '1111111111111111111', 2, '2025-06-07 19:11:07');
INSERT INTO `user` VALUES (18, 'super', '123456', '散客管家', '1444565322', 2, '2025-06-16 10:35:34');
INSERT INTO `user` VALUES (19, 'personal', '123456', '王大锤', '17545580312', 3, '2025-07-01 13:34:47');
INSERT INTO `user` VALUES (20, '23789712', '123456', '乌鲁鲁', '17545561222', 3, '2025-07-01 14:17:33');
INSERT INTO `user` VALUES (21, 'front', '123456', '威龙', '17545583221', 4, '2025-07-01 17:31:12');
INSERT INTO `user` VALUES (22, 'daily', '123456', '蝰蛇', '17545582656', 5, '2025-07-01 17:49:36');

SET FOREIGN_KEY_CHECKS = 1;
