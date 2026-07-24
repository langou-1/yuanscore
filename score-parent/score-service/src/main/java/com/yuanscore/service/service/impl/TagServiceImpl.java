package com.yuanscore.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuanscore.common.entity.Tag;
import com.yuanscore.common.vo.TagVO;
import com.yuanscore.service.mapper.TagMapper;
import com.yuanscore.service.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;

    @Override
    public List<TagVO> searchTags(String keyword) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.likeRight(Tag::getName, keyword);
        }
        wrapper.orderByDesc(Tag::getUsageCount).last("LIMIT 20");
        return tagMapper.selectList(wrapper).stream().map(this::toVO).toList();
    }

    @Override
    public List<TagVO> getHotTags() {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<Tag>()
                .orderByDesc(Tag::getUsageCount)
                .last("LIMIT 20");
        return tagMapper.selectList(wrapper).stream().map(this::toVO).toList();
    }

    @Override
    @Transactional
    public void saveTags(List<String> tagNames) {
        for (String name : tagNames) {
            if (name == null || name.isBlank()) continue;
            String trimmed = name.trim();
            if (trimmed.length() > 64) continue;

            Tag existing = tagMapper.selectOne(
                    new LambdaQueryWrapper<Tag>().eq(Tag::getName, trimmed));
            if (existing != null) {
                existing.setUsageCount(existing.getUsageCount() + 1);
                tagMapper.updateById(existing);
            } else {
                Tag tag = new Tag();
                tag.setName(trimmed);
                tag.setUsageCount(1);
                tagMapper.insert(tag);
            }
        }
    }

    private TagVO toVO(Tag tag) {
        TagVO vo = new TagVO();
        vo.setId(tag.getId());
        vo.setName(tag.getName());
        vo.setUsageCount(tag.getUsageCount());
        return vo;
    }
}
