package com.example.Chat.service;

import com.example.Chat.dto.DmMessageDto;
import com.example.Chat.dto.PageResponse;
import com.example.Chat.dto.SendDmRequest;
import com.example.Chat.dto.SendDmResponse;
import com.example.Chat.entity.DmMessage;
import com.example.Chat.repository.DmMessageRepository;
import com.example.Chat.util.PageTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DmService {

    private final DmMessageRepository repo;

    public SendDmResponse send(String fromUserArn, SendDmRequest req) {
        DmMessage m = new DmMessage();
        m.setFromUserArn(fromUserArn);
        m.setToUserArn(req.getToUserArn());
        m.setContent(req.getContent());
        m.setType(req.getType() == null ? "STANDARD" : req.getType());
        DmMessage saved = repo.save(m);
        return new SendDmResponse(saved.getId(), "SENT");
    }

    public PageResponse<DmMessageDto> list(String currentUserArn, String otherUserArn, Integer limit, String nextToken) {
        int size = (limit == null || limit <= 0 || limit > 200) ? 50 : limit;
        int offset = PageTokenUtil.decodeOffset(nextToken);

        int pageIndex = offset / size;
        var pageable = PageRequest.of(pageIndex, size);

        List<DmMessage> rows = repo.findConversation(currentUserArn, otherUserArn, pageable);

        int newOffset = offset + rows.size();
        String newToken = rows.size() < size ? null : PageTokenUtil.encodeOffset(newOffset);

        List<DmMessageDto> items = rows.stream().map(m -> DmMessageDto.builder()
                .id(m.getId())
                .fromUserArn(m.getFromUserArn())
                .toUserArn(m.getToUserArn())
                .content(m.getContent())
                .type(m.getType())
                .createdAt(m.getCreatedAt())
                .build()).toList();

        return PageResponse.<DmMessageDto>builder()
                .messages(items)
                .nextToken(newToken)
                .build();
    }
}
