<template>
  <div class="rag-chat-container">
    <div class="chat-card">
      <div class="chat-header">
        <div class="header-left">
          <div class="status-dot"></div>
          <span class="title">专属知识库 RAG 助手</span>
          <el-tag size="mini" type="success" effect="plain" class="ml-2">深度检索模式</el-tag>
        </div>
        <el-button type="text" icon="el-icon-refresh" @click="loadChatHistory" class="refresh-btn">清空缓存并刷新</el-button>
      </div>

      <div class="chat-body" ref="scrollBox">
        <div class="welcome-banner" v-if="aiChatList.length === 0">
          <i class="el-icon-data-analysis"></i>
          <p>您好！我是基于本地文档库的AI助手。您可以向我提问关于已推送知识库的任何细节。</p>
        </div>

        <div
            v-for="(msg, index) in aiChatList"
            :key="msg.id || index"
            :class="['msg-wrapper', msg.role === 'user' ? 'user-side' : 'ai-side']"
        >
          <div class="avatar" :class="msg.role">
            <i :class="msg.role === 'user' ? 'el-icon-user-solid' : 'el-icon-cpu'"></i>
          </div>

          <div class="msg-content-box">
            <div class="msg-bubble" v-html="formatMessage(msg.message)"></div>
            <div class="msg-time">{{ formatTime(msg.time) }}</div>
          </div>
        </div>

        <div v-if="isGenerating" class="msg-wrapper ai-side">
          <div class="avatar ai"><i class="el-icon-cpu"></i></div>
          <div class="msg-content-box">
            <div class="msg-bubble thinking">
              <span class="dot"></span><span class="dot"></span><span class="dot"></span>
              <span class="thinking-text">检索知识库并生成中...</span>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-footer">
        <div class="input-wrapper">
          <el-input
              v-model="inputMessage"
              type="textarea"
              :autosize="{ minRows: 2, maxRows: 6 }"
              placeholder="输入你的问题，例如：关于XXX的规定是什么？"
              :disabled="isGenerating"
              @keydown.enter.native.prevent="sendMessage"
          ></el-input>
          <el-button
              type="primary"
              class="send-btn"
              :loading="isGenerating"
              :disabled="!inputMessage.trim()"
              @click="sendMessage"
              icon="el-icon-s-promotion"
          >
            发送
          </el-button>
        </div>
        <div class="footer-tip">按 Enter 发送，Shift + Enter 换行</div>
      </div>
    </div>

    <Complain/>
  </div>
</template>

<script>
import Complain from '@/components/Complain'

export default {
  components: {Complain},
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      aiChatList: [],
      inputMessage: '',
      isGenerating: false,
    }
  },
  mounted() {
    if (!this.user.id) {
      this.$message.warning('请先登录系统')
      return
    }
    this.loadChatHistory()
  },
  methods: {
    loadChatHistory() {
      this.$request.get('/aiChat/selectAll', {
        params: {userId: this.user.id}
      }).then(res => {
        if (res.code === '200') {
          this.aiChatList = res.data
          this.scrollToBottom()
        }
      })
    },
    sendMessage() {
      const content = this.inputMessage.trim()
      if (!content || this.isGenerating) return

      const tempUserMsg = {
        role: 'user',
        message: content,
        time: new Date(),
        userId: this.user.id
      }
      this.aiChatList.push(tempUserMsg)
      this.inputMessage = ''
      this.isGenerating = true
      this.scrollToBottom()

      this.$request.post('/aiChat/addRag', {
        userId: this.user.id,
        message: content,
        role: 'user'
      }).then(res => {
        if (res.code === '200') {
          this.loadChatHistory()
        } else {
          this.$message.error(res.msg || '对话服务异常')
        }
      }).catch(e => {
        console.error(e)
        this.$message.error('大模型网络连接超时或错误')
      }).finally(() => {
        this.isGenerating = false
        this.scrollToBottom()
      })
    },
    formatMessage(text) {
      if (!text) return '';
      return text.replace(/\n/g, '<br/>');
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return `${date.getMonth() + 1}-${date.getDate()} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const box = this.$refs.scrollBox
        if (box) {
          box.scrollTop = box.scrollHeight
        }
      })
    }
  }
}
</script>

<style scoped>
/* 去除全局灰底，改为透明，高度适配导航栏 */
.rag-chat-container {
  display: flex;
  justify-content: center;
  padding: 10px 0;
  background: transparent;
  height: calc(100vh - 100px);
}

/* 聊天卡片主体 */
.chat-card {
  width: 100%;
  max-width: 1000px;
  background: #ffffff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05); /* 阴影调轻柔 */
  border: 1px solid #e4e7ed;
  overflow: hidden;
}

/* 头部改为纯白 */
.chat-header {
  padding: 16px 24px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #ffffff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  background-color: #67C23A;
  border-radius: 50%;
  box-shadow: 0 0 5px rgba(103, 194, 58, 0.5);
}

.title {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
  letter-spacing: 0.5px;
}

.refresh-btn {
  color: #909399;
}

.refresh-btn:hover {
  color: #409EFF;
}

/* 欢迎横幅去灰底，用虚线边框替代 */
.welcome-banner {
  text-align: center;
  color: #909399;
  margin: 40px auto;
  padding: 30px;
  background: transparent;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  width: 80%;
}

.welcome-banner i {
  font-size: 36px;
  margin-bottom: 10px;
  color: #C0C4CC;
}

/* 聊天主体 */
.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: #fff;
  scroll-behavior: smooth;
}

/* 消息行布局 */
.msg-wrapper {
  display: flex;
  margin-bottom: 24px;
  align-items: flex-start;
}

.user-side {
  flex-direction: row-reverse;
}

.ai-side {
  flex-direction: row;
}

/* 头像 */
.avatar {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #fff;
  flex-shrink: 0;
}

.avatar.user {
  background: linear-gradient(135deg, #409EFF, #3a8ee6);
  margin-left: 12px;
}

.avatar.ai {
  background: linear-gradient(135deg, #10b981, #059669);
  margin-right: 12px;
}

/* 气泡及时间外层 */
.msg-content-box {
  display: flex;
  flex-direction: column;
  max-width: 75%;
}

.user-side .msg-content-box {
  align-items: flex-end;
}

.ai-side .msg-content-box {
  align-items: flex-start;
}

/* 气泡本体（AI气泡保留极浅灰色以保证边界清晰） */
.msg-bubble {
  padding: 12px 18px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  letter-spacing: 0.3px;
  word-break: break-word;
}

.user-side .msg-bubble {
  background: #409EFF;
  color: #fff;
  border-top-right-radius: 2px;
}

.ai-side .msg-bubble {
  background: #f4f6f8;
  color: #2c3e50;
  border-top-left-radius: 2px;
}

/* 时间 */
.msg-time {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 6px;
}

/* 打字机/思考中动画 */
.thinking {
  background: transparent !important;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #909399;
}

.dot {
  width: 6px;
  height: 6px;
  background-color: #c0c4cc;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.dot:nth-child(1) {
  animation-delay: -0.32s;
}

.dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.thinking-text {
  font-size: 13px;
  margin-left: 8px;
}

/* 底部输入区 */
.chat-footer {
  padding: 16px 24px;
  background: #ffffff;
  border-top: 1px solid #ebeef5;
}

/* 输入框外层去灰底，改为白底+边框高亮交互 */
.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  background: #ffffff;
  padding: 8px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.input-wrapper:focus-within {
  border-color: #409EFF;
  box-shadow: 0 0 4px rgba(64, 158, 255, 0.2);
}

/* 穿透 ElementUI 样式去除默认边框 */
::v-deep .el-textarea__inner {
  border: none !important;
  background: transparent !important;
  box-shadow: none !important;
  padding: 4px 8px;
  font-size: 14px;
}

.send-btn {
  border-radius: 6px;
  height: 40px;
  padding: 0 20px;
}

.footer-tip {
  font-size: 12px;
  color: #b1b3b8;
  text-align: center;
  margin-top: 8px;
}
</style>