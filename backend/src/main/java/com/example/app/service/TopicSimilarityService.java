package com.example.app.service;

import com.example.app.entity.Topic;
import com.example.app.repository.TopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TopicSimilarityService {

    @Autowired
    private TopicRepository topicRepository;

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "的", "了", "和", "是", "在", "我", "有", "个", "人", "这",
        "不", "也", "就", "你", "会", "可", "能", "对", "与", "及",
        "为", "或", "等", "其", "将", "把", "被", "由", "用", "通过",
        "一个", "进行", "实现", "系统", "设计", "研究", "分析", "开发"
    ));

    public double calculateSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null) return 0.0;
        if (text1.isEmpty() || text2.isEmpty()) return 0.0;

        List<String> words1 = tokenize(text1);
        List<String> words2 = tokenize(text2);

        Set<String> set1 = new HashSet<>(words1);
        Set<String> set2 = new HashSet<>(words2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        double jaccard = (double) intersection.size() / unionSize(set1, set2);

        double cosine = calculateCosine(words1, words2);

        return 0.6 * cosine + 0.4 * jaccard;
    }

    private List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (char c : text.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                current.append(c);
            } else if (current.length() > 0) {
                String word = current.toString();
                if (word.length() >= 2 && !STOP_WORDS.contains(word)) {
                    tokens.add(word);
                }
                current = new StringBuilder();
            }
        }

        if (current.length() > 0) {
            String word = current.toString();
            if (word.length() >= 2 && !STOP_WORDS.contains(word)) {
                tokens.add(word);
            }
        }

        return tokens;
    }

    private int unionSize(Set<String> set1, Set<String> set2) {
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        return union.size();
    }

    private double calculateCosine(List<String> words1, List<String> words2) {
        Map<String, Integer> freq1 = new HashMap<>();
        Map<String, Integer> freq2 = new HashMap<>();

        for (String word : words1) {
            freq1.put(word, freq1.getOrDefault(word, 0) + 1);
        }
        for (String word : words2) {
            freq2.put(word, freq2.getOrDefault(word, 0) + 1);
        }

        Set<String> allWords = new HashSet<>();
        allWords.addAll(freq1.keySet());
        allWords.addAll(freq2.keySet());

        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;

        for (String word : allWords) {
            int count1 = freq1.getOrDefault(word, 0);
            int count2 = freq2.getOrDefault(word, 0);
            dotProduct += count1 * count2;
            norm1 += count1 * count1;
            norm2 += count2 * count2;
        }

        if (norm1 == 0 || norm2 == 0) return 0;
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    public List<Map<String, Object>> findSimilarTopics(Long topicId, double threshold) {
        Topic target = topicRepository.findById(topicId).orElse(null);
        if (target == null) return Collections.emptyList();

        List<Topic> allTopics = topicRepository.findAll();
        List<Map<String, Object>> results = new ArrayList<>();

        String targetText = target.getTitle() + " " +
                            (target.getDescription() != null ? target.getDescription() : "") + " " +
                            (target.getRequirements() != null ? target.getRequirements() : "");

        for (Topic topic : allTopics) {
            if (topic.getTopicId().equals(topicId)) continue;

            String compareText = topic.getTitle() + " " +
                               (topic.getDescription() != null ? topic.getDescription() : "") + " " +
                               (topic.getRequirements() != null ? topic.getRequirements() : "");

            double similarity = calculateSimilarity(targetText, compareText);

            if (similarity >= threshold) {
                Map<String, Object> result = new HashMap<>();
                result.put("topicId", topic.getTopicId());
                result.put("title", topic.getTitle());
                result.put("similarity", Math.round(similarity * 100) / 100.0);
                result.put("teacherId", topic.getTeacherId());
                results.add(result);
            }
        }

        results.sort((a, b) -> Double.compare((Double) b.get("similarity"), (Double) a.get("similarity")));

        return results;
    }

    public Map<String, Object> checkSimilarity(String title, String description, String requirements) {
        String fullText = title + " " + (description != null ? description : "") + " " +
                         (requirements != null ? requirements : "");

        List<Topic> allTopics = topicRepository.findAll();
        List<Map<String, Object>> similarTopics = new ArrayList<>();
        double maxSimilarity = 0;
        Long mostSimilarId = null;

        for (Topic topic : allTopics) {
            String compareText = topic.getTitle() + " " +
                               (topic.getDescription() != null ? topic.getDescription() : "") + " " +
                               (topic.getRequirements() != null ? topic.getRequirements() : "");

            double similarity = calculateSimilarity(fullText, compareText);

            if (similarity > maxSimilarity) {
                maxSimilarity = similarity;
                mostSimilarId = topic.getTopicId();
            }

            if (similarity >= 0.3) {
                Map<String, Object> similar = new HashMap<>();
                similar.put("topicId", topic.getTopicId());
                similar.put("title", topic.getTitle());
                similar.put("similarity", Math.round(similarity * 100) / 100.0);
                similarTopics.add(similar);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("maxSimilarity", Math.round(maxSimilarity * 100) / 100.0);
        result.put("mostSimilarTopicId", mostSimilarId);
        result.put("similarTopics", similarTopics);
        result.put("isDuplicate", maxSimilarity >= 0.7);

        return result;
    }
}