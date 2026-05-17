<template>
  <el-main style="padding: 0; display: flex; justify-content: space-between; overflow: hidden">
    <!-- 历史对话 -->
    <div class="chat-history" :class="{ 'collapsed': isCollapsed }">
      <div class="chat-history-header">
        <el-button v-if="!isCollapsed" class="chat-new" type="primary" plain size="medium" icon="el-icon-plus" @click="creatChat" style="width: 160px">新建对话</el-button>
        <!-- <el-button v-if="!isCollapsed" class="search-chat" circle size="small" icon="el-icon-search"></el-button> -->
        <el-button class="toggle-chat" size="medium" @click="toggleHistory" :icon="isCollapsed ? 'el-icon-d-arrow-right' : 'el-icon-d-arrow-left'">
          {{ isCollapsed ? '展开' : '折叠' }}
        </el-button>
      </div>

      <div v-show="!isCollapsed" class="history-list">
        <div
          v-for="(history) in historyMessages"
          :key="history.dialogueId"
          class="history-item"
          :class="{ 'selected': history === selectedHistoryId }"
          @click="loadHistory(history.dialogueId)">
          <span class="preview-text">{{ history.preview }}</span>
          <el-button
              icon="el-icon-delete"
              class="delete-btn"
              size="small"
              @click.stop="deleteHistory(history.dialogueId)"
          />
        </div>
      </div>
    </div>

    <!-- 对话框 -->
    <div class="chat-container">
      <div class="chat-header">小医仙</div>
      <div class="chat-window" ref="chatWindow">
        <div v-for="message in messages" :key="message.id" :class="['message', message.type]">
          <!-- 用户头像 -->
          <img v-if="message.type === 'user'" :src="avatarPath" alt="User Avatar" class="avatar" />
          <!-- Bot头像 -->
          <img v-if="message.type === 'bot'" src="@/assets/ai.webp" alt="Bot Avatar" class="avatar" />
          <div class="message-content">{{ message.content }}</div>
        </div>
      </div>
      <div class="chat-input">
        <!-- 添加 maxlength 属性，限制输入字数 -->
        <el-input
            v-model="inputMessage"
            placeholder="请输入您的问题"
            @keyup.enter.native="sendMessage"
            :maxlength="maxLength"
        />
        <el-button type="warning" @click="sendMessage">发 送</el-button>
      </div>
    </div>
  </el-main>
</template>

<script>
import {dialoguesHistory, getDialogues, createDialogAPI, deleteDialogueAPI} from "@/api/studentUser";  // 引入长轮询函数
import { mapState } from 'vuex';

export default {
  data() {
    return {
      inputMessage: '',
      messages: [],
      historyMessages: [],
      selectedHistoryId: null,
      pollingActive: false,  // 是否正在长轮询
      isEnd: false,  // 标记是否结束轮询
      currentAiMessageId: null,  // 当前正在回复的 AI 消息的 ID
      isCollapsed: false,  // 控制历史对话面板是否折叠
      chatWindowRef: null,
      maxLength: 200,  // 限制输入框的最大字符数
    };
  },
  mounted() {
    this.fetchDialogues();
  },
  computed: {
    ...mapState(['avatarPath'])
  },
  methods: {
    // 新建对话
    async creatChat() {
      try {
        const userID = this.$store.state.userId;
        const userType = this.$store.state.role;

        // 调用API创建一个新对话
        const response = await createDialogAPI(userID, userType);

        if (response.data.code === 1) {
          // 新对话创建成功
          const newDialog = response.data.data;

          // 切换到新对话
          await this.loadHistory(newDialog);
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        this.$message.error("创建新对话失败，请稍后再试。");
        console.error("创建新对话失败:", error);
      }
    },

    // 生成唯一的消息 ID
    generateUniqueId() {
      return `${performance.now()}-${Math.floor(Math.random() * 1000)}`;
    },

    async fetchDialogues() {
      try {
        const response = await getDialogues(this.$store.state.userId, this.$store.getters.getRole);
        if (response.data.code === 1) {
          this.historyMessages = response.data.data;
          console.log("历史对话加载成功:", this.historyMessages);
          // 加载第一个历史对话
          if (this.historyMessages.length > 0) {
            await this.loadHistory(this.historyMessages[0].dialogueId);  // 默认加载第一个历史对话
          }
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        this.$message.error(error);
        console.error('获取历史栏失败:', error);
      }
    },

    async sendMessage() {
      // 验证输入是否为空
      if (this.inputMessage.trim() === '') return;

      // 用户头像 URL（可以替换为动态加载的头像 URL）
      const userAvatarUrl = "@/assets/user-avatar.webp";

      // 添加用户的消息
      this.messages.push({
        id: this.generateUniqueId(),
        type: 'user',
        content: this.inputMessage,
        avatar: userAvatarUrl,  // 用户头像
      });

      // 清空输入框
      const userMessages = this.inputMessage;
      this.inputMessage = '';

      // 构造请求的参数
      const userId = this.$store.state.userId;
      const userType = this.$store.state.role;
      const dialoguesId = this.selectedHistoryId || 0;

      // 拼接 SSE 的 URL
      const url = `${process.env.VUE_APP_BASE_API}/chat?userMessages=${encodeURIComponent(
        userMessages
      )}&userId=${userId}&userType=${userType}&dialoguesId=${dialoguesId}`;

      if (this.eventSource) {
        this.eventSource.close();
      }
      this.eventSource = new EventSource(url);
      const newAiMessage = {
        id: this.generateUniqueId(),
        type: 'bot',
        content: '',
      };
      this.messages.push(newAiMessage);
      this.currentAiMessageId = newAiMessage.id;

      // 监听接收到的消息
      this.eventSource.onmessage = (event) => {
        console.log("Received message:", event.data);
        // 将接收到的数据追加到现有的 AI 消息
        const updatedAiMessage = this.messages.find(msg => msg.id === this.currentAiMessageId);
        if (updatedAiMessage) {
          updatedAiMessage.content = `${updatedAiMessage.content}${event.data}`.trim();
        }
      };

      this.$nextTick(() => {
        this.scrollToBottom();
      });

      // 监听连接打开事件
      this.eventSource.onopen = () => {
        console.log("Connection to server opened.");
      };

      // 监听错误事件
      this.eventSource.onerror = (error) => {
        console.error("An error occurred:", error);
        this.eventSource.close(); // 关闭连接
      };
    },

    beforeUnmount() {
      // 在组件销毁之前关闭 SSE 连接
      if (this.eventSource) {
        this.eventSource.close();
      }
    },

    async loadHistory(history) {
      this.selectedHistoryId = history;
      // 清空当前消息
      this.messages = [];
      // 模拟加载历史消息
      try {
        const response = await dialoguesHistory(this.$store.state.userId, this.$store.getters.getRole, history);
        if (response.data.code === 1) {
          this.messages = response.data.data.map(item => [
            { id: this.generateUniqueId(), type: 'user', content: item.question },
            { id: this.generateUniqueId(), type: 'bot', content: item.answer }
          ]).flat();  // 将嵌套的数组展平成一维
          this.$nextTick(() => {
            this.scrollToBottom();
          });
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error('加载历史消息失败:', error);
        this.$message.error('加载历史消息失败，请稍后再试。');
      }
    },

    scrollToBottom() {
      if (this.$refs.chatWindow) {
        this.$refs.chatWindow.scrollTop = this.$refs.chatWindow.scrollHeight;
      }
    },
    async deleteHistory(dialogueId) {
      try {
        const response = await deleteDialogueAPI(this.$store.state.userId, this.$store.getters.getRole, dialogueId);
        if (response.data.code === 1) {
          this.$message.success("历史对话删除成功");
          // 从本地的历史对话列表中移除删除的对话
          this.historyMessages = this.historyMessages.filter(
              (history) => history.dialogueId !== dialogueId
          );
          // 如果当前选中的对话被删除，清空消息
          if (this.selectedHistoryId === dialogueId) {
            this.messages = [];
            this.selectedHistoryId = null;
          }
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        this.$message.error("删除历史对话失败，请稍后再试");
        console.error("删除历史对话失败:", error);
      }
    },

    // 切换历史对话面板的折叠状态
    toggleHistory() {
      this.isCollapsed = !this.isCollapsed;
    }
  },
};
</script>

<style scoped>
.chat-history-header {
  display: flex;
  justify-content: space-between;
}

.chat-history {
  width: 300px;
  height: 100%;
  background-color: #f4f6f9;
  display: flex;
  flex-direction: column;
  padding: 20px;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
  border-right: 1px solid #ddd;
  transition: all 0.3s ease; /* 添加过渡动画 */
}

.chat-history.collapsed {
  width: 80px; /* 收起后的宽度 */
  padding: 10px; /* 收起后的内边距 */
}
.el-button.toggle-chat {
  color: #be784d;
  background: #f4f6f9;
  border-color: #be784d;
  border-radius: 20px;
  padding: 5px 15px;
  transition: all 0.3s ease;
}

.el-button.toggle-chat:hover,
.el-button.toggle-chat:focus {
  color: white;
  background: #c25c1c;
  border-color: #be784d;
}

.el-button.chat-new {
  color: #be784d;
  background: #f4f6f9;
  border-color: #be784d;
  border-radius: 20px;
  padding: 5px 15px;
}

.el-button.chat-new:hover,
.el-button.chat-new:focus {
  color: white;
  background: #c25c1c;
  border-color: #be784d;
}

.search-chat {
  border: 1px solid #ccc;
  color: #555;
}

.history-list {
  margin-top: 20px;
  flex: 1;
  overflow-y: auto;
}

.history-item {
  padding: 10px;
  margin: 5px 0;
  background-color: #fff;
  border-radius: 8px;
  transition: background-color 0.3s ease;
  cursor: pointer;
  border: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-item:hover,
.history-item.selected {
  background-color: #eaf0f3;
}

.preview-text {
  white-space: nowrap;
  color: #666;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: block;
  width: 200px; /* 根据需要调整宽度 */
}

.delete-btn {
  margin-left: 10px; /* 给按钮留一点间距 */
  color: #f56c6c; /* 删除按钮图标颜色 */
  background-color: transparent; /* 背景透明 */
  border: none; /* 无边框 */
}

.delete-btn:hover {
  color: #f44336; /* 鼠标悬停时的颜色 */
}

.toggle-chat {
  margin-top: 10px;
  padding: 5px;
}

.chat-container {
  width: 100%;
  display: flex;
  flex-direction: column;
  padding: 10px;
}

.chat-header {
  font-size: 18px;
  font-weight: bold;
  text-align: center;
  padding: 10px;
  background-color: #cc9976b8;
  color: white;
  border-radius: 8px;
}

.chat-window {
  flex: 1;
  margin-top: 10px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
  overflow-y: auto;
  min-height: calc(100vh - 280px);
  max-height: calc(100vh - 280px);
}

.message {
  display: flex;
  margin-bottom: 10px;
}

.message-content {
  max-width: 80%;
  padding: 10px;
  border-radius: 8px;
  font-size: 14px;
}

.message.user {
  display: flex;
  flex-direction: row-reverse; /* 将头像和消息内容的顺序颠倒 */
}

.message.user .message-content {
  background-color: #d6b39d;
  align-self: flex-end; /* 将用户的消息内容对齐到右边 */
  border: 1px solid #d6b39d;
  margin-left: 10px; /* 留出一些间距 */
}

.message.bot .message-content {
  background-color: #f0f5f8;
  align-self: flex-start;
  border: 1px solid #bbb;
}

.message.bot {
  justify-content: flex-start;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  margin: 10px; /* 留出一些间距 */
}

.chat-input {
  display: flex;
  padding: 20px 4px;
  border-radius: 8px;
}

.chat-input .el-button {
  margin-left: 10px;
  border-radius: 20px;
}

::v-deep .el-input__inner {
  flex: 1;
  height: 64px;
  border-radius: 16px;
}

::v-deep .el-input__inner:focus,
::v-deep .el-input__inner:hover {
  border-color: #d6b39d;
}


</style>
