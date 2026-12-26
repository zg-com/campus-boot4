package com.etoak.util;

import org.springframework.ai.transformer.splitter.TextSplitter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class CustomTextSplitter extends TextSplitter {

    private final int chunkSize;
    private final List<String> separators;

    public CustomTextSplitter(int chunkSize, List<String> separators) {
        this.chunkSize = chunkSize;
        this.separators = separators;
    }

    @Override
    protected List<String> splitText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        // 将分隔符组装成后行断言正则，例如 ["。"] -> (?<=。)，切分时保留句尾标点
        String regex = separators.stream()
                .filter(s -> s != null && !s.isEmpty())
                .map(s -> "(?<=" + Pattern.quote(s) + ")")
                .collect(Collectors.joining("|"));

        String[] sentences = regex.isEmpty() ? new String[]{text} : text.split(regex);

        StringBuilder currentChunk = new StringBuilder();
        for (String sentence : sentences) {
            if (sentence.isBlank()) {
                continue;
            }

            // 兜底：如果单句本身就超过 chunkSize，按长度强制切片
            if (sentence.length() > chunkSize) {
                if (!currentChunk.isEmpty()) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk.setLength(0);
                }
                for (int i = 0; i < sentence.length(); i += chunkSize) {
                    chunks.add(sentence.substring(i, Math.min(i + chunkSize, sentence.length())).trim());
                }
                continue;
            }

            // 如果加上当前句子超过阈值，先封存上一块
            if (currentChunk.length() + sentence.length() > chunkSize) {
                chunks.add(currentChunk.toString().trim());
                currentChunk.setLength(0);
            }
            currentChunk.append(sentence);
        }

        if (!currentChunk.isEmpty()) {
            chunks.add(currentChunk.toString().trim());
        }
        return chunks;
    }
}
