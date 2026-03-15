package com.pension.verification.service;

import com.pension.verification.dto.QueryDto;
import com.pension.verification.entity.Query;
import com.pension.verification.entity.QueryStatus;
import com.pension.verification.entity.User;
import com.pension.verification.repository.QueryRepository;
import com.pension.verification.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QueryService {

    private final QueryRepository queryRepository;
    private final NotificationService notificationService;

    @Transactional
    public QueryDto create(String subject, String message) {
        User user = CurrentUser.get();
        if (user == null) throw new IllegalStateException("Not authenticated");
        Query q = Query.builder()
                .user(user)
                .subject(subject)
                .message(message)
                .status(QueryStatus.OPEN)
                .build();
        q = queryRepository.save(q);
        return toDto(q);
    }

    public List<QueryDto> listMyQueries() {
        User user = CurrentUser.get();
        if (user == null) throw new IllegalStateException("Not authenticated");
        return queryRepository.findByUserOrderByCreatedAtDesc(user).stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<QueryDto> listOpenForOfficial() {
        return queryRepository.findByStatusOrderByCreatedAtDesc(QueryStatus.OPEN).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public void respond(Long queryId, String responseText) {
        Query q = queryRepository.findById(queryId).orElseThrow(() -> new IllegalArgumentException("Query not found"));
        User official = CurrentUser.get();
        q.setAssignedOfficial(official);
        q.setResponseText(responseText);
        q.setStatus(QueryStatus.CLOSED);
        queryRepository.save(q);
        notificationService.notifyQueryResponse(q.getUser().getId(), q.getId(), "Response to your query: " + q.getSubject() + " - " + responseText);
    }

    private QueryDto toDto(Query q) {
        return QueryDto.builder()
                .id(q.getId())
                .subject(q.getSubject())
                .message(q.getMessage())
                .status(q.getStatus())
                .responseText(q.getResponseText())
                .createdAt(q.getCreatedAt())
                .updatedAt(q.getUpdatedAt())
                .build();
    }
}
