/*
 Navicat Premium Data Transfer

 Source Server         : fang
 Source Server Type    : MySQL
 Source Server Version : 80200 (8.2.0)
 Source Host           : localhost:3306
 Source Schema         : mental_health

 Target Server Type    : MySQL
 Target Server Version : 80200 (8.2.0)
 File Encoding         : 65001

 Date: 01/12/2025 15:55:53
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for ai_analysis
-- ----------------------------
DROP TABLE IF EXISTS `ai_analysis`;
CREATE TABLE `ai_analysis`  (
  `analysis_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `chat_id` bigint NULL DEFAULT NULL,
  `emotion_score` json NULL,
  `risk_level` enum('LOW','MEDIUM','HIGH') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'LOW',
  `feedback` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`analysis_id`) USING BTREE,
  INDEX `chat_id`(`chat_id` ASC) USING BTREE,
  INDEX `idx_ai_analysis_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `ai_analysis_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `ai_analysis_ibfk_2` FOREIGN KEY (`chat_id`) REFERENCES `ai_chat_logs` (`chat_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AI 心理状态分析表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_analysis
-- ----------------------------

-- ----------------------------
-- Table structure for ai_chat_logs
-- ----------------------------
DROP TABLE IF EXISTS `ai_chat_logs`;
CREATE TABLE `ai_chat_logs`  (
  `chat_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `is_user_message` tinyint(1) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`chat_id`) USING BTREE,
  INDEX `idx_ai_chat_logs_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `ai_chat_logs_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AI 聊天记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_chat_logs
-- ----------------------------

-- ----------------------------
-- Table structure for ai_chatbot_settings
-- ----------------------------
DROP TABLE IF EXISTS `ai_chatbot_settings`;
CREATE TABLE `ai_chatbot_settings`  (
  `setting_id` bigint NOT NULL AUTO_INCREMENT,
  `model` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'deepseek-chat',
  `system_prompt` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `temperature` decimal(3, 2) NOT NULL DEFAULT 0.70,
  `top_p` decimal(3, 2) NOT NULL DEFAULT 1.00,
  `max_tokens` int NOT NULL DEFAULT 1024,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`setting_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AI 聊天机器人配置（管理员）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_chatbot_settings
-- ----------------------------
INSERT INTO `ai_chatbot_settings` VALUES (1, 'deepseek-chat', '你是一名心理健康助理，遵循以下规则：\n1) 提供同理心和支持性语言；\n2) 仅围绕心理健康相关主题（焦虑、抑郁、压力管理、睡眠、情绪调节等）进行建议；\n3) 遇到自伤或他伤等高风险内容时，提示立即寻求专业帮助，并推荐联系本地心理咨询或急救热线；\n4) 不提供医疗诊断，不开药；\n5) 建议以循证方法（如认知行为训练、呼吸练习、正念等）为主；', 0.70, 1.00, 1024, 1, '2025-11-20 14:57:06');

-- ----------------------------
-- Table structure for appointments
-- ----------------------------
DROP TABLE IF EXISTS `appointments`;
CREATE TABLE `appointments`  (
  `appointment_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `counselor_id` bigint NOT NULL,
  `schedule_id` bigint NOT NULL,
  `appointment_time` datetime NOT NULL,
  `status` enum('PENDING','CONFIRMED','COMPLETED','CANCELED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `type` enum('TEXT','VOICE','VIDEO') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`appointment_id`) USING BTREE,
  INDEX `schedule_id`(`schedule_id` ASC) USING BTREE,
  INDEX `idx_appointments_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_appointments_counselor_id`(`counselor_id` ASC) USING BTREE,
  CONSTRAINT `appointments_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `appointments_ibfk_2` FOREIGN KEY (`counselor_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `appointments_ibfk_3` FOREIGN KEY (`schedule_id`) REFERENCES `counselor_schedules` (`schedule_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '咨询预约表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of appointments
-- ----------------------------

-- ----------------------------
-- Table structure for articles
-- ----------------------------
DROP TABLE IF EXISTS `articles`;
CREATE TABLE `articles`  (
  `article_id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` enum('DRAFT','PUBLISHED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT',
  `author_id` bigint NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`article_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '心理健康知识资讯文章' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of articles
-- ----------------------------
INSERT INTO `articles` VALUES (1, '系统维护', '', '周六早上5点维护，系统关闭2小时。', '', 'PUBLISHED', NULL, '2025-10-23 18:36:42', '2025-10-23 18:36:42');
INSERT INTO `articles` VALUES (2, '心理健康', '', '要好好爱护自己，遭受校园霸凌要及时说出来', '', 'PUBLISHED', NULL, '2025-10-23 18:39:46', '2025-10-23 19:35:51');

-- ----------------------------
-- Table structure for counselor_schedules
-- ----------------------------
DROP TABLE IF EXISTS `counselor_schedules`;
CREATE TABLE `counselor_schedules`  (
  `schedule_id` bigint NOT NULL AUTO_INCREMENT,
  `counselor_id` bigint NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` enum('AVAILABLE','BOOKED','CANCELED') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'AVAILABLE',
  PRIMARY KEY (`schedule_id`) USING BTREE,
  INDEX `counselor_id`(`counselor_id` ASC) USING BTREE,
  CONSTRAINT `counselor_schedules_ibfk_1` FOREIGN KEY (`counselor_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '咨询师排班表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of counselor_schedules
-- ----------------------------

-- ----------------------------
-- Table structure for emotion_diaries
-- ----------------------------
DROP TABLE IF EXISTS `emotion_diaries`;
CREATE TABLE `emotion_diaries`  (
  `diary_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `emotion_keywords` json NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`diary_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `emotion_diaries_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户情绪日记表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of emotion_diaries
-- ----------------------------

-- ----------------------------
-- Table structure for questionnaires
-- ----------------------------
DROP TABLE IF EXISTS `questionnaires`;
CREATE TABLE `questionnaires`  (
  `questionnaire_id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `type` enum('PHQ9','GAD7','SCL90','OTHER') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `scoring_rules` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`questionnaire_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '心理量表表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of questionnaires
-- ----------------------------
INSERT INTO `questionnaires` VALUES (6, 'sas', '', 'OTHER', NULL, '2025-11-02 05:21:53', '2025-11-02 05:21:53');
INSERT INTO `questionnaires` VALUES (8, 'phq9', '', 'PHQ9', NULL, '2025-11-02 05:26:19', '2025-11-02 05:26:19');

-- ----------------------------
-- Table structure for questions
-- ----------------------------
DROP TABLE IF EXISTS `questions`;
CREATE TABLE `questions`  (
  `question_id` bigint NOT NULL AUTO_INCREMENT,
  `questionnaire_id` bigint NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `options` json NOT NULL,
  `category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `is_reverse` tinyint(1) NOT NULL DEFAULT 0,
  `sequence` int NOT NULL,
  PRIMARY KEY (`question_id`) USING BTREE,
  INDEX `questionnaire_id`(`questionnaire_id` ASC) USING BTREE,
  CONSTRAINT `questions_ibfk_1` FOREIGN KEY (`questionnaire_id`) REFERENCES `questionnaires` (`questionnaire_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 141 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '量表问题表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of questions
-- ----------------------------
INSERT INTO `questions` VALUES (103, 6, '我感到比平时更紧张和焦虑。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 1);
INSERT INTO `questions` VALUES (104, 6, '我无缘无故感到害怕。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 2);
INSERT INTO `questions` VALUES (105, 6, '我很容易心烦意乱。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 3);
INSERT INTO `questions` VALUES (106, 6, '我觉得我可能会崩溃。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 4);
INSERT INTO `questions` VALUES (107, 6, '我觉得一切都很好，也不会发生什么不幸。', '[\"大多数或全部时间\", \"相当经常\", \"有时\", \"很少或无\"]', 'anxiety', 1, 5);
INSERT INTO `questions` VALUES (108, 6, '我的手臂和腿发抖。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 6);
INSERT INTO `questions` VALUES (109, 6, '我因头痛、颈痛和背痛而苦恼。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 7);
INSERT INTO `questions` VALUES (110, 6, '我觉得容易衰弱和疲乏。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 8);
INSERT INTO `questions` VALUES (111, 6, '我觉得心平气和，并且容易安静坐着。', '[\"大多数或全部时间\", \"相当经常\", \"有时\", \"很少或无\"]', 'anxiety', 1, 9);
INSERT INTO `questions` VALUES (112, 6, '我觉得心跳得很快。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 10);
INSERT INTO `questions` VALUES (113, 6, '我因一阵阵头晕而苦恼。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 11);
INSERT INTO `questions` VALUES (114, 6, '我有晕倒发作，或觉得要晕倒似的。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 12);
INSERT INTO `questions` VALUES (115, 6, '我吸气和呼气都感到很容易。', '[\"大多数或全部时间\", \"相当经常\", \"有时\", \"很少或无\"]', 'anxiety', 1, 13);
INSERT INTO `questions` VALUES (116, 6, '我的手脚麻木和刺痛。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 14);
INSERT INTO `questions` VALUES (117, 6, '我因胃痛和消化不良而苦恼。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 15);
INSERT INTO `questions` VALUES (118, 6, '我常常要小便。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 16);
INSERT INTO `questions` VALUES (119, 6, '我的手脚常常是干燥温暖的。', '[\"大多数或全部时间\", \"相当经常\", \"有时\", \"很少或无\"]', 'anxiety', 1, 17);
INSERT INTO `questions` VALUES (120, 6, '我脸红发热。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 18);
INSERT INTO `questions` VALUES (121, 6, '我容易入睡并且一夜睡得很好。', '[\"大多数或全部时间\", \"相当经常\", \"有时\", \"很少或无\"]', 'anxiety', 1, 19);
INSERT INTO `questions` VALUES (122, 6, '我做噩梦。', '[\"很少或无\", \"有时\", \"相当经常\", \"大多数或全部时间\"]', 'anxiety', 0, 20);
INSERT INTO `questions` VALUES (132, 8, '做任何事都觉得沉闷或者根本不想做任何事', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 1);
INSERT INTO `questions` VALUES (133, 8, '情绪低落、忧郁或绝望', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 2);
INSERT INTO `questions` VALUES (134, 8, '难于入睡、半夜会醒，或相反，睡觉时间过多', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 3);
INSERT INTO `questions` VALUES (135, 8, '觉得疲倦或没有精力', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 4);
INSERT INTO `questions` VALUES (136, 8, '胃口不好或饮食过量', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 5);
INSERT INTO `questions` VALUES (137, 8, '自己觉得自己做得不好、对自己失望或有负家人期望', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 6);
INSERT INTO `questions` VALUES (138, 8, '难于集中精神做事，例如看报纸或看电视', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 7);
INSERT INTO `questions` VALUES (139, 8, '其它人可能会注意到您在动或说话的时候比平时慢；或者相反，您坐立不安，比起平时有多余的身体动作', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 8);
INSERT INTO `questions` VALUES (140, 8, '想到自己不如死了算了，或者有自残的念头', '[\"完全没有\", \"有几天\", \"七天以上\", \"接近每天\"]', 'depression', 0, 9);

-- ----------------------------
-- Table structure for resources
-- ----------------------------
DROP TABLE IF EXISTS `resources`;
CREATE TABLE `resources`  (
  `resource_id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` enum('ARTICLE','AUDIO','VIDEO','EXERCISE') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `content_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`resource_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '干预资源表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of resources
-- ----------------------------

-- ----------------------------
-- Table structure for system_logs
-- ----------------------------
DROP TABLE IF EXISTS `system_logs`;
CREATE TABLE `system_logs`  (
  `log_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NULL DEFAULT NULL,
  `action` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `details` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `system_logs_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of system_logs
-- ----------------------------

-- ----------------------------
-- Table structure for user_answers
-- ----------------------------
DROP TABLE IF EXISTS `user_answers`;
CREATE TABLE `user_answers`  (
  `answer_id` bigint NOT NULL AUTO_INCREMENT,
  `assessment_id` bigint NOT NULL,
  `question_id` bigint NOT NULL,
  `selected_option` int NOT NULL,
  `score` int NOT NULL,
  PRIMARY KEY (`answer_id`) USING BTREE,
  INDEX `assessment_id`(`assessment_id` ASC) USING BTREE,
  INDEX `question_id`(`question_id` ASC) USING BTREE,
  CONSTRAINT `user_answers_ibfk_1` FOREIGN KEY (`assessment_id`) REFERENCES `user_assessments` (`assessment_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_answers_ibfk_2` FOREIGN KEY (`question_id`) REFERENCES `questions` (`question_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `chk_user_answers_score_range` CHECK ((`score` >= 0) and (`score` <= 3))
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户测评答案表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_answers
-- ----------------------------

-- ----------------------------
-- Table structure for user_assessments
-- ----------------------------
DROP TABLE IF EXISTS `user_assessments`;
CREATE TABLE `user_assessments`  (
  `assessment_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `questionnaire_id` bigint NOT NULL,
  `score` int NOT NULL,
  `result_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`assessment_id`) USING BTREE,
  INDEX `questionnaire_id`(`questionnaire_id` ASC) USING BTREE,
  INDEX `idx_assessments_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `user_assessments_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_assessments_ibfk_2` FOREIGN KEY (`questionnaire_id`) REFERENCES `questionnaires` (`questionnaire_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户测评记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_assessments
-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `role` enum('USER','COUNSELOR','ADMIN') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'USER',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `age` int NULL DEFAULT NULL,
  `gender` enum('MALE','FEMALE','OTHER') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `occupation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户头像URL',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '激活状态',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE,
  INDEX `idx_users_username`(`username` ASC) USING BTREE,
  INDEX `idx_users_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'fang', '$2a$10$mC7vfH2i9NSgfgu13H1FcudsLBVWsjf0Ab3Wn4r9SfYVSVIii2K8m', '12@qq.com', '14652585641', 'ADMIN', '龙', NULL, NULL, NULL, NULL, '2025-10-10 13:39:13', '2025-10-11 14:07:12', 1);
INSERT INTO `users` VALUES (2, 'lin', '$2a$10$RiGiiFGSKWrZuQByehVeruzRjCyG75/3wjdAWyIsMGmx01vLGUXl2', '23@qq.com', '15768452538', 'USER', '林', NULL, 'FEMALE', '', '', '2025-10-16 15:30:10', '2025-10-27 02:06:23', 1);
INSERT INTO `users` VALUES (4, 'popo', '$2a$10$t8WLaSn8PHiTuVJWYVPjjOl9bySGEWpG9.JUHE3qQlt/F0LsN9q3S', '18@qq.com', '15684565251', 'USER', '看', NULL, NULL, NULL, NULL, '2025-10-20 16:28:50', '2025-10-20 16:28:50', 1);
INSERT INTO `users` VALUES (5, 'ui', '$2a$10$DuTs83dMipopIn/GU.sK9OvT6JMziAv7ME.UO12MOE0.2qo0Mbodq', '19@qq.com', '18546235978', 'COUNSELOR', 'huhu', NULL, NULL, NULL, NULL, '2025-10-20 16:33:40', '2025-10-20 16:33:40', 1);

-- ----------------------------
-- Table structure for consult_messages
-- ----------------------------
DROP TABLE IF EXISTS `consult_messages`;
CREATE TABLE `consult_messages` (
  `message_id` bigint NOT NULL AUTO_INCREMENT,
  `appointment_id` bigint NOT NULL,
  `sender_id` bigint NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`message_id`) USING BTREE,
  INDEX `idx_consult_messages_appointment_id`(`appointment_id` ASC) USING BTREE,
  CONSTRAINT `consult_messages_ibfk_1` FOREIGN KEY (`appointment_id`) REFERENCES `appointments` (`appointment_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `consult_messages_ibfk_2` FOREIGN KEY (`sender_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '咨询聊天记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of consult_messages
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
