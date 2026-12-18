<template>
  <div class="student-dashboard">

    <el-card class="clean-card mb-20" shadow="never">
      <div class="welcome-header">
        <div class="user-greeting">
          <h2>你好，{{ user.name || user.username }}</h2>
          <div class="subtitle">
            <span class="term-tag">{{ currentTerm }}</span>
            <span v-if="planData.major" class="info-text">所属专业：{{ planData.major }}</span>
            <span v-if="planData.name" class="info-text">
              | 培养方案：{{ planData.name }}
              <el-button type="text" size="small" icon="el-icon-view" @click="planVisible = true" style="margin-left: 5px;">
                查看详情
              </el-button>
            </span>
            <span v-else class="info-text" style="color: #E6A23C">
              | 暂未绑定培养方案，请联系教务处
            </span>
          </div>
        </div>

        <div class="credit-stats">
          <div class="stat-box">
            <span class="label">要求总学分</span>
            <span class="value total">{{ studentData.credit || planData.credit || 0 }}</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-box">
            <span class="label">已获学分</span>
            <span class="value earned">{{ studentData.earnedCredit || 0 }}</span>
          </div>
          <div class="stat-progress">
            <el-progress
                :text-inside="true"
                :stroke-width="20"
                :percentage="completionRate"
                status="success">
            </el-progress>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="clean-card mb-20" shadow="never">
      <div class="panel-header" style="display: flex; justify-content: space-between;">
        <div style="display: flex; align-items: center;">
          <i class="el-icon-date icon-primary"></i>
          <span class="panel-title">我的课表</span>
        </div>

        <div class="term-selector">
          <span style="font-size: 14px; color: #606266; margin-right: 10px;">选择学期:</span>
          <el-select v-model="currentTerm" size="small" style="width: 160px" @change="buildTimetableGrid">
            <el-option v-for="term in termList" :key="term" :label="term" :value="term"></el-option>
          </el-select>
        </div>
      </div>

      <el-table :data="timetableData" border style="width: 100%" :row-style="{ height: '80px' }">
        <el-table-column label="时间 / 星期" width="130" align="center" fixed>
          <template v-slot="scope">
            <div class="slot-time">
              <strong>第{{ scope.row.slot }}节</strong>
              <span>{{ scope.row.time }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column v-for="day in 7" :key="day" :label="weekNames[day-1]" align="center" min-width="120">
          <template v-slot="scope">
            <div
                v-if="scope.row['week' + day]"
                class="course-block"
                :class="getCourseTheme(scope.row['week' + day].status)">
              <div class="course-name">
                {{ scope.row['week' + day].courseName || `课程(ID:${scope.row['week' + day].course_id})` }}
              </div>
              <div class="course-meta">
                <span class="status-badge">{{ scope.row['week' + day].status }}</span>
                <span v-if="scope.row['week' + day].score" class="score-badge">
                  {{ scope.row['week' + day].score }}分
                </span>
              </div>
            </div>
            <div v-else class="empty-block"></div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="clean-card" shadow="never">
      <div class="panel-header">
        <i class="el-icon-collection icon-success"></i>
        <span class="panel-title">修读明细清单</span>
      </div>

      <el-tabs v-model="activeTab" style="margin-top: 10px;">
        <el-tab-pane label="待修读 / 进行中课程" name="unfinished">
          <el-table :data="studentData.unfinishedCourses" stripe size="medium" empty-text="太棒了，计划内课程已全部修完！">
            <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
            <el-table-column prop="code" label="课程代码" width="120"></el-table-column>
            <el-table-column prop="name" label="课程名称"></el-table-column>
            <el-table-column prop="credit" label="目标学分" width="100" align="center"></el-table-column>
            <el-table-column prop="type" label="类型" width="100" align="center">
              <template v-slot="scope">
                <el-tag :type="scope.row.type === '必修' ? 'danger' : 'info'" size="small" effect="plain">
                  {{ scope.row.type || '未定' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="已修完课程 (通过)" name="finished">
          <el-table :data="studentData.finishedCourses" stripe size="medium" empty-text="暂无已修完的课程">
            <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
            <el-table-column prop="code" label="课程代码" width="120"></el-table-column>
            <el-table-column prop="name" label="课程名称"></el-table-column>
            <el-table-column prop="credit" label="获得学分" width="100" align="center">
              <template v-slot="scope">
                <span style="color: #67C23A; font-weight: bold;">+ {{ scope.row.credit }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog
        :title="`🎓 培养方案明细：${planData.name || '未知方案'}`"
        :visible.sync="planVisible"
        width="60%"
        custom-class="plan-dialog"
        :close-on-click-modal="false">

      <div class="plan-metrics">
        <div class="metric-item">
          <div class="metric-label">所属专业</div>
          <div class="metric-value" style="font-size: 16px;">{{ planData.major || '通用' }}</div>
        </div>
        <div class="metric-divider"></div>
        <div class="metric-item">
          <div class="metric-label">总计学分</div>
          <div class="metric-value text-primary">{{ planData.credit || 0 }}</div>
        </div>
        <div class="metric-divider"></div>
        <div class="metric-item">
          <div class="metric-label">必修课程数</div>
          <div class="metric-value text-danger">{{ planData.num1 || 0 }}</div>
        </div>
        <div class="metric-divider"></div>
        <div class="metric-item">
          <div class="metric-label">选修课程数</div>
          <div class="metric-value text-success">{{ planData.num2 || 0 }}</div>
        </div>
      </div>

      <div class="plan-content-wrapper">
        <div class="content-title"><i class="el-icon-document"></i> 方案详细说明</div>
        <div v-if="planData.content" class="rich-text-content" v-html="planData.content"></div>
        <el-empty v-else description="教务处暂未上传该方案的详细说明文字" :image-size="100"></el-empty>
      </div>

      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="planVisible = false">阅 毕</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
export default {
  name: "StudentDashboard",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      studentData: {
        credit: 0,
        earnedCredit: 0,
        finishedCourses: [],
        unfinishedCourses: [],
        planId: null
      },
      planData: {}, // 培养方案详情
      planVisible: false, // 控制培养方案弹窗显示

      // 学期相关配置
      currentTerm: '2026秋季学期',
      termList: [
        '2025春季学期', '2025秋季学期',
        '2026春季学期', '2026秋季学期',
        '2027春季学期', '2027秋季学期'
      ],

      activeTab: 'unfinished',
      weekNames: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],

      allScheduleList: [],
      timetableData: []
    }
  },
  computed: {
    completionRate() {
      let targetCredit = this.studentData.credit || this.planData.credit || 0;
      if (targetCredit === 0) return 0;
      let rate = (this.studentData.earnedCredit / targetCredit) * 100;
      return rate > 100 ? 100 : Math.round(rate);
    }
  },
  created() {
    this.loadStudentProgress();
    this.loadSchedule();
  },
  methods: {
    loadStudentProgress() {
      if (!this.user.id) return;
      this.$request.get('/user/selectById/' + this.user.id).then(res => {
        if (res.code === '200') {
          this.studentData = res.data || {};
          if (this.studentData.planId) {
            this.loadPlanInfo(this.studentData.planId);
          }
        }
      })
    },

    loadPlanInfo(planId) {
      this.$request.get('/plan/selectById/' + planId).then(res => {
        if (res.code === '200') {
          this.planData = res.data || {};
        }
      })
    },

    loadSchedule() {
      if (!this.user.id) return;
      this.$request.get('/schedule/selectAll', {
        params: { userId: this.user.id }
      }).then(res => {
        if (res.code === '200') {
          this.allScheduleList = res.data || [];
          this.buildTimetableGrid();
        }
      })
    },

    buildTimetableGrid() {
      let grid = [
        { slot: 1, time: '08:00 - 09:40' },
        { slot: 2, time: '10:00 - 11:40' },
        { slot: 3, time: '14:00 - 15:40' },
        { slot: 4, time: '16:00 - 17:40' },
        { slot: 5, time: '19:00 - 20:40' },
        { slot: 6, time: '20:50 - 22:20' },
      ];

      let currentTermCourses = this.allScheduleList.filter(item => item.term === this.currentTerm);

      currentTermCourses.forEach(item => {
        let row = grid.find(g => g.slot === item.slot);
        if (row && item.week >= 1 && item.week <= 7) {
          this.$set(row, 'week' + item.week, item);
        }
      });

      this.timetableData = grid;
    },

    getCourseTheme(status) {
      if (status === '进行中') return 'theme-active';
      if (status === '结束' || status === '通过') return 'theme-success';
      return 'theme-default';
    }
  }
}
</script>

<style scoped>
.student-dashboard {
  padding: 10px 0 30px 0;
}
.mb-20 {
  margin-bottom: 20px;
}
.clean-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
}

/* ================= 顶部欢迎区 ================= */
.welcome-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
}

.user-greeting h2 {
  margin: 0;
  font-size: 22px;
  color: #303133;
  font-weight: 600;
}
.user-greeting .subtitle {
  margin: 12px 0 0 0;
  font-size: 14px;
  display: flex;
  align-items: center;
}
.info-text {
  margin-left: 10px;
  color: #606266;
}

.term-tag {
  background-color: #ecf5ff;
  color: #409EFF;
  padding: 3px 10px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: bold;
  border: 1px solid #b3d8ff;
}

/* 学分进度排版 */
.credit-stats {
  display: flex;
  align-items: center;
  background: #f8f9fb;
  padding: 15px 25px;
  border-radius: 8px;
  width: 35%;
}
.stat-box {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stat-box .label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}
.stat-box .value {
  font-size: 24px;
  font-weight: bold;
  font-family: Arial, sans-serif;
}
.value.total { color: #303133; }
.value.earned { color: #67C23A; }
.stat-divider {
  width: 1px;
  height: 30px;
  background: #dcdfe6;
  margin: 0 20px;
}
.stat-progress {
  flex: 1;
  margin-left: 20px;
}

/* ================= 面板标题 ================= */
.panel-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}
.panel-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-left: 8px;
}
.icon-primary { color: #409EFF; font-size: 18px; }
.icon-success { color: #67C23A; font-size: 18px; }


/* ================= 课表网格样式 ================= */
.slot-time {
  display: flex;
  flex-direction: column;
  color: #606266;
}
.slot-time strong { font-size: 14px; margin-bottom: 4px;}
.slot-time span { font-size: 12px; color: #909399; }

.course-block {
  padding: 8px;
  border-radius: 6px;
  min-height: 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  transition: all 0.2s;
}
.course-block:hover {
  transform: scale(1.02);
  filter: brightness(0.95);
  cursor: pointer;
}
.course-name {
  font-size: 13px;
  font-weight: bold;
  line-height: 1.4;
  margin-bottom: 6px;
  text-align: center;
}
.course-meta {
  display: flex;
  gap: 5px;
  align-items: center;
}
.status-badge {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
  background: rgba(255,255,255,0.25);
}
.score-badge {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
  background: #fff;
  font-weight: bold;
}

.theme-active { background-color: #ecf5ff; color: #409EFF; border: 1px solid #b3d8ff; }
.theme-active .score-badge { color: #409EFF; }
.theme-success { background-color: #f0f9eb; color: #67C23A; border: 1px solid #c2e7b0; }
.theme-success .score-badge { color: #67C23A; }
.theme-default { background-color: #fdf6ec; color: #E6A23C; border: 1px solid #f5dab1; }
.theme-default .score-badge { color: #E6A23C; }
.empty-block { min-height: 40px; }

/* ================= 培养方案详情弹窗样式 ================= */
::v-deep .plan-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
}
::v-deep .plan-dialog .el-dialog__title {
  font-weight: bold;
  color: #303133;
}
.plan-metrics {
  display: flex;
  justify-content: space-around;
  align-items: center;
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}
.metric-item {
  text-align: center;
}
.metric-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}
.metric-value {
  font-size: 26px;
  font-weight: bold;
  font-family: Arial, sans-serif;
}
.text-primary { color: #409EFF; }
.text-danger { color: #F56C6C; }
.text-success { color: #67C23A; }
.metric-divider {
  width: 1px;
  height: 40px;
  background-color: #dcdfe6;
}
.plan-content-wrapper {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
}
.content-title {
  font-size: 15px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #ebeef5;
}
.rich-text-content {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
  max-height: 400px;
  overflow-y: auto;
}
/* 优化富文本内的样式展现 */
.rich-text-content ::v-deep img { max-width: 100%; height: auto; border-radius: 4px; }
.rich-text-content ::v-deep table { width: 100% !important; border-collapse: collapse; margin-bottom: 10px; }
.rich-text-content ::v-deep th, .rich-text-content ::v-deep td { border: 1px solid #ebeef5; padding: 8px; }
</style>