package com.etoak.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.etoak.system.entity.ChunkConfig;

public interface ChunkConfigService extends IService<ChunkConfig> {

    /** 获取当前生效的分片配置 */
    ChunkConfig getCurrentConfig();

    /** 保存分片配置 */
    ChunkConfig saveConfig(ChunkConfig config);

    /** 恢复默认配置（500字符 + ["。"]） */
    ChunkConfig resetDefaultConfig();
}
