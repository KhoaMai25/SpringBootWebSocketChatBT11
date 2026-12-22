package vn.hcmute.websocket.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import vn.hcmute.websocket.model.ChatMessage;
import vn.hcmute.websocket.model.SupportRoom;
import vn.hcmute.websocket.service.SupportChatService;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final SupportChatService chatService;

    @MessageMapping("/chat.join/{roomId}")
    public void joinRoom(@DestinationVariable String roomId, @Payload ChatMessage payload) {
        SupportRoom room = chatService.createOrGetRoom(roomId, payload.getSender(), payload.getTopic());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, room.getMessages().get(room.getMessages().size() - 1));
        broadcastRoomList();
    }

    @MessageMapping("/chat.send/{roomId}")
    public void sendMessage(@DestinationVariable String roomId, @Payload ChatMessage payload) {
        ChatMessage saved = chatService.addMessage(roomId, payload);
        messagingTemplate.convertAndSend("/topic/room/" + roomId, saved);
        broadcastRoomList();
    }

    @MessageMapping("/chat.typing/{roomId}")
    public void typing(@DestinationVariable String roomId, @Payload ChatMessage payload) {
        payload.setRoomId(roomId);
        payload.setType(ChatMessage.MessageType.TYPING);
        messagingTemplate.convertAndSend("/topic/typing/" + roomId, payload);
    }

    @MessageMapping("/chat.resolve/{roomId}")
    public void resolve(@DestinationVariable String roomId, @Payload ChatMessage payload) {
        ChatMessage resolved = chatService.resolveRoom(roomId, payload.getSender());
        if (resolved != null) {
            messagingTemplate.convertAndSend("/topic/room/" + roomId, resolved);
            broadcastRoomList();
        }
    }

    private void broadcastRoomList() {
        messagingTemplate.convertAndSend("/topic/support/rooms", chatService.getAllRoomSummaries());
    }
}
