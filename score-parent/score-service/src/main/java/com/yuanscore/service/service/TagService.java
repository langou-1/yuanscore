package com.yuanscore.service.service;

import com.yuanscore.common.vo.TagVO;

import java.util.List;

public interface TagService {
    List<TagVO> searchTags(String keyword);
    List<TagVO> getHotTags();
    void saveTags(List<String> tagNames);
}
