package vn.hcmute.websocket.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {

    public enum MessageType {
        CHAT, JOIN, LEAVE, TYPING, RESOLVED
    }

    private String roomId;
    private String sender;
    private String senderRole;
    private String content;
    private String topic;
    private MessageType type;
    private String timestamp;
}
