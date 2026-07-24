package com.yuanscore.web.controller;

import com.yuanscore.common.vo.TagVO;
import com.yuanscore.service.service.TagService;
import com.yuanscore.web.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "标签")
@RestController
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @Operation(summary = "搜索标签")
    @GetMapping
    public Result<List<TagVO>> search(@RequestParam(required = false) String keyword) {
        return Result.ok(tagService.searchTags(keyword));
    }

    @Operation(summary = "热门标签")
    @GetMapping("/hot")
    public Result<List<TagVO>> hot() {
        return Result.ok(tagService.getHotTags());
    }
}
