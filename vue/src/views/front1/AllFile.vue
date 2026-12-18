<template>
  <div class="teacher-container">

    <div class="knowledge-banner">
      <div class="banner-content">
        <h2>我的教学资料空间</h2>
        <p>
          在这里上传和管理您的课程大纲、参考资料与课件。
          新上传的文件将提交给管理员审核，审核通过后即会自动在学生端的知识库中展示。
        </p>
        <div class="banner-tags">
          <el-tag size="small" type="success" effect="dark"><i class="el-icon-upload"></i> 便捷上传</el-tag>
          <el-tag size="small" type="warning" effect="dark"><i class="el-icon-time"></i> 状态追踪</el-tag>
        </div>
      </div>
      <div class="banner-illustration">
        <i class="el-icon-folder-opened"></i>
      </div>
    </div>

    <div class="box-card">
      <div class="search-box">
        <el-input placeholder="搜索我上传的文件名称..." class="search-input" v-model="params.name" clearable prefix-icon="el-icon-search"></el-input>

        <el-select placeholder="当前审核状态" v-model="params.status" class="search-select" clearable>
          <el-option label="待审批" value="待审批"></el-option>
          <el-option label="通过" value="通过"></el-option>
          <el-option label="拒绝" value="拒绝"></el-option>
          <el-option label="已解析" value="已解析"></el-option>
          <el-option label="解析失败" value="解析失败"></el-option>
        </el-select>

        <div class="search-btns">
          <el-button type="primary" plain icon="el-icon-search" @click="load(1)">查询</el-button>
          <el-button plain icon="el-icon-refresh-right" @click="reset">重置</el-button>
        </div>

        <el-button type="primary" icon="el-icon-upload" @click="handleAdd" style="margin-left: auto;">
          上传新资料
        </el-button>
      </div>

      <div class="table-container">
        <div class="card-grid" v-if="tableData.length > 0">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in tableData" :key="item.id" style="margin-bottom: 20px;">
              <el-card class="teacher-file-card" shadow="hover" :body-style="{ padding: '0px' }">

                <div class="card-header">
                  <span class="file-date"><i class="el-icon-time"></i> {{ formatDate(item.time) }}</span>
                  <el-tag size="mini" :type="getStatusType(item.status)" effect="dark">
                    {{ item.status || '待处理' }}
                  </el-tag>
                </div>

                <div class="card-body">
                  <div class="file-title-wrap">
                    <i :class="getFileIcon(item.format)" class="file-type-icon"></i>
                    <span class="file-name" :title="item.name">{{ item.name || '未命名文件' }}</span>
                  </div>

                  <div class="file-info-grid">
                    <div class="info-item">
                      <span class="label">资料分类:</span>
                      <span class="value">{{ item.type || '未指定' }}</span>
                    </div>
                    <div class="info-item">
                      <span class="label">文件格式:</span>
                      <span class="value">
                        <el-tag size="mini" type="info">{{ item.format || '未知' }}</el-tag>
                      </span>
                    </div>
                  </div>
                </div>

                <div class="card-footer">
                  <el-tooltip content="下载原文件" placement="top">
                    <el-button type="text" icon="el-icon-download" @click="downloadUrl(item)"></el-button>
                  </el-tooltip>

                  <el-tooltip content="查看解析内容" placement="top">
                    <el-button type="text" icon="el-icon-view" @click="openContent(item.content)" :disabled="!item.content" style="color: #67C23A;"></el-button>
                  </el-tooltip>

                  <el-tooltip :content="item.status === '待审批' ? '编辑基本信息' : '已进入处理流程，无法编辑'" placement="top">
                    <el-button type="text" icon="el-icon-edit" @click="handleEdit(item)" :disabled="item.status !== '待审批'"></el-button>
                  </el-tooltip>

                  <el-tooltip :content="item.status === '待审批' ? '撤回/删除' : '已进入处理流程，无法删除'" placement="top">
                    <el-button type="text" icon="el-icon-delete" :class="{'danger-text': item.status === '待审批'}" @click="del(item)" :disabled="item.status !== '待审批'"></el-button>
                  </el-tooltip>
                </div>

              </el-card>
            </el-col>
          </el-row>
        </div>

        <el-empty v-else description="您还没有上传过教学资料哦" :image-size="120"></el-empty>

        <div class="pagination">
          <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum"
                         :page-sizes="[8, 16, 24]" :page-size="pageSize" layout="total, prev, pager, next"
                         :total="total"></el-pagination>
        </div>
      </div>
    </div>

    <el-dialog :title="form.id ? '编辑资料信息' : '上传新资料'" :visible.sync="fromVisible" width="450px"
               :close-on-click-modal="false" destroy-on-close>

      <el-alert v-if="!form.id" title="上传后将进入待审批状态，由教务管理员进行审核与解析。" type="warning" show-icon style="margin-bottom: 20px;"></el-alert>

      <el-form label-width="80px" style="padding-right: 20px" :model="form" ref="formRef">

        <el-form-item prop="name" label="资料名称" :rules="[{ required: true, message: '请输入资料名称', trigger: 'blur' }]">
          <el-input v-model="form.name" placeholder="例如：软件工程第一章教案"></el-input>
        </el-form-item>

        <el-form-item prop="type" label="业务分类">
          <el-select v-model="form.type" placeholder="请选择或输入" style="width: 100%" filterable allow-create>
            <el-option label="课程课件" value="课程课件"></el-option>
            <el-option label="参考资料" value="参考资料"></el-option>
            <el-option label="培养方案" value="培养方案"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="源文件" required>
          <el-upload
              class="upload-demo"
              drag
              :action="baseUrl + '/files/upload'"
              :headers="{ token: user.token }"
              :on-success="handleUrlSuccess"
              :show-file-list="false"
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">拖拽文件到此处，或<em>点击上传</em></div>
          </el-upload>
          <div v-if="form.url" style="margin-top: 10px; color: #67C23A; font-size: 13px;">
            <i class="el-icon-circle-check"></i> 文件已成功就绪
          </div>
        </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible = false" size="small">取 消</el-button>
        <el-button type="primary" @click="save" size="small">提 交</el-button>
      </div>
    </el-dialog>

    <el-dialog title="系统解析结果预览" :visible.sync="contentVisible" width="600px" destroy-on-close>
      <div class="parsed-content-view">{{ content }}</div>
      <div slot="footer">
        <el-button type="primary" @click="contentVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "TeacherAllFile",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 8,
      total: 0,
      params: {
        name: null,
        status: null,
      },
      fromVisible: false,
      contentVisible: false,
      content: "",
      form: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      baseUrl: process.env.VUE_APP_BASEURL,
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    getFileIcon(format) {
      const fmt = (format || '').toLowerCase();
      if (['pdf'].includes(fmt)) return 'el-icon-document';
      if (['doc', 'docx'].includes(fmt)) return 'el-icon-document-copy';
      if (['xls', 'xlsx'].includes(fmt)) return 'el-icon-data-board';
      if (['jpg', 'png', 'jpeg'].includes(fmt)) return 'el-icon-picture-outline';
      return 'el-icon-files';
    },
    getStatusType(status) {
      if (status === '通过' || status === '已解析') return 'success';
      if (status === '拒绝' || status === '解析失败') return 'danger';
      return 'warning';
    },
    formatDate(time) {
      if (!time) return '';
      return time.split(' ')[0]; // 只显示年月日，保持卡片干净
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum;
      this.$request.get('/allFile/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          // 核心权限控制：强制带上当前教师的 ID，确保只能查到自己的数据
          teaId: this.user.id,
          ...this.params
        }
      }).then(res => {
        this.tableData = res.data?.list || [];
        this.total = res.data?.total || 0;
      })
    },
    reset() {
      this.params = { name: null, status: null };
      this.load(1);
    },
    handleAdd() {
      // 教师端新增：强制绑定自身ID，并默认状态为待审批
      this.form = { teaId: this.user.id, status: '待审批' };
      this.fromVisible = true;
      this.$nextTick(() => {
        if (this.$refs.formRef) this.$refs.formRef.clearValidate();
      });
    },
    handleEdit(item) {
      // 双重保险：前端拦截非待审批状态的编辑
      if (item.status !== '待审批') {
        return this.$message.warning("当前状态不可编辑");
      }
      this.form = JSON.parse(JSON.stringify(item));
      this.fromVisible = true;
    },
    handleUrlSuccess(response, file) {
      if (response.code === '200') {
        this.$set(this.form, 'url', response.data);
        const nameArr = file.name.split('.');
        if (nameArr.length > 1) {
          this.$set(this.form, 'format', nameArr[nameArr.length - 1].toLowerCase());
        }
        if (!this.form.name) {
          this.$set(this.form, 'name', nameArr[0]);
        }
        this.$message.success('文件上传成功');
      } else {
        this.$message.error(response.msg || '上传失败');
      }
    },
    save() {
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          if (!this.form.url) return this.$message.warning("请先上传源文件！");
          this.$request({
            url: this.form.id ? '/allFile/update' : '/allFile/add',
            method: this.form.id ? 'PUT' : 'POST',
            data: this.form
          }).then(res => {
            if (res.code === '200') {
              this.$message.success('操作成功');
              this.load(1);
              this.fromVisible = false;
            } else {
              this.$message.error(res.msg);
            }
          })
        }
      });
    },
    del(item) {
      if (item.status !== '待审批') {
        return this.$message.warning("当前状态不可删除");
      }
      this.$confirm('确定要撤回并删除这份资料吗？', '确认删除', {type: "warning"}).then(() => {
        this.$request.delete('/allFile/delete/' + item.id).then(res => {
          if (res.code === '200') {
            this.$message.success('删除成功');
            this.load(1);
          } else {
            this.$message.error(res.msg);
          }
        })
      }).catch(() => {});
    },
    downloadUrl(row) {
      if (!row.url) return this.$message.error("暂无文件地址");
      window.open(this.baseUrl + row.url, '_blank');
    },
    openContent(content) {
      if(!content) return;
      this.content = content;
      this.contentVisible = true;
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum);
    }
  }
}
</script>

<style scoped>
.teacher-container {
  padding: 10px 0 30px 0;
  background-color: transparent;
}

/* ================= 教师端 Banner ================= */
.knowledge-banner {
  background: linear-gradient(135deg, #7B61FF 0%, #9c88ff 100%); /* 教师端采用沉稳的紫罗兰色调 */
  border-radius: 12px;
  padding: 25px 35px;
  margin-bottom: 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
  box-shadow: 0 4px 16px rgba(123, 97, 255, 0.2);
}

.banner-content {
  flex: 1;
  max-width: 700px;
}

.banner-content h2 {
  margin: 0 0 10px 0;
  font-size: 22px;
  letter-spacing: 1px;
}

.banner-content p {
  font-size: 14px;
  line-height: 1.6;
  opacity: 0.9;
  margin: 0 0 15px 0;
}

.banner-tags {
  display: flex;
  gap: 12px;
}

.banner-illustration {
  font-size: 70px;
  opacity: 0.8;
  margin-left: 20px;
}

/* ================= 搜索区 ================= */
.box-card {
  width: 100%;
  background: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  padding: 24px;
  box-sizing: border-box;
}

.search-box {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px dashed #ebeef5;
}

.search-input {
  width: 280px;
  margin-right: 15px;
  margin-bottom: 10px;
}

.search-select {
  width: 160px;
  margin-right: 15px;
  margin-bottom: 10px;
}

.search-btns {
  margin-bottom: 10px;
}

/* ================= 卡片网格区 ================= */
.table-container {
  min-height: 400px;
}

.teacher-file-card {
  border-radius: 8px;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
}

.teacher-file-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.08);
  border-color: #d1c4e9;
}

.card-header {
  padding: 12px 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fafbfc;
  border-bottom: 1px solid #ebeef5;
}

.file-date {
  font-size: 13px;
  color: #909399;
}

.card-body {
  padding: 18px 15px;
  background: #fff;
  flex: 1;
}

.file-title-wrap {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.file-type-icon {
  font-size: 32px;
  color: #7B61FF;
  margin-right: 10px;
}

.file-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

.file-info-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
  font-size: 13px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item .label {
  color: #909399;
  width: 65px;
}

.info-item .value {
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ================= 卡片底部操作 ================= */
.card-footer {
  padding: 10px 15px;
  background: #fdfdfd;
  border-top: 1px dashed #ebeef5;
  display: flex;
  justify-content: space-around;
  align-items: center;
}

.card-footer .el-button {
  font-size: 18px;
  padding: 5px;
}

/* 禁用的按钮样式覆盖，防止它看起来依然可点 */
.card-footer .el-button.is-disabled {
  color: #dcdfe6 !important;
}

.card-footer .el-button:not(.is-disabled):hover {
  transform: scale(1.1);
}

.danger-text:not(.is-disabled) {
  color: #F56C6C !important;
}

/* ================= 其他公共样式 ================= */
.pagination {
  margin-top: 25px;
  text-align: right;
}

.parsed-content-view {
  height: 400px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
  font-size: 14px;
  line-height: 1.8;
  color: #444;
  background: #f8f9fa;
  padding: 15px;
  border-radius: 6px;
  border: 1px solid #ebeef5;
}

.parsed-content-view::-webkit-scrollbar {
  width: 6px;
}
.parsed-content-view::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}

::v-deep .el-upload-dragger {
  width: 100%;
  height: 130px;
}
::v-deep .el-upload-dragger .el-icon-upload {
  margin: 15px 0 10px;
}
</style>