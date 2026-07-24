package com.yuanscore.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanscore.common.dto.ScoreQueryDTO;
import com.yuanscore.common.dto.ScoreUpdateDTO;
import com.yuanscore.common.vo.ScoreBriefVO;
import com.yuanscore.common.vo.ScoreVO;
import com.yuanscore.service.service.ScoreService;
import com.yuanscore.web.util.Result;
import com.yuanscore.web.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Tag(name = "乐谱")
@RestController
@RequestMapping("/api/v1/scores")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @Operation(summary = "上传乐谱")
    @PostMapping
    public Result<ScoreVO> create(@RequestParam("metadata") String metadata,
                                   @RequestParam("txtFile") MultipartFile txtFile,
                                   @RequestParam(value = "midiFile", required = false) MultipartFile midiFile) {
        Long uploaderId = UserContext.getUserId();
        return Result.ok(scoreService.createScore(metadata, txtFile, midiFile, uploaderId));
    }

    @Operation(summary = "乐谱列表")
    @GetMapping
    public Result<IPage<ScoreBriefVO>> list(ScoreQueryDTO query) {
        return Result.ok(scoreService.listScores(query));
    }

    @Operation(summary = "乐谱详情")
    @GetMapping("/{id}")
    public Result<ScoreVO> detail(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        return Result.ok(scoreService.getScoreDetail(id, userId));
    }

    @Operation(summary = "编辑乐谱")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ScoreUpdateDTO dto) {
        scoreService.updateScore(id, dto, UserContext.getUserId());
        return Result.ok();
    }

    @Operation(summary = "删除乐谱")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scoreService.deleteScore(id, UserContext.getUserId());
        return Result.ok();
    }

    @Operation(summary = "下载文本谱")
    @GetMapping("/{id}/txt")
    public ResponseEntity<Void> downloadTxt(@PathVariable Long id) {
        String url = scoreService.getTxtPresignedUrl(id);
        return ResponseEntity.status(302)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }

    @Operation(summary = "下载MIDI文件")
    @GetMapping("/{id}/midi")
    public ResponseEntity<Void> downloadMidi(@PathVariable Long id) {
        String url = scoreService.getMidiPresignedUrl(id);
        return ResponseEntity.status(302)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }

    @Operation(summary = "获取文本谱内容")
    @GetMapping("/{id}/txt/content")
    public ResponseEntity<String> getTxtContent(@PathVariable Long id) {
        String content = scoreService.getTxtContent(id);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .body(content);
    }

    @Operation(summary = "获取MIDI数据")
    @GetMapping("/{id}/midi/data")
    public ResponseEntity<InputStreamResource> getMidiData(@PathVariable Long id) {
        InputStream is = scoreService.getMidiData(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/midi"))
                .body(new InputStreamResource(is));
    }
}
