<template>
  <div class="chat-container">
    <h1>WebSocket 聊天室</h1>
    <p>当前在线人数：{{ onlineCount }}</p>

    <!-- 昵称设置 -->
    <div v-if="!nickname" class="nickname-setup">
      <input v-model="tempNickname" placeholder="输入你的昵称" @keyup.enter="setNickname" />
      <button @click="setNickname">进入聊天室</button>
    </div>

    <!-- 聊天主界面 -->
    <div v-else class="chat-main">
        <div class="chat-layout">
            <!-- 用户列表侧边栏 -->
            <div class="user-sidebar">
            <h3>在线用户 ({{ onlineUsers.length }})</h3>
            <ul>
                <li v-for="user in onlineUsers" :key="user"
                    :class="{ active: selectedPrivateTarget === user, myself: user === nickname }"
                    @click="selectPrivateTarget(user)">
                {{ user }} {{ user === nickname ? '(我)' : '' }}
                </li>
            </ul>
            </div>
            <!-- 聊天区域 -->
            <div class="chat-area">
            <div class="message-list" ref="messageList">
                <div v-for="(msg, index) in messages" :key="index" class="message-item" :class="msg.type">
                <!-- 系统消息 -->
                <span v-if="msg.type === 'system'" class="system-message">{{ msg.message }}</span>
                <!-- 群聊消息 -->
                <template v-else-if="msg.type === 'chat'">
                    <span class="nickname">{{ msg.nickname }}:</span>
                    <span class="content">{{ msg.content }}</span>
                    <span class="timestamp">{{ formatTime(msg.timestamp) }}</span>
                </template>
                <!-- 私聊消息 -->
                <template v-else-if="msg.type === 'private'">
                    <span class="private-tag">[私聊]</span>
                    <span class="nickname">{{ msg.from }}:</span>
                    <span class="content">{{ msg.content }}</span>
                    <span class="timestamp">{{ formatTime(msg.timestamp) }}</span>
                </template>
                </div>
            </div>
            <!-- 输入区域增加私聊提示 -->
            <div class="input-area">
                <div v-if="selectedPrivateTarget" class="private-indicator">
                正在私聊 <strong>{{ selectedPrivateTarget }}</strong>
                <button @click="selectedPrivateTarget = ''">取消</button>
                </div>
                <div class="input-row">
                <input v-model="newMessage" placeholder="输入消息..." @keyup.enter="sendMessage" />
                <button @click="sendMessage" :disabled="!newMessage.trim()">发送</button>
                </div>
            </div>
            </div>
        </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount, nextTick } from "vue";

export default {
  setup() {
    const onlineCount = ref(0);
    const nickname = ref(localStorage.getItem("chatNickname") || "");
    const tempNickname = ref("");
    const messages = ref([]);
    const newMessage = ref("");
    const messageList = ref(null);
    const onlineUsers = ref([]);          // 在线用户列表
    const selectedPrivateTarget = ref(''); // 当前私聊对象昵称
    let ws = null;
    let reconnectTimeout = null;

    // 设置昵称
    const setNickname = () => {
      const name = tempNickname.value.trim();
      if (name) {
        nickname.value = name;
        localStorage.setItem("chatNickname", name);
        // 如果 WebSocket 已连接，发送 join 消息
        if (ws && ws.readyState === WebSocket.OPEN) {
          ws.send(JSON.stringify({ type: "join", nickname: name }));
        }
      }
    };

    // 格式化时间
    const formatTime = (timestamp) => {
      const date = new Date(timestamp);
      return `${date.getHours().toString().padStart(2, "0")}:${date.getMinutes().toString().padStart(2, "0")}`;
    };

    // 连接 WebSocket
    const connectWebSocket = () => {
      ws = new WebSocket("ws://localhost:1000/online-count"); // 根据实际修改

      ws.onopen = () => {
        console.log("WebSocket 连接已建立");
        // 如果已有昵称，发送 join 消息
        if (nickname.value) {
          ws.send(JSON.stringify({ type: "join", nickname: nickname.value }));
        }
      };

      ws.onmessage = (event) => {
        try {
            const data = JSON.parse(event.data);
            if (data.type === 'chat') {
            messages.value.push({ type: 'chat', nickname: data.nickname, content: data.content, timestamp: data.timestamp });
            } else if (data.type === 'system') {
            messages.value.push({ type: 'system', message: data.message });
            } else if (data.type === 'userList') {
            onlineUsers.value = data.users; // 更新在线用户列表
            } else if (data.type === 'private') {
            // 私聊消息，增加一个字段标识是私聊
            messages.value.push({
                type: 'private',
                from: data.from,
                to: data.to,
                content: data.content,
                timestamp: data.timestamp,
            });
            } else if (data.type === 'error') {
            alert('错误: ' + data.message); // 简单提示，或显示在聊天区域
            } else {
            onlineCount.value = parseInt(event.data);
            }
        } catch {
            onlineCount.value = parseInt(event.data);
        }
        // 滚动到底部
        nextTick(() => {
            if (messageList.value) {
            messageList.value.scrollTop = messageList.value.scrollHeight;
            }
        });
    };

      ws.onerror = (error) => {
        console.error("WebSocket 错误", error);
      };

      ws.onclose = () => {
        console.log("WebSocket 连接关闭，尝试重连...");
        handleReconnect();
      };
    };

    // 重连逻辑
    const handleReconnect = () => {
      if (reconnectTimeout) return;
      reconnectTimeout = setTimeout(() => {
        console.log("重连中...");
        connectWebSocket();
        reconnectTimeout = null;
      }, 3000);
    };

    // 发送消息
    const sendMessage = () => {
        const content = newMessage.value.trim();
        if (!content || !ws || ws.readyState !== WebSocket.OPEN) return;

        if (selectedPrivateTarget.value) {
            // 发送私聊消息
            ws.send(JSON.stringify({
            type: 'private',
            to: selectedPrivateTarget.value,
            content: content,
            }));
        } else {
            // 发送群聊消息
            ws.send(JSON.stringify({ type: 'message', content }));
        }
        newMessage.value = '';
    };

    const selectPrivateTarget = (targetNickname) => {
        if (targetNickname === nickname.value) {
            alert('不能私聊自己');
            return;
        }
        selectedPrivateTarget.value = selectedPrivateTarget.value === targetNickname ? '' : targetNickname;
    };

    onMounted(() => {
      connectWebSocket();
    });

    onBeforeUnmount(() => {
      if (ws) {
        ws.close();
      }
      if (reconnectTimeout) {
        clearTimeout(reconnectTimeout);
      }
    });

    return {
        onlineCount,
        nickname,
        tempNickname,
        messages,
        newMessage,
        messageList,
        onlineUsers,
        selectedPrivateTarget,
        setNickname,
        sendMessage,
        formatTime,
        selectPrivateTarget,
    };
  },
};
</script>

<style scoped>
.chat-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
  border: 1px solid #ccc;
  border-radius: 8px;
}
.nickname-setup {
  display: flex;
  gap: 10px;
  margin: 20px 0;
}
.nickname-setup input {
  flex: 1;
  padding: 8px;
}
.chat-main {
  display: flex;
  flex-direction: column;
  height: 500px;
}
.message-list {
  flex: 1;
  overflow-y: auto;
  border: 1px solid #eee;
  padding: 10px;
  margin-bottom: 10px;
  background: #fafafa;
}
.message-item {
  margin: 5px 0;
  word-break: break-word;
}
.message-item.system {
  color: #999;
  font-style: italic;
  text-align: center;
  font-size: 0.9em;
}
.message-item.chat .nickname {
  font-weight: bold;
  margin-right: 5px;
  color: #42b983;
}
.message-item.chat .timestamp {
  font-size: 0.7em;
  color: #aaa;
  margin-left: 8px;
}
.input-area {
  display: flex;
  gap: 10px;
}
.input-area input {
  flex: 1;
  padding: 8px;
}
.input-area button {
  padding: 8px 16px;
}
.chat-layout {
  display: flex;
  height: 100%;
  gap: 10px;
}
.user-sidebar {
  width: 150px;
  border-right: 1px solid #ccc;
  padding-right: 10px;
  overflow-y: auto;
}
.user-sidebar ul {
  list-style: none;
  padding: 0;
}
.user-sidebar li {
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
}
.user-sidebar li:hover {
  background-color: #e0e0e0;
}
.user-sidebar li.active {
  background-color: #42b983;
  color: white;
}
.user-sidebar li.myself {
  font-style: italic;
  color: #999;
}
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.message-item.private {
  background-color: #f0f7ff;
  border-left: 3px solid #42b983;
}
.private-tag {
  color: #42b983;
  font-size: 0.8em;
  margin-right: 5px;
}
.private-indicator {
  margin-bottom: 5px;
  padding: 5px;
  background-color: #f0f0f0;
  border-radius: 4px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.private-indicator button {
  padding: 2px 8px;
  font-size: 0.8em;
}
.input-row {
  display: flex;
  gap: 10px;
}
</style>