package com.etoak.system.controller;

import com.etoak.system.entity.ChunkConfig;
import com.etoak.system.service.ChunkConfigService;
import com.etoak.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chunk")
public class ChunkConfigController {

    @Autowired
    private ChunkConfigService chunkConfigService;

    /** 1. 页面加载时获取当前配置 */
    @GetMapping("/config")
    public ResultVO<ChunkConfig> getConfig() {
        return ResultVO.success(chunkConfigService.getCurrentConfig());
    }

    /** 2. 点击“保存配置”按钮 */
    @PostMapping("/config")
    public ResultVO<ChunkConfig> saveConfig(@RequestBody ChunkConfig config) {
        return ResultVO.success(chunkConfigService.saveConfig(config));
    }

    /** 3. 点击“恢复默认配置”按钮 */
    @PostMapping("/reset")
    public ResultVO<ChunkConfig> resetConfig() {
        return ResultVO.success(chunkConfigService.resetDefaultConfig());
    }
}
