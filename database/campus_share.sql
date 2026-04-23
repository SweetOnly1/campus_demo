/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306_1
 Source Server Type    : MySQL
 Source Server Version : 80036 (8.0.36)
 Source Host           : localhost:3306
 Source Schema         : campus_share

 Target Server Type    : MySQL
 Target Server Version : 80036 (8.0.36)
 File Encoding         : 65001

 Date: 18/04/2026 22:23:52
*/

-- ============================================================================
-- Cross-machine deployment notes:
-- 1) Import this file directly in MySQL 8.0+.
-- 2) This script only restores database records. Item images are stored on disk.
--    You must also copy uploaded files to the new machine:
--    - backend/uploads/items
--    - uploads/items
-- 3) Keep backend app.file-storage.public-base-path as /uploads/items/.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `campus_share`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE `campus_share`;

SET NAMES utf8mb4;
SET @OLD_UNIQUE_CHECKS = @@UNIQUE_CHECKS;
SET @OLD_FOREIGN_KEY_CHECKS = @@FOREIGN_KEY_CHECKS;
SET @OLD_SQL_NOTES = @@SQL_NOTES;
SET UNIQUE_CHECKS = 0;
SET FOREIGN_KEY_CHECKS = 0;
SET SQL_NOTES = 0;

-- ----------------------------
-- Table structure for activities
-- ----------------------------
DROP TABLE IF EXISTS `activities`;
CREATE TABLE `activities`  (
  `activity_id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `activity_description` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `teacher_id` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`activity_id`) USING BTREE,
  INDEX `idx_activities_teacher_created`(`teacher_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_activities_dates`(`start_date` ASC, `end_date` ASC) USING BTREE,
  CONSTRAINT `fk_activities_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_activities_date` CHECK (`end_date` >= `start_date`)
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of activities
-- ----------------------------
INSERT INTO `activities` VALUES (2, '春季爱心相赠周', '面向全校征集可捐赠学习生活物资。', '2026-04-18', '2026-05-02', 6, '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `activities` VALUES (3, '毕业季物资传递计划', '毕业生将闲置物资传递给低年级同学。', '2026-04-19', '2026-05-09', 7, '2026-04-18 19:21:14', '2026-04-18 19:21:14');

-- ----------------------------
-- Table structure for activity_donations
-- ----------------------------
DROP TABLE IF EXISTS `activity_donations`;
CREATE TABLE `activity_donations`  (
  `donation_id` bigint NOT NULL AUTO_INCREMENT,
  `activity_id` bigint NOT NULL,
  `student_user_id` bigint NOT NULL,
  `donation_item_name` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `donation_description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `contact_info` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `donation_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'SUBMITTED',
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`donation_id`) USING BTREE,
  INDEX `idx_activity_donations_activity_time`(`activity_id` ASC, `submitted_at` ASC) USING BTREE,
  INDEX `idx_activity_donations_student_time`(`student_user_id` ASC, `submitted_at` ASC) USING BTREE,
  CONSTRAINT `fk_activity_donations_activity` FOREIGN KEY (`activity_id`) REFERENCES `activities` (`activity_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_activity_donations_student` FOREIGN KEY (`student_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of activity_donations
-- ----------------------------
INSERT INTO `activity_donations` VALUES (2, 2, 13, '12', '12', '12', 'SUBMITTED', '2026-04-18 11:53:38', '2026-04-18 11:53:38');
INSERT INTO `activity_donations` VALUES (3, 2, 2, '12', '12', '12', 'ACCEPTED', '2026-04-18 12:01:01', '2026-04-18 12:02:26');

-- ----------------------------
-- Table structure for activity_items
-- ----------------------------
DROP TABLE IF EXISTS `activity_items`;
CREATE TABLE `activity_items`  (
  `activity_id` bigint NOT NULL,
  `item_id` bigint NOT NULL,
  PRIMARY KEY (`activity_id`, `item_id`) USING BTREE,
  INDEX `idx_activity_items_item`(`item_id` ASC) USING BTREE,
  CONSTRAINT `fk_activity_items_activity` FOREIGN KEY (`activity_id`) REFERENCES `activities` (`activity_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_activity_items_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of activity_items
-- ----------------------------
INSERT INTO `activity_items` VALUES (2, 2);
INSERT INTO `activity_items` VALUES (3, 4);
INSERT INTO `activity_items` VALUES (3, 5);
INSERT INTO `activity_items` VALUES (3, 6);
INSERT INTO `activity_items` VALUES (2, 12);
INSERT INTO `activity_items` VALUES (2, 13);

-- ----------------------------
-- Table structure for chat_messages
-- ----------------------------
DROP TABLE IF EXISTS `chat_messages`;
CREATE TABLE `chat_messages`  (
  `chat_message_id` bigint NOT NULL AUTO_INCREMENT,
  `item_id` bigint NULL DEFAULT NULL,
  `sender_user_id` bigint NOT NULL,
  `recipient_user_id` bigint NOT NULL,
  `message_content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`chat_message_id`) USING BTREE,
  INDEX `idx_chat_messages_pair_time`(`sender_user_id` ASC, `recipient_user_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_chat_messages_item_time`(`item_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_chat_messages_recipient_time`(`recipient_user_id` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_chat_messages_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chat_messages_recipient` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chat_messages_sender` FOREIGN KEY (`sender_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_messages
-- ----------------------------
INSERT INTO `chat_messages` VALUES (1, 10, 2, 12, '你好', '2026-04-18 11:30:00');
INSERT INTO `chat_messages` VALUES (2, 10, 2, 12, '你好', '2026-04-18 11:38:06');
INSERT INTO `chat_messages` VALUES (3, 4, 2, 9, '你好', '2026-04-18 11:38:17');
INSERT INTO `chat_messages` VALUES (4, 11, 2, 13, '你好', '2026-04-18 11:46:31');
INSERT INTO `chat_messages` VALUES (5, 11, 2, 13, '你好', '2026-04-18 11:52:57');
INSERT INTO `chat_messages` VALUES (6, 10, 13, 12, '你好', '2026-04-18 11:55:26');
INSERT INTO `chat_messages` VALUES (7, 10, 13, 12, '哇', '2026-04-18 11:55:34');
INSERT INTO `chat_messages` VALUES (8, 10, 12, 2, '你好啊', '2026-04-18 12:00:22');

-- ----------------------------
-- Table structure for claims
-- ----------------------------
DROP TABLE IF EXISTS `claims`;
CREATE TABLE `claims`  (
  `claim_id` bigint NOT NULL AUTO_INCREMENT,
  `item_id` bigint NOT NULL,
  `requester_id` bigint NOT NULL,
  `request_note` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `claim_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`claim_id`) USING BTREE,
  INDEX `idx_claims_requester_created`(`requester_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_claims_owner_lookup`(`item_id` ASC, `claim_status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_claims_item_requester_status`(`item_id` ASC, `requester_id` ASC, `claim_status` ASC) USING BTREE,
  CONSTRAINT `fk_claims_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_claims_requester` FOREIGN KEY (`requester_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of claims
-- ----------------------------
INSERT INTO `claims` VALUES (1, 2, 13, '我想申请：全新水彩套装', 'PENDING', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `claims` VALUES (2, 4, 13, '我想申请：台灯', 'PENDING', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `claims` VALUES (3, 6, 13, '我想申请：羽毛球拍', 'PENDING', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `claims` VALUES (4, 12, 13, '我想申请：九成新高数教材', 'PENDING', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `claims` VALUES (5, 13, 13, '我想申请：实验护目镜', 'PENDING', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `claims` VALUES (8, 10, 1, '12', 'APPROVED', '2026-04-18 12:15:12', '2026-04-18 12:15:45');

-- ----------------------------
-- Table structure for flyway_schema_history
-- ----------------------------
DROP TABLE IF EXISTS `flyway_schema_history`;
CREATE TABLE `flyway_schema_history`  (
  `installed_rank` int NOT NULL,
  `version` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `script` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `checksum` int NULL DEFAULT NULL,
  `installed_by` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`) USING BTREE,
  INDEX `flyway_schema_history_s_idx`(`success` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of flyway_schema_history
-- ----------------------------
INSERT INTO `flyway_schema_history` VALUES (1, '7', '<< Flyway Baseline >>', 'BASELINE', '<< Flyway Baseline >>', NULL, 'root', '2026-04-18 13:49:50', 0, 1);
INSERT INTO `flyway_schema_history` VALUES (2, '8', 'activity donations and seed data', 'SQL', 'V8__activity_donations_and_seed_data.sql', -555742528, 'root', '2026-04-18 18:36:08', 59, 1);
INSERT INTO `flyway_schema_history` VALUES (3, '9', 'drop avatar column', 'SQL', 'V9__drop_avatar_column.sql', 568524708, 'root', '2026-04-18 20:41:18', 81, 1);
INSERT INTO `flyway_schema_history` VALUES (4, '10', 'add user reputation score', 'SQL', 'V10__add_user_reputation_score.sql', 1655461102, 'root', '2026-04-18 21:29:23', 65, 1);
INSERT INTO `flyway_schema_history` VALUES (5, '11', 'item category management', 'SQL', 'V11__item_category_management.sql', -2130149629, 'root', '2026-04-18 21:48:21', 62, 1);

-- ----------------------------
-- Table structure for item_categories
-- ----------------------------
DROP TABLE IF EXISTS `item_categories`;
CREATE TABLE `item_categories`  (
  `category_id` bigint NOT NULL AUTO_INCREMENT,
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`category_id`) USING BTREE,
  UNIQUE INDEX `uk_item_categories_name`(`category_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of item_categories
-- ----------------------------
INSERT INTO `item_categories` VALUES (1, '学习用品', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (2, '书籍资料', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (3, '生活用品', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (4, '体育器材', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (5, '电子设备', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (6, '服装鞋帽', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (7, '宿舍家电', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (8, '电子产品', '2026-04-18 21:48:21', '2026-04-18 21:48:21');
INSERT INTO `item_categories` VALUES (16, '运动器材', '2026-04-18 21:48:21', '2026-04-18 21:48:21');

-- ----------------------------
-- Table structure for item_messages
-- ----------------------------
DROP TABLE IF EXISTS `item_messages`;
CREATE TABLE `item_messages`  (
  `message_id` bigint NOT NULL AUTO_INCREMENT,
  `item_id` bigint NOT NULL,
  `sender_user_id` bigint NOT NULL,
  `message_content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`message_id`) USING BTREE,
  INDEX `idx_item_messages_item_time`(`item_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_item_messages_sender_time`(`sender_user_id` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_item_messages_item` FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_item_messages_sender` FOREIGN KEY (`sender_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of item_messages
-- ----------------------------
INSERT INTO `item_messages` VALUES (1, 2, 12, '请问全新水彩套装还在吗？', '2026-04-18 19:21:14');
INSERT INTO `item_messages` VALUES (2, 4, 12, '请问台灯还在吗？', '2026-04-18 19:21:14');
INSERT INTO `item_messages` VALUES (3, 6, 12, '请问羽毛球拍还在吗？', '2026-04-18 19:21:14');
INSERT INTO `item_messages` VALUES (4, 12, 12, '请问九成新高数教材还在吗？', '2026-04-18 19:21:14');
INSERT INTO `item_messages` VALUES (5, 13, 12, '请问实验护目镜还在吗？', '2026-04-18 19:21:14');
INSERT INTO `item_messages` VALUES (8, 17, 1, '12', '2026-04-18 12:22:51');

-- ----------------------------
-- Table structure for items
-- ----------------------------
DROP TABLE IF EXISTS `items`;
CREATE TABLE `items`  (
  `item_id` bigint NOT NULL AUTO_INCREMENT,
  `donor_id` bigint NOT NULL,
  `item_name` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `item_description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `pickup_location` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `item_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'AVAILABLE',
  `approval_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'APPROVED',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`item_id`) USING BTREE,
  INDEX `idx_items_status_created`(`item_status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_items_donor_created`(`donor_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_items_approval_status_created`(`approval_status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_items_status_approval_created`(`item_status` ASC, `approval_status` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_items_donor` FOREIGN KEY (`donor_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of items
-- ----------------------------
INSERT INTO `items` VALUES (2, 8, '全新水彩套装', '学习用品', '买重复了，完全未使用。', '/uploads/items/6ef6493b-e562-4c38-9c13-e42aa9bc1f24.webp', '3号宿舍楼', 'AVAILABLE', 'APPROVED', '2026-04-17 19:21:14', '2026-04-18 14:06:36');
INSERT INTO `items` VALUES (3, 8, '编程入门书', '书籍资料', '适合零基础，笔记较多。', '/uploads/items/f5b128d2-1fea-406e-95ce-b42c3585f78f.webp', '图书馆一层', 'AVAILABLE', 'APPROVED', '2026-04-09 19:21:14', '2026-04-18 14:11:04');
INSERT INTO `items` VALUES (4, 9, '台灯', '生活用品', '亮度正常，适合宿舍。', '/uploads/items/11c0405c-ef74-4705-84ec-096e59b104aa.webp', '5号宿舍楼', 'AVAILABLE', 'APPROVED', '2026-04-12 19:21:14', '2026-04-18 14:07:18');
INSERT INTO `items` VALUES (5, 9, '保温杯', '生活用品', '500ml，无漏水。', '/uploads/items/abc7f91d-2b34-4cbc-88ec-e36cf0fa5890.webp', '食堂东门', 'AVAILABLE', 'APPROVED', '2026-04-08 19:21:14', '2026-04-18 14:10:58');
INSERT INTO `items` VALUES (6, 10, '羽毛球拍', '体育器材', '成色较新，送一个球。', '/uploads/items/021ae664-5284-4a07-ad6f-d2fd60820eee.webp', '体育馆前台', 'AVAILABLE', 'APPROVED', '2026-04-13 19:21:14', '2026-04-18 14:07:13');
INSERT INTO `items` VALUES (7, 10, '瑜伽垫', '体育器材', '清洁后可直接使用。', '/uploads/items/d7609737-7c22-4f6d-bd3d-a43ebdcb14ca.webp', '体育馆东侧', 'OFF_SHELF', 'APPROVED', '2026-04-06 19:21:14', '2026-04-18 14:10:48');
INSERT INTO `items` VALUES (8, 11, '旧键盘', '电子设备', '机械键盘，个别键帽磨损。', '/uploads/items/c153c8e1-1a4e-472c-8e26-b4a34f319ff5.webp', '图书馆南门', 'RESERVED', 'APPROVED', '2026-04-11 19:21:14', '2026-04-18 14:11:17');
INSERT INTO `items` VALUES (9, 11, '蓝牙鼠标', '电子设备', '电池仓正常，连接稳定。', '/uploads/items/b556d74c-83a5-49a1-9d53-dfcf0392b158.webp', '信息楼一层', 'AVAILABLE', 'PENDING_APPROVAL', '2026-04-17 19:21:14', '2026-04-18 14:06:44');
INSERT INTO `items` VALUES (10, 12, '冬季外套', '服装鞋帽', '尺码L，保暖性好。', '/uploads/items/ded53481-5e5c-43ef-a18b-476988d1e00c.webp', '2号宿舍楼', 'DONATED', 'APPROVED', '2026-04-14 19:21:14', '2026-04-18 14:07:07');
INSERT INTO `items` VALUES (11, 13, '小风扇', '宿舍家电', '可正常使用，静音模式可用。', '/uploads/items/6493c828-8191-45cc-87b6-b53078e0ae73.webp', '1号宿舍楼', 'AVAILABLE', 'APPROVED', '2026-04-10 19:21:14', '2026-04-18 14:11:11');
INSERT INTO `items` VALUES (12, 6, '九成新高数教材', '书籍资料', '课程结束后闲置，适合大一使用。', '/uploads/items/23be02e8-8eef-4764-b20f-08185e5ff877.webp', '一教A座大厅', 'AVAILABLE', 'APPROVED', '2026-04-16 19:21:14', '2026-04-18 14:06:51');
INSERT INTO `items` VALUES (13, 7, '实验护目镜', '学习用品', '实验课备用，数量有限。', '/uploads/items/e3ce0048-4c7c-409d-9515-0fe04a67f65e.webp', '实验楼门口', 'AVAILABLE', 'APPROVED', '2026-04-15 19:21:14', '2026-04-18 14:06:59');
INSERT INTO `items` VALUES (17, 2, '键盘', '电子产品', '2', '/uploads/items/6caacc61-e18f-48a7-a9b9-21e1beaf5485.jpg', '2', 'AVAILABLE', 'APPROVED', '2026-04-18 12:22:16', '2026-04-18 12:22:39');

-- ----------------------------
-- Table structure for notifications
-- ----------------------------
DROP TABLE IF EXISTS `notifications`;
CREATE TABLE `notifications`  (
  `notification_id` bigint NOT NULL AUTO_INCREMENT,
  `recipient_user_id` bigint NOT NULL,
  `title` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `related_item_id` bigint NULL DEFAULT NULL,
  `related_claim_id` bigint NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`) USING BTREE,
  INDEX `idx_notifications_recipient_time`(`recipient_user_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_notifications_read`(`recipient_user_id` ASC, `is_read` ASC) USING BTREE,
  CONSTRAINT `fk_notifications_recipient` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notifications
-- ----------------------------
INSERT INTO `notifications` VALUES (1, 8, '有新的物品申请', '你的物品 全新水彩套装 收到新申请。', 0, 2, NULL, '2026-04-18 19:21:14');
INSERT INTO `notifications` VALUES (2, 9, '有新的物品申请', '你的物品 台灯 收到新申请。', 0, 4, NULL, '2026-04-18 19:21:14');
INSERT INTO `notifications` VALUES (3, 10, '有新的物品申请', '你的物品 羽毛球拍 收到新申请。', 0, 6, NULL, '2026-04-18 19:21:14');
INSERT INTO `notifications` VALUES (4, 6, '有新的物品申请', '你的物品 九成新高数教材 收到新申请。', 0, 12, NULL, '2026-04-18 19:21:14');
INSERT INTO `notifications` VALUES (5, 7, '有新的物品申请', '你的物品 实验护目镜 收到新申请。', 0, 13, NULL, '2026-04-18 19:21:14');
INSERT INTO `notifications` VALUES (8, 12, '新的物品申请', 'System Admin 申请了你的物品：冬季外套', 0, 10, 8, '2026-04-18 12:15:12');
INSERT INTO `notifications` VALUES (9, 1, '申请已通过', '你申请的物品 冬季外套 已通过，尽快联系发布者领取', 0, 10, 8, '2026-04-18 12:15:45');
INSERT INTO `notifications` VALUES (10, 1, '新的举报待处理', '123 提交了新举报，目标物品：全新水彩套装', 0, 2, NULL, '2026-04-18 13:11:42');
INSERT INTO `notifications` VALUES (11, 1, '新的举报待处理', '123 提交了新举报，目标用户：张老师', 0, NULL, NULL, '2026-04-18 13:11:51');
INSERT INTO `notifications` VALUES (12, 1, '新的举报待处理', '??E2E 提交了新举报，目标物品：键盘', 0, 17, NULL, '2026-04-18 13:18:41');
INSERT INTO `notifications` VALUES (13, 6, '举报处理结果', '你被举报的内容已由管理员处理，信誉分扣除 2 分，当前信誉分：98', 0, NULL, NULL, '2026-04-18 13:30:16');
INSERT INTO `notifications` VALUES (14, 2, '你的举报已处理', '你提交的举报（ID: 4）已被管理员处理', 0, NULL, NULL, '2026-04-18 13:30:16');

-- ----------------------------
-- Table structure for reports
-- ----------------------------
DROP TABLE IF EXISTS `reports`;
CREATE TABLE `reports`  (
  `report_id` bigint NOT NULL AUTO_INCREMENT,
  `reporter_user_id` bigint NOT NULL,
  `reported_user_id` bigint NULL DEFAULT NULL,
  `reported_item_id` bigint NULL DEFAULT NULL,
  `report_reason` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `report_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'UNRESOLVED',
  `resolution_note` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `resolved_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`report_id`) USING BTREE,
  INDEX `fk_reports_reported_user`(`reported_user_id` ASC) USING BTREE,
  INDEX `idx_reports_status_created`(`report_status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_reports_reporter_created`(`reporter_user_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_reports_item_created`(`reported_item_id` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_reports_reported_item` FOREIGN KEY (`reported_item_id`) REFERENCES `items` (`item_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_reports_reported_user` FOREIGN KEY (`reported_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_reports_reporter` FOREIGN KEY (`reporter_user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_reports_target` CHECK (((`reported_user_id` is not null) and (`reported_item_id` is null)) or ((`reported_user_id` is null) and (`reported_item_id` is not null)))
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reports
-- ----------------------------
INSERT INTO `reports` VALUES (1, 1, NULL, 2, '12', 'UNRESOLVED', NULL, '2026-04-18 12:59:30', NULL);
INSERT INTO `reports` VALUES (2, 2, NULL, 13, '12', 'UNRESOLVED', NULL, '2026-04-18 13:00:02', NULL);
INSERT INTO `reports` VALUES (3, 2, NULL, 2, '123', 'UNRESOLVED', NULL, '2026-04-18 13:11:42', NULL);
INSERT INTO `reports` VALUES (4, 2, 6, NULL, '123', 'RESOLVED', '后台已处理', '2026-04-18 13:11:51', '2026-04-18 13:30:16');
INSERT INTO `reports` VALUES (5, 15, NULL, 17, 'e2e????-???', 'RESOLVED', '后台已处理', '2026-04-18 13:18:41', '2026-04-18 13:20:03');

-- ----------------------------
-- Table structure for revoked_tokens
-- ----------------------------
DROP TABLE IF EXISTS `revoked_tokens`;
CREATE TABLE `revoked_tokens`  (
  `revoked_token_id` bigint NOT NULL AUTO_INCREMENT,
  `token_jti` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `user_id` bigint NOT NULL,
  `token_expires_at` datetime NOT NULL,
  `revoked_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`revoked_token_id`) USING BTREE,
  UNIQUE INDEX `token_jti`(`token_jti` ASC) USING BTREE,
  INDEX `fk_revoked_tokens_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_revoked_tokens_expire`(`token_expires_at` ASC) USING BTREE,
  CONSTRAINT `fk_revoked_tokens_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 36 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of revoked_tokens
-- ----------------------------
INSERT INTO `revoked_tokens` VALUES (10, 'a3eb3641-8509-43d4-bf7f-984adeb9d3c3', 12, '2026-04-18 13:47:01', '2026-04-18 11:47:07');
INSERT INTO `revoked_tokens` VALUES (11, 'ba494ea7-f557-41dc-8a77-d15b406ede27', 13, '2026-04-18 13:47:15', '2026-04-18 11:47:37');
INSERT INTO `revoked_tokens` VALUES (12, '9fefae05-33bd-4880-8b1f-6d49223061df', 2, '2026-04-18 13:47:41', '2026-04-18 11:48:13');
INSERT INTO `revoked_tokens` VALUES (13, '4e1dc918-2682-467e-be00-32a4f6665411', 13, '2026-04-18 13:48:29', '2026-04-18 11:52:41');
INSERT INTO `revoked_tokens` VALUES (14, '3fb80bee-a9d1-499c-8ce2-a8ba0c49d8c0', 2, '2026-04-18 13:52:44', '2026-04-18 11:53:00');
INSERT INTO `revoked_tokens` VALUES (15, 'f2af3333-08dd-40af-833a-6fcbec9377b6', 13, '2026-04-18 13:53:20', '2026-04-18 11:55:40');
INSERT INTO `revoked_tokens` VALUES (16, '37483c80-afe3-4c71-bb1a-b38987664b60', 12, '2026-04-18 13:55:52', '2026-04-18 11:56:29');
INSERT INTO `revoked_tokens` VALUES (17, 'af6c3e79-02c2-4499-9af0-ec1900fce5e0', 13, '2026-04-18 13:56:41', '2026-04-18 11:57:14');
INSERT INTO `revoked_tokens` VALUES (18, '44ce5643-7b22-44af-92ef-9b19ab8718c9', 12, '2026-04-18 13:57:33', '2026-04-18 12:00:27');
INSERT INTO `revoked_tokens` VALUES (19, '40f2f8f3-46d6-42f2-af91-5d5503c70077', 2, '2026-04-18 14:00:31', '2026-04-18 12:02:08');
INSERT INTO `revoked_tokens` VALUES (20, 'c25b7cda-4c19-43a4-8ec1-40af51fdd245', 6, '2026-04-18 14:02:16', '2026-04-18 12:02:53');
INSERT INTO `revoked_tokens` VALUES (21, '5665a34a-120d-42ed-85ab-48e577ee4fd5', 1, '2026-04-18 14:03:04', '2026-04-18 12:15:20');
INSERT INTO `revoked_tokens` VALUES (22, '5f1a41a7-efa0-441d-b40e-f4b79f06495e', 12, '2026-04-18 14:15:32', '2026-04-18 12:16:08');
INSERT INTO `revoked_tokens` VALUES (23, '2124ca68-b01e-4624-9941-6477ca829cf3', 2, '2026-04-18 14:16:11', '2026-04-18 12:22:23');
INSERT INTO `revoked_tokens` VALUES (24, 'd0d0f03c-8de2-4c6b-a560-cba68b4ed633', 1, '2026-04-18 14:22:31', '2026-04-18 12:22:57');
INSERT INTO `revoked_tokens` VALUES (25, 'dca49a2e-1e17-485f-b6ea-dd24274dca61', 2, '2026-04-18 14:23:01', '2026-04-18 12:58:58');
INSERT INTO `revoked_tokens` VALUES (26, 'c8f392ed-87d0-424f-a391-4f2a89e77494', 1, '2026-04-18 14:59:07', '2026-04-18 12:59:44');
INSERT INTO `revoked_tokens` VALUES (27, '2c1d2159-bc3d-408b-8a1d-da10b63dcdbe', 2, '2026-04-18 14:59:54', '2026-04-18 13:00:05');
INSERT INTO `revoked_tokens` VALUES (28, '90d59f37-e022-4800-aa23-2cad1056c749', 1, '2026-04-18 15:00:17', '2026-04-18 13:11:20');
INSERT INTO `revoked_tokens` VALUES (29, '7a197e04-32a6-4deb-b1b4-ae1b179b751c', 2, '2026-04-18 15:11:30', '2026-04-18 13:11:54');
INSERT INTO `revoked_tokens` VALUES (30, 'daa8b4df-52e0-47d9-bd09-023a980d2ea9', 1, '2026-04-18 15:12:01', '2026-04-18 13:30:20');
INSERT INTO `revoked_tokens` VALUES (31, 'a53945a1-4bfd-47ed-b075-5c80928fd69b', 2, '2026-04-18 15:30:24', '2026-04-18 13:36:04');
INSERT INTO `revoked_tokens` VALUES (32, 'c1d4d4e5-79e3-4d2e-b90a-2fa8624f7f30', 8, '2026-04-18 15:36:18', '2026-04-18 13:36:48');
INSERT INTO `revoked_tokens` VALUES (33, '7dd97ff7-3986-4da2-9418-092e4b762023', 1, '2026-04-18 15:36:54', '2026-04-18 13:37:14');
INSERT INTO `revoked_tokens` VALUES (34, '6d54cf00-f031-4851-b519-3d0ca4845f8e', 6, '2026-04-18 15:37:34', '2026-04-18 13:40:32');
INSERT INTO `revoked_tokens` VALUES (35, '72fa4bb8-61c2-475f-8801-23627a8d02c3', 6, '2026-04-18 15:40:43', '2026-04-18 13:41:29');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `login_account` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `phone_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `student_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `full_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `user_role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'STUDENT',
  `is_enabled` tinyint(1) NOT NULL DEFAULT 1,
  `reputation_score` int NOT NULL DEFAULT 100,
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `registered_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uq_users_phone_number`(`phone_number` ASC) USING BTREE,
  UNIQUE INDEX `uq_users_login_account`(`login_account` ASC) USING BTREE,
  UNIQUE INDEX `uq_users_student_no`(`student_no` ASC) USING BTREE,
  INDEX `idx_users_role`(`user_role` ASC) USING BTREE,
  INDEX `idx_users_enabled`(`is_enabled` ASC) USING BTREE,
  INDEX `idx_users_registered_at`(`registered_at` ASC) USING BTREE,
  CONSTRAINT `chk_users_identity` CHECK ((`phone_number` is not null) or (`student_no` is not null) or (`login_account` is not null))
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'admin', NULL, 'admin', 'System Admin', 'ADMIN', 1, 100, '$2a$10$OdXBeet0MAtaSmB2BNHEsuPOnbdgbHHS80Q3h/.SwvO3jOSVOGQGC', '2026-04-18 13:31:43', '2026-04-18 14:00:21');
INSERT INTO `users` VALUES (2, NULL, NULL, '123', '123', 'STUDENT', 1, 100, '$2a$10$HQVvABVibrYzyvFMGxuW.uvSbiJ5xd6B1eANf.5Lzm5oMDR0P2Wpy', '2026-04-18 08:16:17', '2026-04-18 08:16:17');
INSERT INTO `users` VALUES (3, NULL, NULL, '1234', '1234', 'TEACHER', 1, 100, '$2a$10$N8kIHyPNp2DdZ1hCZc4FH.zSGyO7psLSPR35hH3TQ59FJGBV0jPQG', '2026-04-18 08:16:35', '2026-04-18 08:16:35');
INSERT INTO `users` VALUES (6, 'teacher0001', '13100000001', 'T202600001', '张老师', 'TEACHER', 1, 98, '$2a$10$nEqzSQf3mmjY8zdbgTi7Ue54uLRggdSSqziC2iI7DjVXHr0RyoeIe', '2026-04-18 19:21:14', '2026-04-18 13:40:32');
INSERT INTO `users` VALUES (7, 'teacher0002', '13100000002', 'T202600002', '李老师', 'TEACHER', 1, 100, '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `users` VALUES (8, 'student0001', '15100000001', 'S202600001', '王同学', 'STUDENT', 1, 100, '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `users` VALUES (9, 'student0002', '15100000002', 'S202600002', '赵同学', 'STUDENT', 1, 100, '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `users` VALUES (10, 'student0003', '15100000003', 'S202600003', '钱同学', 'STUDENT', 1, 100, '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `users` VALUES (11, 'student0004', '15100000004', 'S202600004', '孙同学', 'STUDENT', 1, 100, '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `users` VALUES (12, 'student0005', '15100000005', 'S202600005', '周同学', 'STUDENT', 1, 100, '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `users` VALUES (13, 'student0006', '15100000006', 'S202600006', '吴同学', 'STUDENT', 1, 100, '$2a$10$ZfEOL0hp6QU3DvmY06jOoeGDJfBN97V8sJ8wEwoFuZIXiGXBGoyCy', '2026-04-18 19:21:14', '2026-04-18 19:21:14');
INSERT INTO `users` VALUES (14, NULL, NULL, 'rpt3907', '??????', 'STUDENT', 1, 100, '$2a$10$xIavT/1C9hSygwN8sZIQ6uPDXAtc0mni3COuWAAXqfY4mqVfYQuZ6', '2026-04-18 13:18:15', '2026-04-18 13:18:15');
INSERT INTO `users` VALUES (15, NULL, NULL, 'rpte2e41810', '??E2E', 'STUDENT', 1, 100, '$2a$10$TBH107zgOnEWd7FBZhuDHuWKxxfM.r.45.LmtDGy6MIvsvZrIvbu.', '2026-04-18 13:18:41', '2026-04-18 13:18:41');

SET SQL_NOTES = @OLD_SQL_NOTES;
SET FOREIGN_KEY_CHECKS = @OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS = @OLD_UNIQUE_CHECKS;
