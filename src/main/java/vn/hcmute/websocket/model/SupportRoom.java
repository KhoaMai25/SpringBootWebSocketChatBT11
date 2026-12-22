package vn.hcmute.websocket.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportRoom {

    private String roomId;
    private String customerName;
    private String topic;
    private String status;
    private String createdAt;
    private String lastMessage;
    private String lastMessageAt;
    private int unreadCount;

    @Builder.Default
    private List<ChatMessage> messages = new ArrayList<>();
}
