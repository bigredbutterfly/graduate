<template>
  <div class="plan-container">

    <div class="knowledge-banner">
      <div class="banner-content">
        <h2>我的专属培养方案</h2>
        <p>
          欢迎查阅您的专业培养方案！在这里您可以全面了解总计学分要求、必修与选修课程的具体分布。
          请结合方案合理规划您的大学学习路径，明确每个阶段的修读目标，为顺利毕业保驾护航。
        </p>
        <div class="banner-tags">
          <el-tag size="small" type="warning" effect="dark"><i class="el-icon-guide"></i> 学习路径规划</el-tag>
          <el-tag size="small" type="success" effect="dark"><i class="el-icon-medal"></i> 学分目标达成</el-tag>
          <el-tag size="small" type="primary" effect="dark"><i class="el-icon-reading"></i> 权威专业指南</el-tag>
        </div>
      </div>
      <div class="banner-illustration">
        <i class="el-icon-map-location"></i>
      </div>
    </div>

    <div class="header-action">
      <div class="search-box">
        <el-input placeholder="请输入方案名称查询..." v-model="name" clearable prefix-icon="el-icon-search"></el-input>
        <el-button type="primary" plain style="margin-left: 10px" @click="load()">查询</el-button>
        <el-button plain @click="reset">重置</el-button>
      </div>
      <div style="color: #909399; font-size: 14px;">
        <i class="el-icon-info"></i> 请查阅您的专属培养方案
      </div>
    </div>

    <div class="card-grid" v-if="tableData.length > 0">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in tableData" :key="item.id" style="margin-bottom: 20px;">
          <el-card class="plan-card" shadow="hover" :body-style="{ padding: '0px' }">

            <div class="card-header">
              <div class="plan-icon">
                <i class="el-icon-reading"></i>
              </div>
              <div class="major-tag">
                <el-tag size="small" effect="dark" type="primary">
                  {{ item.major || '通用专业' }}
                </el-tag>
              </div>
            </div>

            <div class="card-body">
              <h3 class="plan-name" :title="item.name">{{ item.name || '未命名方案' }}</h3>

              <div class="plan-details">
                <div class="detail-item">
                  <span class="label"><i class="el-icon-medal"></i> 总计学分:</span>
                  <span class="value highlight">{{ item.credit || 0 }} 分</span>
                </div>
                <div class="detail-row">
                  <div class="detail-item">
                    <span class="label">必修:</span>
                    <span class="value">{{ item.num1 || 0 }} 门</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">选修:</span>
                    <span class="value">{{ item.num2 || 0 }} 门</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="card-footer">
              <el-button
                  type="text"
                  icon="el-icon-collection"
                  @click="openCourseList(item.courseList)">
                查看课程 ({{ item.courseList ? item.courseList.length : 0 }})
              </el-button>

              <el-divider direction="vertical"></el-divider>

              <el-button
                  type="text"
                  icon="el-icon-document"
                  @click="openContent(item.content)"
                  :disabled="!item.content">
                方案详情
              </el-button>
            </div>

          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-empty v-else description="暂无培养方案" :image-size="150"></el-empty>

    <el-dialog title="培养方案详情" :visible.sync="contentVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <div style="padding: 10px 20px; font-size: 16px; line-height: 1.8; color: #333;">
        <div class="w-e-text">
          <div v-html="content"></div>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="contentVisible = false">我已了解</el-button>
      </div>
    </el-dialog>

    <el-dialog title="培养方案包含的课程清单" :visible.sync="courseVisible" width="55%" :close-on-click-modal="false">
      <el-table :data="currentCourses" stripe border size="medium">
        <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>

        <el-table-column label="课程封面" width="90" align="center">
          <template v-slot="scope">
            <el-image
                style="width: 45px; height: 45px; border-radius: 4px"
                v-if="scope.row.photo"
                :src="baseUrl + scope.row.photo"
                :preview-src-list="[baseUrl + scope.row.photo]"
                fit="cover">
            </el-image>
            <span v-else style="color: #999; font-size: 12px;">无图</span>
          </template>
        </el-table-column>

        <el-table-column prop="code" label="课程代码" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="name" label="课程名称" show-overflow-tooltip></el-table-column>

        <el-table-column prop="credit" label="学分" width="80" align="center">
          <template v-slot="scope">
            <span style="color: #E6A23C; font-weight: bold;">{{ scope.row.credit }} 分</span>
          </template>
        </el-table-column>

        <el-table-column prop="type" label="类型" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="scope.row.type === '必修' ? 'danger' : 'success'" size="small">
              {{ scope.row.type || '未指定' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="courseVisible = false">关 闭</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
export default {
  name: "StudentPlan",
  data() {
    return {
      tableData: [],
      name: '',
      contentVisible: false,
      content: "",

      // 控制课程清单弹窗的数据
      courseVisible: false,
      currentCourses: [],

      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      baseUrl: process.env.VUE_APP_BASEURL,
    }
  },
  created() {
    this.load()
  },
  methods: {
    load() {
      this.$request.get('/plan/selectAll', {
        params: {
          name: this.name === '' ? null : this.name,
        }
      }).then(res => {
        this.tableData = res.data || [];
      })
    },
    reset() {
      this.name = '';
      this.load();
    },
    openContent(content) {
      if (!content) return;
      this.content = content;
      this.contentVisible = true;
    },
    // 新增：打开课程列表弹窗
    openCourseList(courseList) {
      this.currentCourses = courseList || [];
      this.courseVisible = true;
    }
  }
}
</script>

<style scoped>
.plan-container {
  padding: 10px 0 30px 0;
  background-color: transparent;
}

/* ================= 顶部 Banner 设计 ================= */
.knowledge-banner {
  background: linear-gradient(135deg, #36D1DC 0%, #5B86E5 100%);
  border-radius: 12px;
  padding: 30px 40px;
  margin-bottom: 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
  box-shadow: 0 4px 16px rgba(91, 134, 229, 0.25);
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

/* ================= 顶部搜索区 ================= */
.header-action {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.02);
  border: 1px solid #ebeef5;
}

.search-box {
  display: flex;
  align-items: center;
}

.search-box .el-input {
  width: 250px;
}

/* ================= 卡片栅格区 ================= */
.card-grid {
  min-height: 400px;
}

.plan-card {
  border-radius: 8px;
  transition: all 0.3s;
  border: 1px solid #ebeef5;
}

.plan-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

/* 卡片头部：背景与图标 */
.card-header {
  height: 120px;
  background: linear-gradient(135deg, #e1eeff 0%, #f2fafe 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.plan-icon i {
  font-size: 55px;
  color: #409EFF;
  opacity: 0.8;
}

.major-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

/* 卡片主体：文字内容 */
.card-body {
  padding: 20px 15px;
}

.plan-name {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #303133;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  text-align: center;
}

.plan-details {
  background-color: #f8f9fa;
  border-radius: 6px;
  padding: 12px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed #e4e7ed;
}

.detail-item {
  font-size: 13px;
  color: #606266;
}

.detail-item .label {
  color: #909399;
  margin-right: 5px;
}

.detail-item .value {
  font-weight: 500;
}

.detail-item .value.highlight {
  color: #E6A23C;
  font-size: 14px;
  font-weight: bold;
}

/* 卡片底部操作区 */
.card-footer {
  padding: 10px 15px;
  background: #fafbfc;
  border-top: 1px solid #f0f2f5;
  display: flex;
  justify-content: space-around; /* 左右平分 */
  align-items: center;
}

.card-footer .el-button {
  font-size: 14px;
  font-weight: 500;
}
</style>