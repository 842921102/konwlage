package com.ruoyi.kb.portal.mapper;



import java.util.List;

import java.util.Map;

import org.apache.ibatis.annotations.Param;



public interface KbPortalMapper {

    Long countDocuments();

    Long countPublishedDocuments();

    Long countSpaces();

    Long countChatMessages();

    Long countTodayChatMessages();

    Long countIssuesByStatus(@Param("status") String status);

    Long countHitKnowledgeMessages();

    Long countFeedbackUseful();

    Long countFeedbackTotal();

    Long countPublishedBySpaceId(@Param("spaceId") Long spaceId);

    List<Map<String, Object>> selectRecentDocuments(@Param("limit") int limit);

    List<Map<String, Object>> selectRecentDocumentsBySpaces(@Param("spaceIds") List<Long> spaceIds, @Param("limit") int limit);

    List<Map<String, Object>> searchDocuments(@Param("keyword") String keyword, @Param("spaceId") Long spaceId, @Param("limit") int limit);

    List<Map<String, Object>> searchFaq(@Param("keyword") String keyword, @Param("spaceId") Long spaceId, @Param("limit") int limit);

    List<Map<String, Object>> searchChatHistory(@Param("keyword") String keyword, @Param("userId") Long userId, @Param("spaceId") Long spaceId, @Param("limit") int limit);

    List<Map<String, Object>> selectHotQuestions(@Param("limit") int limit);

    List<Map<String, Object>> selectHotDocuments(@Param("limit") int limit);

    List<Map<String, Object>> selectFaqSuggestions(@Param("limit") int limit);

    List<Map<String, Object>> selectFaqSuggestionsBySpaces(@Param("spaceIds") List<Long> spaceIds, @Param("limit") int limit);

    List<Map<String, Object>> selectHotQuestionsBySpaces(@Param("spaceIds") List<Long> spaceIds, @Param("limit") int limit);

    List<Map<String, Object>> selectUserRecentQuestions(@Param("userId") Long userId, @Param("spaceIds") List<Long> spaceIds, @Param("limit") int limit);

    List<Map<String, Object>> selectUsefulQuestionsBySpaces(@Param("spaceIds") List<Long> spaceIds, @Param("limit") int limit);

    List<Map<String, Object>> selectHotDocumentQuestions(@Param("spaceIds") List<Long> spaceIds, @Param("limit") int limit);

    List<Map<String, Object>> selectKnowledgeGaps(@Param("limit") int limit);

    List<Map<String, Object>> selectKnowledgeGapsBySpaces(@Param("spaceIds") List<Long> spaceIds,
            @Param("userId") Long userId, @Param("limit") int limit);

    List<Map<String, Object>> selectSpaceUsage(@Param("limit") int limit);

    List<Map<String, Object>> selectSpaceUsageBySpaces(@Param("spaceIds") List<Long> spaceIds,
            @Param("limit") int limit);

    Long countDocumentsBySpaces(@Param("spaceIds") List<Long> spaceIds);

    Long countPublishedDocumentsBySpaces(@Param("spaceIds") List<Long> spaceIds);

    Long countChatMessagesBySpaces(@Param("spaceIds") List<Long> spaceIds);

    Long countTodayChatMessagesBySpaces(@Param("spaceIds") List<Long> spaceIds);

    Long countIssuesByStatusAndSpaces(@Param("status") String status, @Param("spaceIds") List<Long> spaceIds,
            @Param("userId") Long userId);

    Long countHitKnowledgeMessagesBySpaces(@Param("spaceIds") List<Long> spaceIds);

    Long countFeedbackUsefulBySpaces(@Param("spaceIds") List<Long> spaceIds);

    Long countFeedbackTotalBySpaces(@Param("spaceIds") List<Long> spaceIds);

    List<Map<String, Object>> selectSpacesWithDocCount(@Param("spaceIds") List<Long> spaceIds);

}

