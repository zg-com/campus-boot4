package com.etoak.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.etoak.system.entity.KnowledgeDoc;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface KnowledgeDocService extends IService<KnowledgeDoc> {

    /** 上传文档：解析 -> 分片 -> 写入Milvus -> 保存MySQL */
    void uploadDocument(MultipartFile file, String category);

    /** 分页查询列表 + 统计文档总数与分类数量 */
    Map<String, Object> getKnowledgeList(int pageNum, int pageSize);

    /** 联动删除：同时清理 Milvus 向量和 MySQL 记录 */
    void deleteDocument(Long id);
}
