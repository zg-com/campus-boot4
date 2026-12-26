package com.etoak.system.controller;

import com.etoak.system.service.KnowledgeDocService;
import com.etoak.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeDocService knowledgeDocService;

    /** 1. 上传文档并向量化入库 */
    @PostMapping("/upload")
    public ResultVO<String> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") String category) {
        knowledgeDocService.uploadDocument(file, category);
        return ResultVO.success("上传并解析入库成功");
    }

    /** 2. 获取知识库列表与统计卡片数据 */
    @GetMapping("/list")
    public ResultVO<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ResultVO.success(knowledgeDocService.getKnowledgeList(pageNum, pageSize));
    }

    /** 3. 删除文档（同步清理 Milvus + MySQL） */
    @DeleteMapping("/{id}")
    public ResultVO<String> delete(@PathVariable Long id) {
        knowledgeDocService.deleteDocument(id);
        return ResultVO.success("删除成功");
    }
}
