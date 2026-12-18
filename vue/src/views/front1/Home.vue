<template>
  <div class="teacher-dashboard">

    <el-card class="clean-card mb-20" shadow="never">
      <div class="welcome-header">
        <div class="user-greeting">
          <h2>你好，{{ user.name || user.username }} 老师</h2>
          <p class="subtitle">
            <span class="term-tag">{{ currentTerm }}</span>
            <span style="margin-left: 10px; color: #909399;">祝您教学顺利，硕果累累！</span>
          </p>
        </div>

        <div class="term-selector">
          <span style="font-size: 14px; color: #606266; margin-right: 10px;">授课学期:</span>
          <el-select v-model="currentTerm" size="medium" style="width: 160px" @change="handleTermChange">
            <el-option v-for="term in termList" :key="term" :label="term" :value="term"></el-option>
          </el-select>
        </div>
      </div>
    </el-card>

    <el-card class="clean-card mb-20" shadow="never">
      <div class="panel-header">
        <i class="el-icon-date icon-primary"></i>
        <span class="panel-title">我的授课表</span>
        <span class="hint-text">（点击下方课程卡片，即可拉取该课程的学生名单并录入成绩）</span>
      </div>

      <el-table :data="timetableData" border style="width: 100%" :row-style="{ height: '85px' }">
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
                :class="{ 'is-active': activeCourseId === (scope.row['week' + day].courseId || scope.row['week' + day].course_id) }"
                @click="handleCourseClick(scope.row['week' + day])"
            >
              <div class="course-name">
                {{ scope.row['week' + day].courseName || `课程ID:${scope.row['week' + day].courseId || scope.row['week' + day].course_id}` }}
              </div>
              <div class="course-meta">
                <i class="el-icon-user"></i>
                <span style="font-size: 11px; margin-left: 2px;">点击拉取名单</span>
              </div>
            </div>
            <div v-else class="empty-block"></div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="clean-card" shadow="never" id="student-list-section">
      <div class="panel-header" style="justify-content: space-between; display: flex;">
        <div>
          <i class="el-icon-s-custom icon-success"></i>
          <span class="panel-title">
            学生选课名单
            <span v-if="activeCourseName" style="color: #409EFF;"> —— 《{{ activeCourseName }}》</span>
          </span>
        </div>
        <div>
          <el-button type="primary" plain size="small" icon="el-icon-refresh" @click="loadList(1)" :disabled="!activeCourseId">刷新列表</el-button>
        </div>
      </div>

      <el-empty v-if="!activeCourseId" description="请在上方课表中点击选择一门课程，以拉取修读该课的学生信息" :image-size="120"></el-empty>

      <div v-else class="table-wrap" style="margin-top: 15px;">
        <el-table :data="tableData" stripe>
          <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>

          <el-table-column prop="userId" label="学生ID" width="100" align="center"></el-table-column>
          <el-table-column prop="userName" label="学生姓名" show-overflow-tooltip>
            <template v-slot="scope">{{ scope.row.userName || '暂无(需后端联查用户表)' }}</template>
          </el-table-column>

          <el-table-column prop="term" label="开课学期" width="150" align="center"></el-table-column>

          <el-table-column prop="status" label="修读状态" width="120" align="center">
            <template v-slot="scope">
              <el-tag :type="getStatusTag(scope.row.status)" size="small" effect="plain">
                {{ scope.row.status || '待修读' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="score" label="课程分数" width="100" align="center">
            <template v-slot="scope">
              <span v-if="scope.row.score" style="font-weight: bold; color: #67C23A; font-size: 16px;">{{ scope.row.score }}</span>
              <span v-else style="color: #909399;">暂无成绩</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="120" align="center">
            <template v-slot="scope">
              <el-button type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">打分/改状态</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination" style="margin-top: 15px; text-align: right;">
          <el-pagination
              background
              @current-change="loadList"
              :current-page="pageNum"
              :page-sizes="[10, 20, 50]"
              :page-size="pageSize"
              layout="total, prev, pager, next"
              :total="total">
          </el-pagination>
        </div>
      </div>
    </el-card>

    <el-dialog title="✏️ 录入学生成绩" :visible.sync="fromVisible" width="35%" :close-on-click-modal="false" destroy-on-close custom-class="grade-dialog">
      <el-form label-width="100px" style="padding-right: 40px" :model="form">

        <div class="dialog-info-box">
          正在为学生 ID: <strong>{{ form.userId }}</strong> 修改《{{ activeCourseName }}》的成绩与状态
        </div>

        <el-form-item prop="score" label="课程分数">
          <el-input v-model="form.score" placeholder="请输入分数(如: 95)" autocomplete="off"></el-input>
        </el-form-item>

        <el-form-item prop="status" label="修读状态">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待修读" value="待修读"></el-option>
            <el-option label="进行中" value="进行中"></el-option>
            <el-option label="结束" value="结束"></el-option>
          </el-select>
        </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
export default {
  name: "TeacherDashboard",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),

      // 学期相关
      currentTerm: '2026秋季学期',
      termList: [
        '2025春季学期', '2025秋季学期',
        '2026春季学期', '2026秋季学期',
        '2027春季学期', '2027秋季学期'
      ],
      weekNames: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],

      // 课表相关
      allScheduleList: [], // 全量排课数据
      timetableData: [],   // 渲染二维网格的数据

      // 底部列表相关
      activeCourseId: null,   // 当前选中的课程ID
      activeCourseName: null, // 当前选中的课程名称
      tableData: [],          // 当前选中课程的学生列表
      pageNum: 1,
      pageSize: 10,
      total: 0,

      // 弹窗表单
      fromVisible: false,
      form: {}
    }
  },
  created() {
    this.loadTimetable();
  },
  methods: {
    // 1. 获取该老师的所有排课记录，用于构建上方二维课表
    loadTimetable() {
      if (!this.user.id) return;
      this.$request.get('/schedule/selectAll', {
        params: { teaId: this.user.id }
      }).then(res => {
        if (res.code === '200') {
          this.allScheduleList = res.data || [];
          this.buildTimetableGrid();
        }
      })
    },

    // 2. 将排课数据填入网格 (去重处理，保证课表一个时间点只显示一门课)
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
          if (!row['week' + item.week]) {
            this.$set(row, 'week' + item.week, item);
          }
        }
      });

      this.timetableData = grid;

      this.activeCourseId = null;
      this.activeCourseName = null;
      this.tableData = [];
    },

    handleTermChange() {
      this.buildTimetableGrid();
    },

    // 3. 核心：点击课表卡片 -> 拿到课程ID -> 发送请求获取该课程的 schedule 列表
    handleCourseClick(courseObj) {
      this.activeCourseId = courseObj.courseId || courseObj.course_id;
      this.activeCourseName = courseObj.courseName || `课程ID:${this.activeCourseId}`;
      this.pageNum = 1;

      this.loadList(1);

      this.$nextTick(() => {
        document.getElementById('student-list-section').scrollIntoView({ behavior: 'smooth' });
      });
    },

    // 4. 根据 courseId 拉取 schedule 记录 (学生名单)
    loadList(pageNum) {
      if (pageNum) this.pageNum = pageNum;
      if (!this.activeCourseId) return;

      this.$request.get('/schedule/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          courseId: this.activeCourseId,
          teaId: this.user.id,
          term: this.currentTerm
        }
      }).then(res => {
        this.tableData = res.data?.list || [];
        this.total = res.data?.total || 0;
      })
    },

    // 5. 点击列表"打分/改状态"
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row))
      this.fromVisible = true
    },

    // 6. 保存修改，直接修改 schedule 的对应记录
    save() {
      this.$request({
        url: this.form.id ? '/schedule/update' : '/schedule/add',
        method: this.form.id ? 'PUT' : 'POST',
        data: this.form
      }).then(res => {
        if (res.code === '200') {
          this.$message.success('学生成绩与状态保存成功！')
          this.loadList(this.pageNum);
          this.fromVisible = false;
        } else {
          this.$message.error(res.msg);
        }
      })
    },

    // 对应这三个状态调整颜色标签
    getStatusTag(status) {
      if (status === '待修读') return 'warning';
      if (status === '进行中') return 'primary';
      if (status === '结束') return 'success';
      return 'info';
    }
  }
}
</script>

<style scoped>
.teacher-dashboard {
  padding: 10px 0 30px 0;
}
.mb-20 {
  margin-bottom: 20px;
}
.clean-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
}

/* ================= 顶部区 ================= */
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
.term-tag {
  background-color: #ecf5ff;
  color: #409EFF;
  padding: 3px 10px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: bold;
  border: 1px solid #b3d8ff;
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
.hint-text {
  font-size: 12px;
  color: #909399;
  margin-left: 10px;
  font-weight: normal;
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
  padding: 10px;
  border-radius: 6px;
  min-height: 65px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  transition: all 0.2s;
  background-color: #f0f9eb;
  color: #67C23A;
  border: 1px solid #c2e7b0;
  cursor: pointer;
}
.course-block:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.2);
}
.course-block.is-active {
  background-color: #409EFF;
  color: #ffffff;
  border-color: #409EFF;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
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
  align-items: center;
  background: rgba(255,255,255,0.4);
  padding: 2px 6px;
  border-radius: 4px;
}
.course-block.is-active .course-meta {
  background: rgba(255,255,255,0.2);
}

.empty-block { min-height: 40px; }

/* ================= 弹窗样式 ================= */
::v-deep .grade-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
}
::v-deep .grade-dialog .el-dialog__title {
  font-weight: bold;
}
.dialog-info-box {
  background-color: #ecf5ff;
  border-left: 4px solid #409EFF;
  padding: 12px 15px;
  border-radius: 4px;
  color: #606266;
  font-size: 13px;
  margin-bottom: 20px;
  line-height: 1.5;
}
</style>