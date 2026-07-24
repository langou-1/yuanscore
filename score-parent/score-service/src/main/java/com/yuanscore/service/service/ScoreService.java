package com.yuanscore.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanscore.common.dto.ScoreQueryDTO;
import com.yuanscore.common.dto.ScoreUpdateDTO;
import com.yuanscore.common.vo.ScoreBriefVO;
import com.yuanscore.common.vo.ScoreVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface ScoreService {
    ScoreVO createScore(String metadataJson, MultipartFile txtFile, MultipartFile midiFile, Long uploaderId);
    IPage<ScoreBriefVO> listScores(ScoreQueryDTO query);
    ScoreVO getScoreDetail(Long id, Long currentUserId);
    void updateScore(Long id, ScoreUpdateDTO dto, Long userId);
    void deleteScore(Long id, Long userId);
    String getTxtContent(Long id);
    String getTxtPresignedUrl(Long id);
    String getMidiPresignedUrl(Long id);
    InputStream getMidiData(Long id);
}
