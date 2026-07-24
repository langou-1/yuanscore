CREATE TABLE IF NOT EXISTS "user" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "open_id" VARCHAR(128) NOT NULL,
    "platform" VARCHAR(16) NOT NULL DEFAULT '',
    "nickname" VARCHAR(64) NOT NULL DEFAULT '',
    "avatar_url" VARCHAR(512) NOT NULL DEFAULT '',
    "role" VARCHAR(16) NOT NULL DEFAULT 'user',
    "status" TINYINT NOT NULL DEFAULT 1,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_open_platform UNIQUE ("open_id", "platform")
);
CREATE INDEX IF NOT EXISTS idx_user_open_id ON "user" ("open_id");

CREATE TABLE IF NOT EXISTS "score" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "title" VARCHAR(256) NOT NULL,
    "source" VARCHAR(256) NOT NULL DEFAULT '',
    "bilibili_url" VARCHAR(512) NOT NULL DEFAULT '',
    "youtube_url" VARCHAR(512) NOT NULL DEFAULT '',
    "txt_file_key" VARCHAR(256) NOT NULL,
    "txt_file_size" BIGINT NOT NULL DEFAULT 0,
    "txt_file_md5" VARCHAR(64) NOT NULL DEFAULT '',
    "midi_file_key" VARCHAR(256) NULL,
    "midi_file_size" BIGINT NOT NULL DEFAULT 0,
    "midi_file_md5" VARCHAR(64) NOT NULL DEFAULT '',
    "uploader_id" BIGINT NULL,
    "like_count" INT NOT NULL DEFAULT 0,
    "collect_count" INT NOT NULL DEFAULT 0,
    "view_count" INT NOT NULL DEFAULT 0,
    "comment_count" INT NOT NULL DEFAULT 0,
    "status" TINYINT NOT NULL DEFAULT 1,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_score_uploader ON "score" ("uploader_id");
CREATE INDEX IF NOT EXISTS idx_score_status_created ON "score" ("status", "created_at");
CREATE INDEX IF NOT EXISTS idx_score_like_count ON "score" ("like_count");

CREATE TABLE IF NOT EXISTS "tag" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "name" VARCHAR(64) NOT NULL,
    "usage_count" INT NOT NULL DEFAULT 0,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_tag_name UNIQUE ("name")
);
CREATE INDEX IF NOT EXISTS idx_tag_usage ON "tag" ("usage_count");

CREATE TABLE IF NOT EXISTS "score_tag" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "score_id" BIGINT NOT NULL,
    "tag_id" BIGINT NOT NULL,
    CONSTRAINT uk_score_tag UNIQUE ("score_id", "tag_id")
);
CREATE INDEX IF NOT EXISTS idx_st_tag_id ON "score_tag" ("tag_id");

CREATE TABLE IF NOT EXISTS "user_like" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "user_id" BIGINT NOT NULL,
    "score_id" BIGINT NOT NULL,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_score_like UNIQUE ("user_id", "score_id")
);
CREATE INDEX IF NOT EXISTS idx_like_score_id ON "user_like" ("score_id");

CREATE TABLE IF NOT EXISTS "user_collect" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "user_id" BIGINT NOT NULL,
    "score_id" BIGINT NOT NULL,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_score_collect UNIQUE ("user_id", "score_id")
);
CREATE INDEX IF NOT EXISTS idx_collect_score_id ON "user_collect" ("score_id");

CREATE TABLE IF NOT EXISTS "comment" (
    "id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "user_id" BIGINT NOT NULL,
    "score_id" BIGINT NOT NULL,
    "content" CLOB NOT NULL,
    "status" TINYINT NOT NULL DEFAULT 1,
    "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_comment_score ON "comment" ("score_id", "created_at");
CREATE INDEX IF NOT EXISTS idx_comment_user ON "comment" ("user_id");
