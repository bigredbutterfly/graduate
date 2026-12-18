<template>
  <div class="student-file-container">

    <div class="knowledge-banner">
      <div class="banner-content">
        <h2>教务知识库与学习资料中心</h2>
        <p>
          欢迎来到教务专属资料库！本平台旨在为全校师生打造一个开放、共享、高效的学术资源沉淀池。
          在这里，你可以获取最新的培养方案、课程大纲、优秀课件以及各类教务指导手册。
        </p>
        <div class="banner-tags">
          <el-tag size="small" type="success" effect="dark"><i class="el-icon-check"></i> 官方权威发布</el-tag>
          <el-tag size="small" type="warning" effect="dark"><i class="el-icon-magic-stick"></i> AI 智能解析</el-tag>
          <el-tag size="small" type="primary" effect="dark"><i class="el-icon-download"></i> 原文一键下载</el-tag>
        </div>
      </div>
      <div class="banner-illustration">
        <i class="el-icon-reading"></i>
      </div>
    </div>

    <div class="header-action">
      <div class="search-box">
        <el-input
            placeholder="在当前知识库中检索资料名称..."
            v-model="searchName"
            clearable
            prefix-icon="el-icon-search">
        </el-input>
        <el-button plain @click="reset" style="margin-left: 15px;">清空搜索</el-button>
      </div>
      <div class="data-stats">
        共收录资料 <strong>{{ filteredData.length }}</strong> 份
      </div>
    </div>

    <div class="card-grid" v-if="filteredData.length > 0">
      <el-row :gutter="24">
        <el-col :xs="24" :sm="12" :md="12" :lg="8" v-for="item in filteredData" :key="item.id" style="margin-bottom: 24px;">
          <el-card class="file-card" shadow="hover" :body-style="{ padding: '0px' }">

            <div class="card-header">
              <div class="header-main">
                <i :class="getFileIcon(item.format)" class="file-icon"></i>
                <div class="file-meta">
                  <h3 class="file-name" :title="item.name">{{ item.name || '未命名资料' }}</h3>
                  <div class="file-tags">
                    <el-tag size="mini" type="info" effect="plain">{{ item.type || '通用资料' }}</el-tag>
                    <span class="file-time">{{ formatDate(item.time) }}</span>
                  </div>
                </div>
              </div>

              <div class="download-action">
                <el-tooltip content="下载原文件" placement="top">
                  <el-button type="primary" icon="el-icon-download" circle @click="downloadUrl(item)" :disabled="!item.url"></el-button>
                </el-tooltip>
              </div>
            </div>

            <div class="card-body">
              <div class="content-label">
                <i class="el-icon-magic-stick"></i> 知识库解析提取内容
              </div>

              <div v-if="item.content" class="parsed-content markdown-body" v-html="item.content"></div>

              <div v-else class="unparsed-state">
                <i class="el-icon-document-delete"></i>
                <span>管理员暂未解析此文档！</span>
                <span class="sub-tip">可直接下载原文件查看</span>
              </div>
            </div>

          </el-card>
        </el-col>
      </el-row>
    </div>
    <el-empty v-else description="知识库中暂未找到相关学习资料" :image-size="150"></el-empty>

    <div class="section-divider">
      <div class="divider-line"></div>
      <div class="divider-title"><i class="el-icon-message-solid"></i> 最新系统公告</div>
      <div class="divider-line"></div>
    </div>

    <div class="notice-grid" v-if="noticeList.length > 0">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="notice in noticeList" :key="notice.id" style="margin-bottom: 20px;">
          <el-card class="notice-card" shadow="hover" @click.native="openNotice(notice)">
            <div class="notice-content-wrap">
              <div class="notice-title">{{ notice.title }}</div>
              <div class="notice-footer">
                <span class="notice-time"><i class="el-icon-time"></i> {{ notice.time }}</span>
                <span class="notice-btn">阅读详情 <i class="el-icon-right"></i></span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    <el-empty v-else description="暂无系统公告" :image-size="100"></el-empty>

    <el-dialog
        :title="currentNotice.title"
        :visible.sync="noticeVisible"
        width="50%"
        :close-on-click-modal="false"
        destroy-on-close
        custom-class="notice-dialog">
      <div class="dialog-notice-meta">
        发布时间：{{ currentNotice.time }} &nbsp;&nbsp; 发布人ID：{{ currentNotice.adminId || '系统管理员' }}
      </div>
      <div class="dialog-notice-content w-e-text" v-html="currentNotice.content || '<p style=\'color:#999;text-align:center\'>无具体内容</p>'"></div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="noticeVisible = false">阅 毕，关 闭</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
export default {
  name: "StudentAllFile",
  data() {
    return {
      // 资料库相关
      tableData: [],
      searchName: '',
      baseUrl: process.env.VUE_APP_BASEURL,

      // 公告相关
      noticeList: [],
      noticeVisible: false,
      currentNotice: {}
    }
  },
  computed: {
    // 资料纯前端过滤
    filteredData() {
      if (!this.searchName) {
        return this.tableData;
      }
      const keyword = this.searchName.toLowerCase();
      return this.tableData.filter(item => {
        return item.name && item.name.toLowerCase().includes(keyword);
      });
    }
  },
  created() {
    this.loadFiles();
    this.loadNotices();
  },
  methods: {
    // ---- 资料相关方法 ----
    getFileIcon(format) {
      const fmt = (format || '').toLowerCase();
      if (['pdf'].includes(fmt)) return 'el-icon-document';
      if (['doc', 'docx'].includes(fmt)) return 'el-icon-document-copy';
      if (['xls', 'xlsx'].includes(fmt)) return 'el-icon-data-board';
      if (['jpg', 'png', 'jpeg'].includes(fmt)) return 'el-icon-picture-outline';
      return 'el-icon-files';
    },
    formatDate(time) {
      if (!time) return '';
      return time.split(' ')[0];
    },
    loadFiles() {
      this.$request.get('/allFile/selectAll').then(res => {
        this.tableData = res.data || [];
      })
    },
    reset() {
      this.searchName = '';
    },
    downloadUrl(row) {
      if (!row.url) {
        this.$message.warning("该资料暂无源文件可供下载");
        return;
      }
      window.open(this.baseUrl + row.url, '_blank');
    },

    // ---- 公告相关方法 ----
    loadNotices() {
      this.$request.get('/notice/selectAll').then(res => {
        // 按照发布时间倒序排列一下
        let list = res.data || [];
        this.noticeList = list.sort((a, b) => new Date(b.time) - new Date(a.time));
      })
    },
    openNotice(notice) {
      this.currentNotice = notice;
      this.noticeVisible = true;
    }
  }
}
</script>

<style scoped>
.student-file-container {
  padding: 10px 0 30px 0;
  background-color: transparent;
}

/* 顶部宗旨 Banner 设计 */
.knowledge-banner {
  background: linear-gradient(135deg, #409EFF 0%, #3a8ee6 100%);
  border-radius: 12px;
  padding: 30px 40px;
  margin-bottom: 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
}

.banner-content {
  flex: 1;
  max-width: 700px;
}

.banner-content h2 {
  margin: 0 0 15px 0;
  font-size: 24px;
  letter-spacing: 1px;
}

.banner-content p {
  font-size: 14px;
  line-height: 1.6;
  opacity: 0.9;
  margin: 0 0 20px 0;
}

.banner-tags {
  display: flex;
  gap: 12px;
}

.banner-illustration {
  font-size: 80px;
  opacity: 0.8;
  margin-left: 20px;
}

/* 顶部搜索区 */
.header-action {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  background: #fff;
  padding: 15px 25px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.02);
  border: 1px solid #ebeef5;
}

.search-box {
  display: flex;
  align-items: center;
}

.search-box .el-input {
  width: 350px;
}

.data-stats {
  font-size: 14px;
  color: #909399;
}
.data-stats strong {
  color: #409EFF;
  font-size: 16px;
  margin: 0 4px;
}

/* 资料卡片布局 */
.file-card {
  border-radius: 10px;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
}

.file-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  border-color: #c6e2ff;
}

.card-header {
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  background: #fafbfc;
  border-bottom: 1px solid #f0f2f5;
}

.header-main {
  display: flex;
  align-items: flex-start;
  flex: 1;
  overflow: hidden;
}

.file-icon {
  font-size: 36px;
  color: #409EFF;
  margin-right: 12px;
  margin-top: 2px;
}

.file-meta {
  flex: 1;
  overflow: hidden;
}

.file-name {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #303133;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.file-tags {
  display: flex;
  align-items: center;
  gap: 10px;
}

.file-time {
  font-size: 12px;
  color: #909399;
}

.card-body {
  padding: 16px 20px;
  background: #ffffff;
}

.content-label {
  font-size: 13px;
  color: #67C23A;
  font-weight: bold;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.parsed-content {
  height: 160px;
  overflow-y: auto;
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  padding: 10px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #ebeef5;
}

.parsed-content ::v-deep img {
  max-width: 100%;
  height: auto;
}
.parsed-content ::v-deep p {
  margin: 0 0 10px 0;
}
.parsed-content ::v-deep table {
  width: 100% !important;
}

.unparsed-state {
  height: 160px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: #fdfdfd;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  color: #909399;
  font-size: 14px;
}

.unparsed-state i {
  font-size: 32px;
  margin-bottom: 12px;
  color: #e4e7ed;
}

.sub-tip {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 5px;
}

.parsed-content::-webkit-scrollbar {
  width: 6px;
}
.parsed-content::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}
.parsed-content::-webkit-scrollbar-track {
  background: transparent;
}


/* ================= 公告区样式 ================= */
.section-divider {
  display: flex;
  align-items: center;
  margin: 40px 0 25px 0;
}

.divider-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(to right, transparent, #ebeef5, transparent);
}

.divider-title {
  padding: 0 20px;
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}
.divider-title i {
  color: #F56C6C;
}

.notice-card {
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #409EFF; /* 左侧高亮条 */
  transition: all 0.3s;
}
.notice-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(64,158,255, 0.15);
}

.notice-content-wrap {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.notice-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2; /* 最多显示两行 */
  overflow: hidden;
  line-height: 1.5;
  height: 48px; /* 锁定高度 */
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed #ebeef5;
  padding-top: 12px;
}

.notice-time {
  font-size: 13px;
  color: #909399;
}

.notice-btn {
  font-size: 13px;
  color: #409EFF;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 弹窗内容样式 */
::v-deep .notice-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
}
::v-deep .notice-dialog .el-dialog__title {
  font-weight: bold;
  font-size: 18px;
}
.dialog-notice-meta {
  text-align: center;
  font-size: 13px;
  color: #909399;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #ebeef5;
}
.dialog-notice-content {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  padding: 0 10px;
}
</style>