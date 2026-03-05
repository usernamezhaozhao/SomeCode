//package com.qi.utils.websocket;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.node.ArrayNode;
//import com.fasterxml.jackson.databind.node.ObjectNode;
//import org.springframework.web.socket.CloseStatus;
//import org.springframework.web.socket.TextMessage;
//import org.springframework.web.socket.WebSocketSession;
//import org.springframework.web.socket.handler.TextWebSocketHandler;
//
//import java.io.IOException;
//import java.time.Instant;
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.CopyOnWriteArraySet;
//
//public class OnlineCountWebSocketHandler extends TextWebSocketHandler {
//
//    // 存储所有在线会话（用于人数统计）
//    private static final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
//    // 存储会话与用户昵称的映射
//    private static final ConcurrentHashMap<WebSocketSession, String> userNicknames = new ConcurrentHashMap<>();
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Override
//    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
//        sessions.add(session);
//        // 不立即加入昵称，等待客户端发送 join 消息
//        broadcastOnlineCount();
//    }
//
//    @Override
//    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
//        String nickname = userNicknames.remove(session);
//        sessions.remove(session);
//        if (nickname != null) {
//            // 可选：广播离开消息
//            broadcastSystemMessage(nickname + " 离开了聊天室");
//            broadcastUserList(); // 用户离开，更新列表
//        }
//        broadcastOnlineCount();
//    }
//
//    @Override
//    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
//        String payload = message.getPayload();
//        JsonNode root = objectMapper.readTree(payload);
//        String type = root.path("type").asText();
//        root.path("content").asText();
//        String content;
//        switch (type) {
//            case "join":
//                String nickname = root.path("nickname").asText("匿名");
//                // 检查昵称是否已存在
//                if (userNicknames.containsValue(nickname)) {
//                    // 发送错误消息，然后关闭连接
//                    ObjectNode errorMsg = objectMapper.createObjectNode();
//                    errorMsg.put("type", "error");
//                    errorMsg.put("message", "昵称已被使用，请更换");
//                    session.sendMessage(new TextMessage(errorMsg.toString()));
//                    session.close(CloseStatus.POLICY_VIOLATION);
//                    return;
//                }
//                userNicknames.put(session, nickname);
//                broadcastSystemMessage(nickname + " 加入了聊天室");
//                broadcastUserList(); // 广播更新后的用户列表
//                break;
//
//            case "message":
//                content = root.path("content").asText();
//                String sender = userNicknames.get(session);
//                if (sender != null && content != null && !content.trim().isEmpty()) {
//                    broadcastChatMessage(sender, content.trim());
//                }
//                break;
//
//            case "private":
//                String toNickname = root.path("to").asText();
//                content = root.path("content").asText();
//                String fromNickname = userNicknames.get(session);
//                if (fromNickname == null) {
//                    return; // 尚未 join，忽略
//                }
//                if (content == null || content.trim().isEmpty()) {
//                    return;
//                }
//                // 查找目标会话
//                WebSocketSession targetSession = null;
//                for (Map.Entry<WebSocketSession, String> entry : userNicknames.entrySet()) {
//                    if (entry.getValue().equals(toNickname)) {
//                        targetSession = entry.getKey();
//                        break;
//                    }
//                }
//                if (targetSession == null) {
//                    // 目标不在线，给发送者返回错误
//                    ObjectNode errorMsg = objectMapper.createObjectNode();
//                    errorMsg.put("type", "error");
//                    errorMsg.put("message", "用户 " + toNickname + " 不在线");
//                    session.sendMessage(new TextMessage(errorMsg.toString()));
//                    return;
//                }
//                // 构造私聊消息
//                long timestamp = Instant.now().toEpochMilli();
//                ObjectNode privateMsg = objectMapper.createObjectNode();
//                privateMsg.put("type", "private");
//                privateMsg.put("from", fromNickname);
//                privateMsg.put("to", toNickname);
//                privateMsg.put("content", content.trim());
//                privateMsg.put("timestamp", timestamp);
//                TextMessage textMessage = new TextMessage(privateMsg.toString());
//                // 发送给接收者
//                if (targetSession.isOpen()) {
//                    targetSession.sendMessage(textMessage);
//                }
//                // 发送给发送者自己（用于显示在自己聊天窗口）
//                if (session.isOpen()) {
//                    session.sendMessage(textMessage);
//                }
//                break;
//
//            default:
//                // 未知消息类型，忽略
//                break;
//        }
//    }
//
//    @Override
//    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
//        session.close(CloseStatus.SERVER_ERROR);
//    }
//
//    /**
//     * 广播聊天消息给所有在线客户端
//     */
//    private void broadcastChatMessage(String nickname, String content) {
//        long timestamp = Instant.now().toEpochMilli();
//        ObjectNode messageNode = objectMapper.createObjectNode();
//        messageNode.put("type", "chat");
//        messageNode.put("nickname", nickname);
//        messageNode.put("content", content);
//        messageNode.put("timestamp", timestamp);
//
//        TextMessage textMessage = new TextMessage(messageNode.toString());
//        for (WebSocketSession session : sessions) {
//            try {
//                if (session.isOpen()) {
//                    session.sendMessage(textMessage);
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//                sessions.remove(session);
//                userNicknames.remove(session);
//            }
//        }
//    }
//
//    /**
//     * 广播系统消息（如用户加入/离开）
//     */
//    private void broadcastSystemMessage(String systemMessage) {
//        ObjectNode messageNode = objectMapper.createObjectNode();
//        messageNode.put("type", "system");
//        messageNode.put("message", systemMessage);
//        TextMessage textMessage = new TextMessage(messageNode.toString());
//        for (WebSocketSession session : sessions) {
//            try {
//                if (session.isOpen()) {
//                    session.sendMessage(textMessage);
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//                sessions.remove(session);
//                userNicknames.remove(session);
//            }
//        }
//    }
//
//    /**
//     * 广播在线人数（原有功能）
//     */
//    private void broadcastOnlineCount() {
//        int count = sessions.size();
//        TextMessage message = new TextMessage(String.valueOf(count));
//        for (WebSocketSession session : sessions) {
//            try {
//                if (session.isOpen()) {
//                    session.sendMessage(message);
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//                sessions.remove(session);
//                userNicknames.remove(session);
//            }
//        }
//    }
//
//    // 对外提供在线人数查询（可选）
//    public static int getSessionsSize() {
//        return sessions.size();
//    }
//
//    private void broadcastUserList() {
//        ObjectNode listMsg = objectMapper.createObjectNode();
//        listMsg.put("type", "userList");
//        ArrayNode users = listMsg.putArray("users");
//        for (String name : userNicknames.values()) {
//            users.add(name);
//        }
//        TextMessage message = new TextMessage(listMsg.toString());
//        sessions.forEach(session -> {
//            try {
//                if (session.isOpen()) session.sendMessage(message);
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        });
//    }
//}