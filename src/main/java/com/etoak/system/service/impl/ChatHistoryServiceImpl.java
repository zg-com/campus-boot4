package com.etoak.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.etoak.system.entity.ChatMessage;
import com.etoak.system.entity.ChatSession;
import com.etoak.system.mapper.ChatMessageMapper;
import com.etoak.system.mapper.ChatSessionMapper;
import com.etoak.system.service.ChatHistoryService;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatHistoryServiceImpl implements ChatHistoryService {

    @Autowired
    private ChatSessionMapper sessionMapper;

    @Autowired
    private ChatMessageMapper messageMapper;

    @Override
    public ChatSession createSession(Integer userId, String firstMsg) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        // 截取前 16 个字作为左侧栏标题
        String title = (firstMsg == null || firstMsg.isBlank()) ? "新对话" : firstMsg.trim();
        session.setTitle(title.length() > 16 ? title.substring(0, 16) + "..." : title);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        sessionMapper.insert(session);
        return session;
    }

    @Override
    public List<ChatSession> getUserSessions(Integer userId) {
        return sessionMapper.selectList(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getUserId, userId)
                        .orderByDesc(ChatSession::getUpdateTime)
        );
    }

    @Override
    public List<ChatMessage> getSessionMessages(Long sessionId) {
        return messageMapper.selectList(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getSessionId, sessionId)
                        .orderByAsc(ChatMessage::getId)
        );
    }

    @Override
    public List<Message> getRecentAiMessages(Long sessionId, int limit) {
        List<ChatMessage> all = getSessionMessages(sessionId);
        int start = Math.max(0, all.size() - limit);
        List<ChatMessage> recent = all.subList(start, all.size());

        // 把数据库记录转换成 Spring AI 认识的历史对话对象
        List<Message> result = new ArrayList<>();
        for (ChatMessage m : recent) {
            if ("user".equals(m.getRole())) {
                result.add(new UserMessage(m.getContent()));
            } else {
                result.add(new AssistantMessage(m.getContent()));
            }
        }
        return result;
    }

    @Override
    public void saveMessage(Long sessionId, String role, String content) {
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(sessionId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setCreateTime(LocalDateTime.now());
        messageMapper.insert(msg);

        // 顺手刷新会话的最后活跃时间，让最近聊过的会话排在左侧最上面
        ChatSession session = new ChatSession();
        session.setId(sessionId);
        session.setUpdateTime(LocalDateTime.now());
        sessionMapper.updateById(session);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId) {
        messageMapper.delete(
                new LambdaQueryWrapper<ChatMessage>().eq(ChatMessage::getSessionId, sessionId)
        );
        sessionMapper.deleteById(sessionId);
    }
}
