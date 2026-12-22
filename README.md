# Bài tập 11 (Nâng cao) — Chat Hỗ trợ Khách hàng với WebSocket & Spring Boot

**Sinh viên:** Mai Anh Khoa · **MSSV:** 24110027 · **Môn:** Lập trình Web (HCMUTE)

## 1. Cơ chế hoạt động của WebSocket

WebSocket là giao thức truyền thông **song công toàn phần (Full-Duplex)** chạy trên một kết nối TCP duy nhất (RFC 6455), khắc phục nhược điểm của mô hình HTTP Request–Response truyền thống (polling/long-polling):

1. **HTTP Upgrade Handshake:** Client gửi yêu cầu HTTP `GET /ws-support` kèm header `Upgrade: websocket`, `Connection: Upgrade`, `Sec-WebSocket-Key`. Server chấp nhận và phản hồi `HTTP/1.1 101 Switching Protocols`.
2. **Kết nối liên tục (Persistent Connection):** Sau khi bắt tay thành công, kết nối TCP được giữ mở. Cả Client và Server đều có thể chủ động đẩy dữ liệu (push) bất cứ lúc nào với độ trễ rất thấp và overhead header nhỏ.
3. **STOMP Sub-protocol + SockJS Fallback:**
   - **STOMP** (Simple Text Oriented Messaging Protocol) định nghĩa định dạng khung tin nhắn (`CONNECT`, `SUBSCRIBE`, `SEND`, `MESSAGE`) và mô hình Publish–Subscribe theo destination (`/app/...`, `/topic/...`).
   - **SockJS** tự động chuyển sang phương thức dự phòng (HTTP Streaming / Long Polling) nếu mạng hoặc trình duyệt chặn kết nối WebSocket thuần.

### Luồng hoạt động trong Spring Boot

```
Khách hàng (/customer) ──► SEND /app/chat.join/{roomId}
                           ──► ChatWebSocketController
                               ├──► Broadcast tin chào tới /topic/room/{roomId}
                               └──► Cập nhật danh sách phòng tới /topic/support/rooms

Nhân viên CSKH (/agent) ◄── SUBSCRIBE /topic/support/rooms (nhận phòng mới tức thì)
                        ──► Chọn phòng & SUBSCRIBE /topic/room/{roomId}
                        ──► SEND /app/chat.send/{roomId} ──► Khách hàng nhận ngay lập tức
```

## 2. Chức năng chính

- **Khách hàng (`/customer`):** Nhập tên, chọn chủ đề hỗ trợ, tạo phòng chat riêng (`ROOM-xxxx`), gửi/nhận tin nhắn tức thì, gợi ý câu hỏi nhanh và xem trạng thái nhân viên đang nhập.
- **Nhân viên CSKH (`/agent`):** Dashboard hiển thị danh sách tất cả phiên hỗ trợ đang chờ/đang hoạt động theo thời gian thực (kèm số tin nhắn chưa đọc), tiếp nhận và trả lời nhiều khách hàng song song, câu trả lời nhanh, đánh dấu **Đã giải quyết**.
- **Chế độ Demo Song song (`/demo`):** Hiển thị Khách hàng (trái) và Nhân viên CSKH (phải) trên cùng một màn hình để kiểm thử trực quan.

## 3. Công nghệ sử dụng

- Java 21, Spring Boot 3.3.5, Maven
- `spring-boot-starter-websocket` (STOMP + Simple Message Broker + `SimpMessagingTemplate`)
- Thymeleaf, Bootstrap 5.3, SockJS Client, STOMP.js

## 4. Hướng dẫn chạy

```bash
mvn spring-boot:run
```

Sau khi ứng dụng khởi động trên cổng `8090`, mở trình duyệt tại:
- Trang chủ: `http://localhost:8090/`
- Khách hàng: `http://localhost:8090/customer`
- Nhân viên CSKH: `http://localhost:8090/agent`
- Demo 2 bên song song: `http://localhost:8090/demo`
