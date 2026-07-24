CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `open_id` VARCHAR(128) NOT NULL,
    `platform` VARCHAR(16) NOT NULL COMMENT 'qq, wechat',
    `nickname` VARCHAR(64) NOT NULL DEFAULT '',
    `avatar_url` VARCHAR(512) NOT NULL DEFAULT '',
    `role` VARCHAR(16) NOT NULL DEFAULT 'user' COMMENT 'user, admin',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0=banned, 1=normal',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_open_platform` (`open_id`, `platform`),
    KEY `idx_user_open_id` (`open_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `score` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(256) NOT NULL,
    `source` VARCHAR(256) NOT NULL DEFAULT '' COMMENT '来源/出处',
    `bilibili_url` VARCHAR(512) NOT NULL DEFAULT '',
    `youtube_url` VARCHAR(512) NOT NULL DEFAULT '',
    `txt_file_key` VARCHAR(256) NOT NULL COMMENT 'MinIO object key',
    `txt_file_size` BIGINT NOT NULL DEFAULT 0,
    `txt_file_md5` VARCHAR(64) NOT NULL DEFAULT '',
    `midi_file_key` VARCHAR(256) NULL,
    `midi_file_size` BIGINT NOT NULL DEFAULT 0,
    `midi_file_md5` VARCHAR(64) NOT NULL DEFAULT '',
    `uploader_id` BIGINT NULL,
    `like_count` INT NOT NULL DEFAULT 0,
    `collect_count` INT NOT NULL DEFAULT 0,
    `view_count` INT NOT NULL DEFAULT 0,
    `comment_count` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0=draft, 1=published, 2=deleted',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    FULLTEXT KEY `ft_score_title` (`title`),
    KEY `idx_score_uploader` (`uploader_id`),
    KEY `idx_score_status_created` (`status`, `created_at` DESC),
    KEY `idx_score_like_count` (`like_count` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乐谱表';

CREATE TABLE IF NOT EXISTS `tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(64) NOT NULL,
    `usage_count` INT NOT NULL DEFAULT 0,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_name` (`name`),
    KEY `idx_tag_usage` (`usage_count` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

CREATE TABLE IF NOT EXISTS `score_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `score_id` BIGINT NOT NULL,
    `tag_id` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_score_tag` (`score_id`, `tag_id`),
    KEY `idx_st_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乐谱标签关联表';

CREATE TABLE IF NOT EXISTS `user_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `score_id` BIGINT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_score_like` (`user_id`, `score_id`),
    KEY `idx_like_score_id` (`score_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞表';

CREATE TABLE IF NOT EXISTS `user_collect` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `score_id` BIGINT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_score_collect` (`user_id`, `score_id`),
    KEY `idx_collect_score_id` (`score_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `score_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0=deleted, 1=normal',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_comment_score` (`score_id`, `created_at` DESC),
    KEY `idx_comment_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';
