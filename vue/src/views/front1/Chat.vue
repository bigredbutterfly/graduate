<template>
  <div class="main-content">
    <div style="display: flex; height: calc(90vh - 80px); border: 1px solid #ddd; border-radius: 5px; overflow: hidden; background: #fff;">

      <div style="width: 250px; border-right: 1px solid #ddd; display: flex; flex-direction: column;">
        <div style="padding: 15px; border-bottom: 1px solid #eee; font-weight: bold; background-color: #f8f8f8;">
          消息列表
          <span v-if="totalUnread > 0" style="font-size: 12px; color: red;">({{ totalUnread }}条未读)</span>
        </div>

        <div style="flex: 1; overflow-y: auto;">
          <div
              v-for="item in chatGroupList"
              :key="item.id"
              @click="selectChat(item)"
              style="padding: 15px; cursor: pointer; border-bottom: 1px solid #f0f0f0; position: relative; display: flex; align-items: center;"
              :style="{ background: item.chatUserId === activeChatUserId ? '#ecf5ff' : '#fff' }"
          >
            <el-badge :value="item.chatNum" :max="99" :hidden="item.chatNum === 0 || item.chatUserId === activeChatUserId" class="item">
              <el-avatar shape="square" :size="40" :src="baseUrl + item.chatUserAvatar"></el-avatar>
            </el-badge>

            <div style="margin-left: 10px; font-size: 14px; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">
              {{ item.chatUserName }}
            </div>

            <i class="el-icon-close"
               style="position: absolute; right: 10px; top: 10px; color: #999; font-size: 12px;"
               @click.stop="delGroup(item.id)"></i>
          </div>

          <div v-if="chatGroupList.length === 0" style="text-align: center; color: #999; margin-top: 50px; font-size: 13px;">
            暂无聊天
          </div>
        </div>
      </div>

      <div style="flex: 1; display: flex; flex-direction: column;">
        <div v-if="activeChatUserId" style="height: 50px; line-height: 50px; padding: 0 20px; border-bottom: 1px solid #eee; font-weight: bold; background-color: #f8f8f8;">
          {{ currentChatUser.chatUserName }}
        </div>

        <div v-if="activeChatUserId" ref="msgBox" style="flex: 1; overflow-y: auto; padding: 20px; background-color: #f5f5f5;">
          <div v-for="item in chatList" :key="item.id" style="margin-bottom: 20px;">

            <div v-if="item.userId !== user.id" style="display: flex;">
              <el-avatar :src="baseUrl + item.userAvatar" :size="35"></el-avatar>
              <div style="margin-left: 10px;">
                <div style="font-size: 12px; color: #999; margin-bottom: 5px;">{{ item.userName }}</div>
                <div style="background: #fff; padding: 10px; border-radius: 5px; display: inline-block; max-width: 300px; line-height: 24px; border: 1px solid #eee;">
                  {{ item.text }}
                </div>
              </div>
            </div>

            <div v-else style="display: flex; justify-content: flex-end;">
              <div style="margin-right: 10px; text-align: right;">
                <div style="background: #95ec69; padding: 10px; border-radius: 5px; display: inline-block; max-width: 300px; line-height: 24px; text-align: left;">
                  {{ item.text }}
                </div>
              </div>
              <el-avatar :src="baseUrl + item.userAvatar" :size="35"></el-avatar>
            </div>
          </div>
        </div>

        <div v-if="activeChatUserId" style="height: 150px; border-top: 1px solid #ddd; padding: 10px;">
          <el-input
              type="textarea"
              v-model="text"
              :rows="4"
              placeholder="请输入内容 (Enter发送)"
              @keydown.native.enter.prevent="send"
              resize="none"
          ></el-input>
          <div style="text-align: right; margin-top: 10px;">
            <el-button type="primary" size="small" @click="send">发送</el-button>
          </div>
        </div>

        <div v-else style="flex: 1; display: flex; align-items: center; justify-content: center; background-color: #f5f5f5; color: #999;">
          请在左侧选择一位联系人开始聊天
        </div>
      </div>

    </div>
  </div>
</template>

<script>
let socket;

export default {
  name: "Chat",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      chatGroupList: [],
      chatList: [],
      activeChatUserId: null,
      currentChatUser: {},
      text: "",
      baseUrl: process.env.VUE_APP_BASEURL
    }
  },
  computed: {
    totalUnread() {
      let sum = 0;
      this.chatGroupList.forEach(item => {
        if (item.chatUserId !== this.activeChatUserId) {
          sum += (item.chatNum || 0)
        }
      })
      return sum;
    }
  },
  created() {
    this.initSocket();
    this.loadGroup();
  },
  beforeDestroy() {
    if (socket) {
      socket.close();
    }
  },
  methods: {
    loadGroup() {
      this.$request.get('/chatGroup/selectUserGroup').then(res => {
        this.chatGroupList = res.data || [];
      })
    },
    selectChat(item) {
      this.activeChatUserId = item.chatUserId;
      this.currentChatUser = item;
      this.text = "";

      this.$request.put('/chatInfo/updateRead/' + item.chatUserId).then(res => {
        this.loadGroup();
      })

      this.loadMessages();
    },
    loadMessages() {
      if (!this.activeChatUserId) return;
      this.$request.get('/chatInfo/selectUserChat/' + this.activeChatUserId).then(res => {
        this.chatList = res.data || [];
        this.$nextTick(() => {
          this.scrollToBottom();
        })
      })
    },
    send() {
      if (!this.text) {
        this.$message.warning("请输入消息");
        return;
      }
      let data = {
        chatUserId: this.activeChatUserId,
        userId: this.user.id,
        text: this.text
      }
      this.$request.post('/chatInfo/add', data).then(res => {
        if (res.code === '200') {
          this.text = "";
          this.loadMessages();

          if (socket && socket.readyState === WebSocket.OPEN) {
            socket.send("refresh");
          }
        } else {
          this.$message.error(res.msg);
        }
      })
    },
    delGroup(id) {
      this.$confirm('确认删除该聊天吗？记录将被清空', '提示', {type: 'warning'}).then(() => {
        this.$request.delete('/chatGroup/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success("删除成功");

            const deletedGroup = this.chatGroupList.find(g => g.id === id);
            if (deletedGroup && deletedGroup.chatUserId === this.activeChatUserId) {
              this.activeChatUserId = null;
              this.currentChatUser = {};
              this.chatList = [];
            }

            this.loadGroup();
          } else {
            this.$message.error(res.msg);
          }
        })
      }).catch(() => {
      });
    },
    scrollToBottom() {
      const div = this.$refs.msgBox;
      if (div) {
        div.scrollTop = div.scrollHeight;
      }
    },
    initSocket() {
      if (typeof (WebSocket) === "undefined") {
        console.log("浏览器不支持WebSocket");
        return;
      }
      let socketUrl = "ws://localhost:8673/chatServer/" + this.user.id;
      if (socket) {
        socket.close();
      }
      socket = new WebSocket(socketUrl);

      socket.onopen = () => {
        console.log("WebSocket已连接");
      };

      socket.onmessage = (msg) => {
        console.log("收到消息", msg);
        this.loadGroup();
        if (this.activeChatUserId) {
          this.loadMessages();
          this.$request.put('/chatInfo/updateRead/' + this.activeChatUserId);
        }
      };

      socket.onerror = () => {
        console.log("WebSocket错误");
      };
    }
  }
}
</script>

<style scoped>
.main-content {
  padding: 20px;
}
</style>