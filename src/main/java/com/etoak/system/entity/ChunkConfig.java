package com.etoak.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("chunk_config")
public class ChunkConfig {

    @TableId
    private Integer id;

    /** 每个切片的大小（字符数，200 ~ 2000） */
    private Integer chunkSize;

    /** 文本分段标识符（数据库存 JSON 字符串，如 ["。"]） */
    private String separators;

    private LocalDateTime updateTime;
}
