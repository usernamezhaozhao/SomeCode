/*
 Navicat Premium Data Transfer

 Source Server         : 俺自己
 Source Server Type    : MySQL
 Source Server Version : 80023 (8.0.23)
 Source Host           : localhost:3306
 Source Schema         : exam_system

 Target Server Type    : MySQL
 Target Server Version : 80023 (8.0.23)
 File Encoding         : 65001

 Date: 03/03/2026 14:21:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for jwt_users
-- ----------------------------
DROP TABLE IF EXISTS `jwt_users`;
CREATE TABLE `jwt_users`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'USER',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3022 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of jwt_users
-- ----------------------------
INSERT INTO `jwt_users` VALUES (3002, '张三', '123456', 'zhangsan@example.com', 'ADMIN', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3003, '李四', '123456', 'lisi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3004, '王五', '123456', 'wangwu@example.com', 'ADMIN', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3005, '赵六', '123456', 'zhaoliu@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3006, '陈七', '123456', 'chenqi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3007, '刘八', '123456', 'liuba@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3008, '周九', '123456', 'zhoujiu@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3009, '吴十', '123456', 'wushi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3010, '孙一一', '123456', 'sunyiyi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3011, '黄二', '123456', 'huanger@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3012, '朱三', '123456', 'zhusan@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3013, '秦四', '123456', 'qinsi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3014, '尤五', '123456', 'youwu@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3015, '许六', '123456', 'xuliu@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3016, '何七', '123456', 'heqi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3017, '吕八', '123456', 'lvba@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3018, '施九', '123456', 'shijiu@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3019, '张二十', '123456', 'zhangershi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3020, '李十一', '123456', 'lishiyi@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');
INSERT INTO `jwt_users` VALUES (3021, '王十二', '123456', 'wangshier@example.com', 'USER', '2026-03-03 13:22:28', '2026-03-03 14:20:35');

SET FOREIGN_KEY_CHECKS = 1;
