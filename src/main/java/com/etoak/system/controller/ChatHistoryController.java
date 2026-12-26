package com.etoak.system.controller;

import com.etoak.system.entity.ChatMessage;
import com.etoak.system.entity.ChatSession;
import com.etoak.system.service.ChatHistoryService;
import com.etoak.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatHistoryController {

    @Autowired
    private ChatHistoryService chatHistoryService;

    /** 1. 创建新会话 */
    @PostMapping("/session")
    public ResultVO<ChatSession> createSession(@RequestParam Integer userId, @RequestParam String title) {
        return ResultVO.success(chatHistoryService.createSession(userId, title));
    }

    /** 2. 查询某用户的全部历史会话 */
    @GetMapping("/sessions")
    public ResultVO<List<ChatSession>> listSessions(@RequestParam Integer userId) {
        return ResultVO.success(chatHistoryService.getUserSessions(userId));
    }

    /** 3. 查询某个会话的历史聊天记录 */
    @GetMapping("/messages/{sessionId}")
    public ResultVO<List<ChatMessage>> listMessages(@PathVariable Long sessionId) {
        return ResultVO.success(chatHistoryService.getSessionMessages(sessionId));
    }

    /** 4. 删除某个会话 */
    @DeleteMapping("/session/{sessionId}")
    public ResultVO<String> deleteSession(@PathVariable Long sessionId) {
        chatHistoryService.deleteSession(sessionId);
        return ResultVO.success("删除成功");
    }
}
