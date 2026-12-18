<template>
  <div>
    <div class="table">
      <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px">
        <div style="display: flex; align-items: center;">
          <el-input placeholder="请输入投诉人id查询" style="width: 200px" v-model="userId"></el-input>
          <el-button type="primary" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
          <el-button plain style="margin-left: 10px" @click="reset">重置</el-button>
        </div>
        <div>
          <el-button type="danger" plain @click="delBatch" v-if="ids.length > 0">批量删除 ({{ ids.length }})</el-button>
          <el-button type="info" plain @click="handleAdd">+ 新增数据</el-button>
        </div>
      </div>

      <el-checkbox-group v-model="ids">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="8" v-for="item in tableData" :key="item.id" style="margin-bottom: 20px">
            <el-card shadow="hover" class="complain-card">
              <div slot="header" class="card-header">
                <div class="header-left">
                  <el-checkbox :label="item.id">
                    <span style="font-weight: bold; font-size: 15px; color: #303133;">投诉单 #{{ item.id }}</span>
                  </el-checkbox>
                </div>
                <div class="header-right">
                  <el-tag
                      :type="item.status === '通过' ? 'success' : item.status === '拒绝' ? 'danger' : 'warning'"
                      size="small"
                      effect="light">
                    {{ item.status || '待审批' }}
                  </el-tag>
                </div>
              </div>

              <div class="card-body">
                <el-row :gutter="10" class="info-row">
                  <el-col :span="12" class="info-item">
                    <span class="label">投诉人:</span> <span class="value">{{ item.userId }}</span>
                  </el-col>
                  <el-col :span="12" class="info-item">
                    <span class="label">目标对象:</span> <span class="value">{{ item.goalId }}</span>
                  </el-col>
                </el-row>

                <div class="info-item">
                  <span class="label">投诉类型:</span>
                  <span class="value"><el-tag size="mini" type="info">{{ item.whatQuestion || '未指定' }}</el-tag></span>
                </div>

                <div class="info-item align-top">
                  <span class="label">投诉问题:</span>
                  <span class="value text-ellipsis" :title="item.question">{{ item.question || '无' }}</span>
                </div>

                <div class="info-item">
                  <span class="label">详细内容:</span>
                  <span class="value">
                    <el-button v-if="item.content" @click="openContent(item.content)" size="mini" type="primary" plain round>查看详情</el-button>
                    <span v-else style="color: #c0c4cc; font-size: 12px;">无详细内容</span>
                  </span>
                </div>

                <el-divider style="margin: 12px 0;"></el-divider>

                <div class="info-item align-top">
                  <span class="label">客服回复:</span>
                  <span class="value text-ellipsis" :title="item.replay" style="color: #67C23A;">{{ item.replay || '暂无回复' }}</span>
                </div>

                <div class="info-item align-top">
                  <span class="label">处理结果:</span>
                  <span class="value text-ellipsis" :title="item.comFinally" style="color: #409EFF; font-weight: bold;">{{ item.comFinally || '待处理' }}</span>
                </div>
              </div>

              <div class="card-footer">
                <el-button type="success" size="mini" icon="el-icon-chat-dot-round" @click="handleChat(item)">沟通</el-button>
                <el-button type="primary" size="mini" icon="el-icon-edit" @click="handleEdit(item)">编辑</el-button>
                <el-button type="danger" size="mini" icon="el-icon-delete" @click="del(item.id)">删除</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-checkbox-group>

      <el-empty v-if="tableData.length === 0" description="暂无投诉数据"></el-empty>

      <div class="pagination" style="margin-top: 20px; display: flex; justify-content: flex-end;">
        <el-pagination
            background
            @current-change="handleCurrentChange"
            :current-page="pageNum"
            :page-sizes="[5, 10, 20]"
            :page-size="pageSize"
            layout="total, prev, pager, next"
            :total="total">
        </el-pagination>
      </div>
    </div>

    <el-dialog :title="form.id ? '编辑投诉处理 (部分锁定)' : '新增投诉'" :visible.sync="fromVisible" width="45%" :close-on-click-modal="false" destroy-on-close>
      <el-form label-width="110px" style="padding-right: 50px" :model="form">
        <el-form-item prop="userId" label="投诉人id">
          <el-input v-model="form.userId" autocomplete="off" :disabled="!!form.id" placeholder="如果是新增请填写ID"></el-input>
        </el-form-item>
        <el-form-item prop="goalId" label="目标对象id">
          <el-input v-model="form.goalId" autocomplete="off" :disabled="!!form.id" placeholder="如果是新增请填写目标ID"></el-input>
        </el-form-item>
        <el-form-item prop="question" label="投诉问题">
          <el-input v-model="form.question" autocomplete="off" :disabled="!!form.id"></el-input>
        </el-form-item>
        <el-form-item prop="content" label="投诉内容">
          <div v-show="!!form.id" style="color: #E6A23C; font-size: 12px; margin-bottom: 5px;">编辑状态下不可修改原投诉内容</div>
          <div id="contentEditor"></div>
        </el-form-item>

        <el-divider v-if="!!form.id">以下为可编辑处理信息</el-divider>

        <el-form-item prop="status" label="处理状态">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待审批" value="待审批"></el-option>
            <el-option label="通过" value="通过"></el-option>
            <el-option label="拒绝" value="拒绝"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="replay" label="客服回复">
          <el-input type="textarea" :rows="3" v-model="form.replay" autocomplete="off" placeholder="请输入客服回复"></el-input>
        </el-form-item>
        <el-form-item prop="comFinally" label="最终结果">
          <el-input v-model="form.comFinally" autocomplete="off" placeholder="请输入处理结果"></el-input>
        </el-form-item>
        <el-form-item prop="whatQuestion" label="投诉对象类型">
          <el-input v-model="form.whatQuestion" autocomplete="off" placeholder="例如：课程、态度等"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="投诉详细内容" :visible.sync="contentVisible" width="40%" :close-on-click-modal="false" destroy-on-close>
      <div style="padding: 10px 20px; font-size: 16px; line-height: 1.8; color: #333;">
        <div class="w-e-text">
          <div v-html="content"></div>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="contentVisible = false">关 闭</el-button>
      </div>
    </el-dialog>

    <el-dialog title="分配沟通会话" :visible.sync="chatVisible" width="35%" :close-on-click-modal="false">
      <el-form label-width="100px" style="padding-right: 30px" :model="chatForm">
        <el-form-item label="投诉记录ID">
          <el-input v-model="chatForm.complainId" disabled></el-input>
        </el-form-item>

        <el-form-item label="选择学生">
          <el-select v-model="chatForm.studentId" filterable placeholder="请选择或搜索学生" style="width: 100%;">
            <el-option
                v-for="item in studentList"
                :key="item.id"
                :label="item.name + ' (' + item.username + ')'"
                :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="选择老师">
          <el-select v-model="chatForm.teacherId" filterable placeholder="请选择或搜索老师" style="width: 100%;">
            <el-option
                v-for="item in teacherList"
                :key="item.id"
                :label="item.name + ' (' + item.username + ')'"
                :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="chatVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitChat">创建会话</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
// 这里是你原封不动的 JS 代码！完全没有修改任何逻辑！
import E from 'wangeditor'

export default {
  name: "Complain",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      userId: null,
      fromVisible: false,
      contentVisible: false,
      chatVisible: false,
      content: "",
      form: {},
      chatForm: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      baseUrl: process.env.VUE_APP_BASEURL,
      ids: [],
      studentList: [],
      teacherList: []
    }
  },
  created() {
    this.load(1)
    this.loadUserLists()
  },
  methods: {
    loadUserLists() {
      this.$request.get('/user/selectAll').then(res => {
        if (res.code === '200') {
          this.studentList = res.data.filter(u => u.level !== 'TEA');
          this.teacherList = res.data.filter(u => u.level === 'TEA');
        }
      })
    },
    handleChat(row) {
      this.chatForm = {
        complainId: row.id,
        studentId: Number(row.userId) || null,
        teacherId: Number(row.goalId) || null
      }
      this.chatVisible = true;
    },
    submitChat() {
      if (!this.chatForm.studentId || !this.chatForm.teacherId) {
        return this.$message.warning("请从下拉列表中选择老师和学生");
      }
      let groupData = {
        name: `关于投诉单[${this.chatForm.complainId}]的沟通`,
        userId: this.chatForm.studentId,
        chatUserId: this.chatForm.teacherId
      };
      this.$request.post('/chatGroup/add', groupData).then(res => {
        if (res.code === '200') {
          this.$message.success('聊天会话建立成功！');
          this.chatVisible = false;
        } else {
          this.$message.error(res.msg || '建立失败');
        }
      }).catch(err => {
        console.error(err);
        this.$message.error('网络异常');
      })
    },
    handleAdd() {
      this.form = {}
      this.fromVisible = true
      this.setRichText('', false)
    },
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row))
      this.fromVisible = true
      this.setRichText(this.form.content, true)
    },
    setRichText(html, disabled) {
      this.$nextTick(() => {
        if (this.contentEditor) {
          this.contentEditor.destroy()
        }
        this.contentEditor = new E(`#contentEditor`)
        this.contentEditor.config.uploadImgServer = this.$baseUrl + '/files/editor/upload'
        this.contentEditor.config.uploadFileName = 'file'
        this.contentEditor.config.uploadImgHeaders = {
          token: this.user.token
        }
        this.contentEditor.config.uploadImgParams = {
          type: 'img',
        }
        this.contentEditor.create()
        this.contentEditor.txt.html(html)

        if (disabled) {
          this.contentEditor.disable()
        } else {
          this.contentEditor.enable()
        }
      })
    },
    save() {
      if (!this.form.id) {
        this.form.content = this.contentEditor.txt.html()
      }
      this.$request({
        url: this.form.id ? '/complain/update' : '/complain/add',
        method: this.form.id ? 'PUT' : 'POST',
        data: this.form
      }).then(res => {
        if (res.code === '200') {
          this.$message.success('保存成功')
          this.load(1)
          this.fromVisible = false
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    del(id) {
      this.$confirm('您确定删除吗？', '确认删除', {type: "warning"}).then(response => {
        this.$request.delete('/complain/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load(1)
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {
      })
    },
    handleSelectionChange(rows) {
      this.ids = rows.map(v => v.id)
    },
    delBatch() {
      if (!this.ids.length) {
        this.$message.warning('请选择数据')
        return
      }
      this.$confirm('您确定批量删除这些数据吗？', '确认删除', {type: "warning"}).then(response => {
        this.$request.delete('/complain/delete/batch', {data: this.ids}).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load(1)
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {
      })
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/complain/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          userId: this.userId,
        }
      }).then(res => {
        this.tableData = res.data?.list
        this.total = res.data?.total
      })
    },
    reset() {
      this.userId = null
      this.load(1)
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    },
    openContent(content) {
      this.content = content
      this.contentVisible = true
    },
  }
}
</script>

<style scoped>
/* 卡片整体动画与样式 */
.complain-card {
  border-radius: 8px;
  transition: all 0.3s ease;
  border: 1px solid #EBEEF5;
}

.complain-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.08);
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 解决原生 el-checkbox 在 header 里的默认边距问题 */
::v-deep .card-header .el-checkbox__label {
  padding-left: 8px;
}

/* 卡片主体 */
.card-body {
  font-size: 13px;
  color: #606266;
  padding: 5px 0;
}

.info-row {
  margin-bottom: 10px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  line-height: 1.5;
}

.info-item.align-top {
  align-items: flex-start;
}

.info-item .label {
  color: #909399;
  width: 70px;
  flex-shrink: 0;
  font-weight: 500;
}

.info-item .value {
  flex: 1;
  overflow: hidden;
}

/* 文本超长省略号显示 */
.text-ellipsis {
  display: inline-block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: middle;
  width: 100%;
}

/* 卡片底部操作区 */
.card-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #EBEEF5;
}

/* 重置 el-button 默认的 margin-left 以适配 flex gap */
.card-footer .el-button {
  margin-left: 0;
}
</style>