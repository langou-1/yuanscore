package com.yuanscore.service.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanscore.common.constant.AppConstants;
import com.yuanscore.common.dto.ScoreQueryDTO;
import com.yuanscore.common.dto.ScoreUpdateDTO;
import com.yuanscore.common.dto.ScoreUploadDTO;
import com.yuanscore.common.entity.*;
import com.yuanscore.common.enums.ScoreStatusEnum;
import com.yuanscore.common.enums.UserRoleEnum;
import com.yuanscore.common.exception.BizException;
import com.yuanscore.common.exception.ErrorCode;
import com.yuanscore.common.util.TextScoreValidator;
import com.yuanscore.common.vo.ScoreBriefVO;
import com.yuanscore.common.vo.ScoreVO;
import com.yuanscore.common.vo.UserBriefVO;
import com.yuanscore.service.mapper.*;
import com.yuanscore.service.service.FileStorageService;
import com.yuanscore.service.service.ScoreService;
import com.yuanscore.service.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private final ScoreMapper scoreMapper;
    private final TagMapper tagMapper;
    private final TagService tagService;
    private final ScoreTagMapper scoreTagMapper;
    private final UserMapper userMapper;
    private final UserLikeMapper userLikeMapper;
    private final UserCollectMapper userCollectMapper;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public ScoreVO createScore(String metadataJson, MultipartFile txtFile, MultipartFile midiFile, Long uploaderId) {
        ScoreUploadDTO dto;
        try {
            dto = JSONUtil.toBean(metadataJson, ScoreUploadDTO.class);
        } catch (Exception e) {
            throw new BizException(ErrorCode.PARAM_ERROR, "元数据JSON格式错误");
        }

        if (StrUtil.isBlank(dto.getTitle())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "标题不能为空");
        }
        if (dto.getTitle().length() > 256) {
            throw new BizException(ErrorCode.PARAM_ERROR, "标题最多256个字符");
        }

        validateTxtFile(txtFile);

        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String uuid = IdUtil.fastSimpleUUID();

        String txtKey = "scores/" + datePath + "/" + uuid + ".txt";
        Score score = new Score();
        score.setTitle(dto.getTitle());
        score.setSource(Objects.toString(dto.getSource(), ""));
        score.setBilibiliUrl(Objects.toString(dto.getBilibiliUrl(), ""));
        score.setYoutubeUrl(Objects.toString(dto.getYoutubeUrl(), ""));
        score.setUploaderId(uploaderId);
        score.setStatus(ScoreStatusEnum.PUBLISHED.getValue());

        try {
            String txtMd5 = DigestUtil.md5Hex(txtFile.getInputStream());
            score.setTxtFileKey(txtKey);
            score.setTxtFileSize(txtFile.getSize());
            score.setTxtFileMd5(txtMd5);
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文本谱文件读取失败");
        }

        fileStorageService.uploadObject(txtKey, inputStreamFromFile(txtFile),
                AppConstants.TXT_CONTENT_TYPE, txtFile.getSize());

        if (midiFile != null && !midiFile.isEmpty()) {
            validateMidiFile(midiFile);
            String midiKey = "scores/" + datePath + "/" + uuid + ".mid";
            try {
                String midiMd5 = DigestUtil.md5Hex(midiFile.getInputStream());
                score.setMidiFileKey(midiKey);
                score.setMidiFileSize(midiFile.getSize());
                score.setMidiFileMd5(midiMd5);
            } catch (IOException e) {
                throw new BizException(ErrorCode.INTERNAL_ERROR, "MIDI文件读取失败");
            }

            fileStorageService.uploadObject(midiKey, inputStreamFromFile(midiFile),
                    AppConstants.MIDI_CONTENT_TYPE, midiFile.getSize());
        }

        scoreMapper.insert(score);

        if (dto.getTags() != null && !dto.getTags().isEmpty()) {
            tagService.saveTags(dto.getTags());
            linkTags(score.getId(), dto.getTags());
        }

        return toScoreVO(score, null);
    }

    @Override
    public IPage<ScoreBriefVO> listScores(ScoreQueryDTO query) {
        Page<Score> page = new Page<>(query.getPage(), query.getSize());
        return scoreMapper.searchScores(page, query.getKeyword(), query.getTag(), query.getSort());
    }

    @Override
    public ScoreVO getScoreDetail(Long id, Long currentUserId) {
        Score score = scoreMapper.selectById(id);
        if (score == null || score.getStatus() == ScoreStatusEnum.DELETED.getValue()) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }

        ScoreVO vo = toScoreVO(score, currentUserId);
        score.setViewCount(score.getViewCount() + 1);
        scoreMapper.updateById(score);
        return vo;
    }

    @Override
    @Transactional
    public void updateScore(Long id, ScoreUpdateDTO dto, Long userId) {
        Score score = scoreMapper.selectById(id);
        if (score == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }

        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && UserRoleEnum.ADMIN.getValue().equals(user.getRole());
        if (!score.getUploaderId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权修改此乐谱");
        }

        if (StrUtil.isNotBlank(dto.getTitle())) {
            if (dto.getTitle().length() > 256) {
                throw new BizException(ErrorCode.PARAM_ERROR, "标题最多256个字符");
            }
            score.setTitle(dto.getTitle());
        }
        if (dto.getSource() != null) score.setSource(dto.getSource());
        if (dto.getBilibiliUrl() != null) score.setBilibiliUrl(dto.getBilibiliUrl());
        if (dto.getYoutubeUrl() != null) score.setYoutubeUrl(dto.getYoutubeUrl());

        scoreMapper.updateById(score);

        if (dto.getTags() != null) {
            scoreTagMapper.delete(new LambdaQueryWrapper<ScoreTag>().eq(ScoreTag::getScoreId, id));
            tagService.saveTags(dto.getTags());
            linkTags(id, dto.getTags());
        }
    }

    @Override
    public void deleteScore(Long id, Long userId) {
        Score score = scoreMapper.selectById(id);
        if (score == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }

        User user = userMapper.selectById(userId);
        boolean isAdmin = user != null && UserRoleEnum.ADMIN.getValue().equals(user.getRole());
        if (!score.getUploaderId().equals(userId) && !isAdmin) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权删除此乐谱");
        }

        score.setStatus(ScoreStatusEnum.DELETED.getValue());
        scoreMapper.updateById(score);
    }

    @Override
    public String getTxtContent(Long id) {
        Score score = scoreMapper.selectById(id);
        if (score == null || score.getStatus() == ScoreStatusEnum.DELETED.getValue()) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }

        try (InputStream is = fileStorageService.getObject(score.getTxtFileKey())) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "读取文本谱失败");
        }
    }

    public String getTxtPresignedUrl(Long id) {
        Score score = scoreMapper.selectById(id);
        if (score == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }
        return fileStorageService.getPresignedUrl(score.getTxtFileKey(), 300);
    }

    public String getMidiPresignedUrl(Long id) {
        Score score = scoreMapper.selectById(id);
        if (score == null || StrUtil.isBlank(score.getMidiFileKey())) {
            throw new BizException(ErrorCode.NOT_FOUND, "MIDI文件不存在");
        }
        return fileStorageService.getPresignedUrl(score.getMidiFileKey(), 300);
    }

    public InputStream getMidiData(Long id) {
        Score score = scoreMapper.selectById(id);
        if (score == null || StrUtil.isBlank(score.getMidiFileKey())) {
            throw new BizException(ErrorCode.NOT_FOUND, "MIDI文件不存在");
        }
        return fileStorageService.getObject(score.getMidiFileKey());
    }

    private ScoreVO toScoreVO(Score score, Long currentUserId) {
        ScoreVO vo = new ScoreVO();
        vo.setId(score.getId());
        vo.setTitle(score.getTitle());
        vo.setSource(score.getSource());
        vo.setBilibiliUrl(score.getBilibiliUrl());
        vo.setYoutubeUrl(score.getYoutubeUrl());
        vo.setTxtFileKey(score.getTxtFileKey());
        vo.setTxtFileSize(score.getTxtFileSize());
        vo.setMidiFileKey(score.getMidiFileKey());
        vo.setMidiFileSize(score.getMidiFileSize());
        vo.setLikeCount(score.getLikeCount());
        vo.setCollectCount(score.getCollectCount());
        vo.setViewCount(score.getViewCount());
        vo.setCommentCount(score.getCommentCount());
        vo.setCreatedAt(score.getCreatedAt());

        vo.setTags(getTagNames(score.getId()));

        if (score.getUploaderId() != null) {
            User uploader = userMapper.selectById(score.getUploaderId());
            if (uploader != null) {
                UserBriefVO brief = new UserBriefVO();
                brief.setId(uploader.getId());
                brief.setNickname(uploader.getNickname());
                brief.setAvatarUrl(uploader.getAvatarUrl());
                vo.setUploader(brief);
            }
        }

        if (currentUserId != null) {
            vo.setLiked(isLikedByUser(score.getId(), currentUserId));
            vo.setCollected(isCollectedByUser(score.getId(), currentUserId));
        }

        return vo;
    }

    private List<String> getTagNames(Long scoreId) {
        List<ScoreTag> scoreTags = scoreTagMapper.selectList(
                new LambdaQueryWrapper<ScoreTag>().eq(ScoreTag::getScoreId, scoreId));
        if (scoreTags.isEmpty()) return Collections.emptyList();

        List<Long> tagIds = scoreTags.stream().map(ScoreTag::getTagId).collect(Collectors.toList());
        List<Tag> tags = tagMapper.selectBatchIds(tagIds);
        return tags.stream().map(Tag::getName).collect(Collectors.toList());
    }

    private boolean isLikedByUser(Long scoreId, Long userId) {
        return userLikeMapper.exists(new LambdaQueryWrapper<UserLike>()
                .eq(UserLike::getScoreId, scoreId)
                .eq(UserLike::getUserId, userId));
    }

    private boolean isCollectedByUser(Long scoreId, Long userId) {
        return userCollectMapper.exists(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getScoreId, scoreId)
                .eq(UserCollect::getUserId, userId));
    }

    private void linkTags(Long scoreId, List<String> tagNames) {
        for (String name : tagNames) {
            Tag tag = tagMapper.selectOne(new LambdaQueryWrapper<Tag>().eq(Tag::getName, name));
            if (tag != null) {
                ScoreTag st = new ScoreTag();
                st.setScoreId(scoreId);
                st.setTagId(tag.getId());
                scoreTagMapper.insert(st);
            }
        }
    }

    private InputStream inputStreamFromFile(MultipartFile file) {
        try {
            return file.getInputStream();
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "读取文件失败");
        }
    }

    private void validateTxtFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "文本谱文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".txt")) {
            throw new BizException(ErrorCode.INVALID_FILE_TYPE, "文本谱文件必须是.txt格式");
        }

        if (file.getSize() > AppConstants.TXT_MAX_SIZE) {
            throw new BizException(ErrorCode.FILE_TOO_LARGE, "文本谱文件不能超过1MB");
        }

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            TextScoreValidator.ParseResult result = TextScoreValidator.validate(content);
            if (!result.valid()) {
                throw new BizException(ErrorCode.INVALID_SCORE_FORMAT, "谱子格式错误: " + result.errorMessage());
            }
        } catch (BizException e) {
            throw e;
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "读取文本谱文件失败");
        }
    }

    private void validateMidiFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".mid")) {
            throw new BizException(ErrorCode.INVALID_FILE_TYPE, "MIDI文件必须是.mid格式");
        }

        if (file.getSize() > AppConstants.MIDI_MAX_SIZE) {
            throw new BizException(ErrorCode.FILE_TOO_LARGE, "MIDI文件不能超过5MB");
        }

        try {
            byte[] header = new byte[4];
            try (InputStream is = file.getInputStream()) {
                if (is.read(header) < 4) {
                    throw new BizException(ErrorCode.INVALID_FILE_TYPE, "MIDI文件损坏");
                }
            }
            int magic = ((header[0] & 0xFF) << 24) | ((header[1] & 0xFF) << 16)
                    | ((header[2] & 0xFF) << 8) | (header[3] & 0xFF);
            if (magic != AppConstants.MIDI_MAGIC_BYTES) {
                throw new BizException(ErrorCode.INVALID_FILE_TYPE, "不是有效的MIDI文件");
            }
        } catch (BizException e) {
            throw e;
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "MIDI文件读取失败");
        }
    }
}
