package vn.hcmute.websocket.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import vn.hcmute.websocket.model.ChatMessage;
import vn.hcmute.websocket.model.SupportRoom;
import vn.hcmute.websocket.service.SupportChatService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PageController {

    private final SupportChatService chatService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/customer")
    public String customer() {
        return "customer";
    }

    @GetMapping("/agent")
    public String agent() {
        return "agent";
    }

    @GetMapping("/demo")
    public String demo() {
        return "demo";
    }

    @GetMapping("/api/rooms")
    @ResponseBody
    public List<SupportRoom> getRooms() {
        return chatService.getAllRoomSummaries();
    }

    @GetMapping("/api/rooms/{roomId}/messages")
    @ResponseBody
    public List<ChatMessage> getMessages(@PathVariable String roomId) {
        chatService.markRoomRead(roomId);
        return chatService.getRoomMessages(roomId);
    }

    @PostMapping("/api/rooms/{roomId}/read")
    @ResponseBody
    public void markRead(@PathVariable String roomId) {
        chatService.markRoomRead(roomId);
    }
}
