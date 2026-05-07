package com.aiwork.helper.ai.context;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tracks active AI requests so tool calls running on model/client worker threads
 * can still resolve the current user when ThreadLocal context is not propagated.
 */
public final class AiRequestContext {

    private static final Map<String, AtomicInteger> ACTIVE_USERS = new ConcurrentHashMap<>();

    private AiRequestContext() {
    }

    public static String begin(String userId) {
        String requestId = UUID.randomUUID().toString();
        if (userId != null && !userId.isBlank()) {
            ACTIVE_USERS.computeIfAbsent(userId, ignored -> new AtomicInteger()).incrementAndGet();
        }
        return requestId;
    }

    public static void end(String userId, String requestId) {
        if (userId == null || userId.isBlank() || requestId == null) {
            return;
        }
        ACTIVE_USERS.computeIfPresent(userId, (ignored, count) ->
                count.decrementAndGet() <= 0 ? null : count);
    }

    public static String getSingleActiveUserId() {
        if (ACTIVE_USERS.size() != 1) {
            return null;
        }
        var entry = ACTIVE_USERS.entrySet().iterator().next();
        return entry.getValue().get() > 0 ? entry.getKey() : null;
    }
}
