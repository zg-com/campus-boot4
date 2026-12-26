package com.etoak.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.etoak.exception.ParamException;
import com.etoak.system.entity.ChunkConfig;
import com.etoak.system.mapper.ChunkConfigMapper;
import com.etoak.system.service.ChunkConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class ChunkConfigServiceImpl extends ServiceImpl<ChunkConfigMapper, ChunkConfig>
        implements ChunkConfigService {

    private static final int DEFAULT_ID = 1;
    private static final int DEFAULT_CHUNK_SIZE = 500;
    private static final String DEFAULT_SEPARATORS = "[\"。\"]";

    @Override
    public ChunkConfig getCurrentConfig() {
        ChunkConfig config = this.getById(DEFAULT_ID);
        // 防御性编程：万一表里被误删了记录，自动补一条默认配置
        if (config == null) {
            return resetDefaultConfig();
        }
        return config;
    }

    @Override
    public ChunkConfig saveConfig(ChunkConfig config) {
        if (config.getChunkSize() == null || config.getChunkSize() < 200 || config.getChunkSize() > 2000) {
            throw new ParamException("文本块大小必须在 200 ~ 2000 字符之间");
        }
        if (StringUtils.isBlank(config.getSeparators())) {
            throw new ParamException("文本分段标识符不能为空");
        }

        config.setId(DEFAULT_ID);
        this.saveOrUpdate(config);
        return this.getById(DEFAULT_ID);
    }

    @Override
    public ChunkConfig resetDefaultConfig() {
        ChunkConfig defaultConfig = new ChunkConfig();
        defaultConfig.setId(DEFAULT_ID);
        defaultConfig.setChunkSize(DEFAULT_CHUNK_SIZE);
        defaultConfig.setSeparators(DEFAULT_SEPARATORS);
        this.saveOrUpdate(defaultConfig);
        return this.getById(DEFAULT_ID);
    }
}
