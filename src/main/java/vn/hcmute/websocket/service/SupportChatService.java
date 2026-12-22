package vn.hcmute.websocket.service;

import org.springframework.stereotype.Service;
import vn.hcmute.websocket.model.ChatMessage;
import vn.hcmute.websocket.model.SupportRoom;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SupportChatService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Map<String, SupportRoom> rooms = new ConcurrentHashMap<>();

    public String nowTime() {
        return LocalTime.now().format(TIME_FMT);
    }

    public SupportRoom createOrGetRoom(String roomId, String customerName, String topic) {
        return rooms.computeIfAbsent(roomId, id -> {
            String now = nowTime();
            SupportRoom room = SupportRoom.builder()
                    .roomId(id)
                    .customerName(customerName != null && !customerName.isBlank() ? customerName.trim() : "Khách hàng")
                    .topic(topic != null && !topic.isBlank() ? topic.trim() : "Hỗ trợ chung")
                    .status("WAITING")
                    .createdAt(now)
                    .lastMessage("Khách hàng đã bắt đầu phiên hỗ trợ")
                    .lastMessageAt(now)
                    .unreadCount(1)
                    .messages(Collections.synchronizedList(new ArrayList<>()))
                    .build();

            ChatMessage welcome = ChatMessage.builder()
                    .roomId(id)
                    .sender("Hệ thống CSKH")
                    .senderRole("SYSTEM")
                    .content("Xin chào " + room.getCustomerName() + "! Yêu cầu hỗ trợ về \"" + room.getTopic() + "\" đã được kết nối. Nhân viên hỗ trợ sẽ phản hồi ngay.")
                    .type(ChatMessage.MessageType.JOIN)
                    .timestamp(now)
                    .build();
            room.getMessages().add(welcome);
            return room;
        });
    }

    public ChatMessage addMessage(String roomId, ChatMessage message) {
        SupportRoom room = rooms.get(roomId);
        if (room == null) {
            room = createOrGetRoom(roomId, message.getSender(), message.getTopic());
        }
        String now = nowTime();
        message.setRoomId(roomId);
        message.setTimestamp(now);
        if (message.getType() == null) {
            message.setType(ChatMessage.MessageType.CHAT);
        }

        room.getMessages().add(message);
        room.setLastMessage(message.getContent());
        room.setLastMessageAt(now);

        if ("AGENT".equalsIgnoreCase(message.getSenderRole())) {
            if ("WAITING".equals(room.getStatus())) {
                room.setStatus("ACTIVE");
            }
            room.setUnreadCount(0);
        } else if ("CUSTOMER".equalsIgnoreCase(message.getSenderRole())) {
            room.setUnreadCount(room.getUnreadCount() + 1);
            if ("RESOLVED".equals(room.getStatus())) {
                room.setStatus("WAITING");
            }
        }
        return message;
    }

    public ChatMessage resolveRoom(String roomId, String agentName) {
        SupportRoom room = rooms.get(roomId);
        if (room == null) {
            return null;
        }
        String now = nowTime();
        room.setStatus("RESOLVED");
        room.setUnreadCount(0);
        ChatMessage resolvedMsg = ChatMessage.builder()
                .roomId(roomId)
                .sender(agentName != null && !agentName.isBlank() ? agentName : "Nhân viên hỗ trợ")
                .senderRole("SYSTEM")
                .content("Phiên hỗ trợ đã được đánh dấu ĐÃ GIẢI QUYẾT. Cảm ơn quý khách đã liên hệ!")
                .type(ChatMessage.MessageType.RESOLVED)
                .timestamp(now)
                .build();
        room.getMessages().add(resolvedMsg);
        room.setLastMessage(resolvedMsg.getContent());
        room.setLastMessageAt(now);
        return resolvedMsg;
    }

    public void markRoomRead(String roomId) {
        SupportRoom room = rooms.get(roomId);
        if (room != null) {
            room.setUnreadCount(0);
        }
    }

    public List<SupportRoom> getAllRoomSummaries() {
        List<SupportRoom> list = new ArrayList<>();
        for (SupportRoom r : rooms.values()) {
            list.add(SupportRoom.builder()
                    .roomId(r.getRoomId())
                    .customerName(r.getCustomerName())
                    .topic(r.getTopic())
                    .status(r.getStatus())
                    .createdAt(r.getCreatedAt())
                    .lastMessage(r.getLastMessage())
                    .lastMessageAt(r.getLastMessageAt())
                    .unreadCount(r.getUnreadCount())
                    .build());
        }
        list.sort(Comparator.comparing(SupportRoom::getLastMessageAt).reversed());
        return list;
    }

    public List<ChatMessage> getRoomMessages(String roomId) {
        SupportRoom room = rooms.get(roomId);
        if (room == null) {
            return List.of();
        }
        synchronized (room.getMessages()) {
            return new ArrayList<>(room.getMessages());
        }
    }
}
