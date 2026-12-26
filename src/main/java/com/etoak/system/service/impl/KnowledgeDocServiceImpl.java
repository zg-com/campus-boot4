package com.etoak.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.etoak.exception.ParamException;
import com.etoak.system.entity.ChunkConfig;
import com.etoak.system.entity.KnowledgeDoc;
import com.etoak.system.mapper.KnowledgeDocMapper;
import com.etoak.system.service.ChunkConfigService;
import com.etoak.system.service.KnowledgeDocService;
import com.etoak.util.CustomTextSplitter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KnowledgeDocServiceImpl extends ServiceImpl<KnowledgeDocMapper, KnowledgeDoc>
        implements KnowledgeDocService {

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private ChunkConfigService chunkConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadDocument(MultipartFile file, String category) {
        if (file == null || file.isEmpty()) {
            throw new ParamException("上传文件不能为空");
        }
        if (StringUtils.isBlank(category)) {
            throw new ParamException("请选择文档分类");
        }

        // 1. 使用 Apache Tika 解析文档纯文本（自动兼容 PDF / Word / Excel / TXT）
        TikaDocumentReader reader = new TikaDocumentReader(file.getResource());
        List<Document> rawDocuments = reader.get();
        if (rawDocuments == null || rawDocuments.isEmpty()) {
            throw new ParamException("未能从文件中提取到有效文本内容");
        }

        // 2. 读取当前生效的分片参数，执行分片
        ChunkConfig config = chunkConfigService.getCurrentConfig();
        List<String> separators = JSONUtil.toList(config.getSeparators(), String.class);
        CustomTextSplitter splitter = new CustomTextSplitter(config.getChunkSize(), separators);
        List<Document> splitDocuments = splitter.apply(rawDocuments);
        if (splitDocuments.isEmpty()) {
            throw new ParamException("文档内容为空，无法分片");
        }

        // 3. 先插入 MySQL 记录，拿到自增主键 docId
        KnowledgeDoc docRecord = new KnowledgeDoc();
        docRecord.setFileName(file.getOriginalFilename());
        docRecord.setCategory(category);
        docRecord.setChunkCount(splitDocuments.size());
        docRecord.setCreateTime(LocalDateTime.now());
        this.save(docRecord);

        // 4. 给每个切片打上 metadata 标签，为后续联动删除和过滤做准备
        String docIdStr = String.valueOf(docRecord.getId());
        for (Document doc : splitDocuments) {
            doc.getMetadata().put("docId", docIdStr);
            doc.getMetadata().put("fileName", file.getOriginalFilename());
            doc.getMetadata().put("category", category);
        }

        // 5. 每 10 个切片为一批写入 Milvus，防止大文件触发智谱 Embedding 单次条数上限
        List<List<Document>> batches = ListUtil.partition(splitDocuments, 10);
        for (List<Document> batch : batches) {
            vectorStore.add(batch);
        }
    }

    @Override
    public Map<String, Object> getKnowledgeList(int pageNum, int pageSize) {
        // 按上传时间倒序查出全部文档（校园知识库体量小，直接内存分页可免去 MyBatis-Plus 3.5.15 额外配 jsqlparser 插件）
        List<KnowledgeDoc> allDocs = this.list(
                new LambdaQueryWrapper<KnowledgeDoc>().orderByDesc(KnowledgeDoc::getCreateTime)
        );

        int total = allDocs.size();
        // 统计去重后的分类数量
        long categoryCount = allDocs.stream()
                .map(KnowledgeDoc::getCategory)
                .distinct()
                .count();

        // 计算分页区间
        int fromIndex = Math.max(0, (pageNum - 1) * pageSize);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<KnowledgeDoc> records = fromIndex >= total ? List.of() : allDocs.subList(fromIndex, toIndex);

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("categoryCount", categoryCount);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long id) {
        KnowledgeDoc exist = this.getById(id);
        if (exist == null) {
            throw new ParamException("文档不存在");
        }

        // 1. 按 metadata 中的 docId 删除 Milvus 里的全部切片
        Filter.Expression filter = new FilterExpressionBuilder()
                .eq("docId", String.valueOf(id))
                .build();
        vectorStore.delete(filter);

        // 2. 删除 MySQL 记录
        this.removeById(id);
    }
}
