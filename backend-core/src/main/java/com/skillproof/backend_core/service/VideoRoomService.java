package com.skillproof.backend_core.service;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class VideoRoomService {

    @Value("${video.jitsi-base-url:https://meet.jit.si}")
    private String jitsiBaseUrl;

    public Map<String, String> createRoom(String roomName) {
        String safeRoom = sanitizeRoomName(roomName);
        String normalizedBase = normalizeBaseUrl(jitsiBaseUrl);
        String roomUrl = normalizedBase + "/" + safeRoom;

        return Map.of(
            "provider", "JITSI",
            "roomId", safeRoom,
            "url", roomUrl,
            "recruiterJoinUrl", roomUrl,
            "candidateJoinUrl", roomUrl
        );
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "https://meet.jit.si";
        }

        String trimmed = baseUrl.trim();
        if (trimmed.endsWith("/")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private String sanitizeRoomName(String roomName) {
        String fallback = "skillproof-interview-room";
        if (roomName == null || roomName.isBlank()) {
            return fallback;
        }

        String cleaned = roomName.trim().replaceAll("[^a-zA-Z0-9_-]", "-");
        return cleaned.isBlank() ? fallback : cleaned;
    }
}
