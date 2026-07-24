package com.yuanscore.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanscore.common.entity.Score;
import com.yuanscore.common.vo.ScoreBriefVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ScoreMapper extends BaseMapper<Score> {

    IPage<ScoreBriefVO> searchScores(Page<?> page,
                                     @Param("keyword") String keyword,
                                     @Param("tag") String tag,
                                     @Param("sort") String sort);
}
