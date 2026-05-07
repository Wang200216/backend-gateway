package com.example.live.service;

import com.example.live.model.Stream;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 直播流服务
 */
@Service
public class StreamService {

    private final List<Stream> streams;

    public StreamService(List<Stream> streams) {
        this.streams = streams;
    }

    public List<Stream> getAllStreams() {
        return streams;
    }

    public Stream getStreamById(String id) {
        return streams.stream()
                .filter(stream -> stream.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Stream getActiveStream() {
        return streams.stream()
                .filter(Stream::getEnabled)
                .findFirst()
                .orElse(null);
    }

    public Stream createStream(Stream stream) {
        Stream newStream = Stream.builder()
                .id(UUID.randomUUID().toString())
                .name(stream.getName())
                .url(stream.getUrl())
                .type(stream.getType())
                .enabled(stream.getEnabled() != null ? stream.getEnabled() : false)
                .description(stream.getDescription())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        streams.add(newStream);
        return newStream;
    }

    public Stream updateStream(String id, Stream stream) {
        int index = -1;
        for (int i = 0; i < streams.size(); i++) {
            if (streams.get(i).getId().equals(id)) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            return null;
        }

        Stream existing = streams.get(index);
        Stream updated = Stream.builder()
                .id(existing.getId())
                .name(stream.getName() != null ? stream.getName() : existing.getName())
                .url(stream.getUrl() != null ? stream.getUrl() : existing.getUrl())
                .type(stream.getType() != null ? stream.getType() : existing.getType())
                .enabled(stream.getEnabled() != null ? stream.getEnabled() : existing.getEnabled())
                .description(stream.getDescription() != null ? stream.getDescription() : existing.getDescription())
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        streams.set(index, updated);
        return updated;
    }

    public boolean deleteStream(String id) {
        return streams.removeIf(stream -> stream.getId().equals(id));
    }
}