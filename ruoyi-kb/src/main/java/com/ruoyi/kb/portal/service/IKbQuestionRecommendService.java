package com.ruoyi.kb.portal.service;

import java.util.List;
import java.util.Map;

public interface IKbQuestionRecommendService {

    List<Map<String, Object>> recommend(Long userId, int limit);
}
