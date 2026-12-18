<template>
  <div>
    <div class="table">
      <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px">
        <div style="display: flex; align-items: center;">
          <el-input placeholder="请输入用户名查询" style="width: 200px" v-model="username"></el-input>
          <el-button plain style="margin-left: 10px" @click="load(1)">查询</el-button>
          <el-button plain style="margin-left: 10px" @click="reset">重置</el-button>
        </div>
        <div>
          <el-button type="danger" plain @click="delBatch" v-if="ids.length > 0" style="margin-right: 10px;">批量删除</el-button>
          <el-button type="info" plain @click="handleAdd">+ 新增数据</el-button>
        </div>
      </div>

      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="序号" width="80" align="center" sortable></el-table-column>
        <el-table-column prop="username" label="用户名" show-overflow-tooltip></el-table-column>
        <el-table-column prop="name" label="姓名" show-overflow-tooltip></el-table-column>
        <el-table-column label="头像" width="80" align="center">
          <template v-slot="scope">
            <div style="display: flex; align-items: center; justify-content: center;">
              <el-image style="width: 40px; height: 40px; border-radius: 50%" v-if="scope.row.avatar"
                        :src="baseUrl+scope.row.avatar" :preview-src-list="[baseUrl+scope.row.avatar]"></el-image>
              <span v-else style="color: #999; font-size: 12px;">无图片</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="电话" show-overflow-tooltip></el-table-column>
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip></el-table-column>

        <el-table-column label="学分进度" width="120" align="center">
          <template v-slot="scope">
            <span v-if="scope.row.planId" style="color: #67C23A; font-weight: bold; font-family: monospace;">
              {{ scope.row.earnedCredit || 0 }} / {{ scope.row.credit || 0 }}
            </span>
            <span v-else style="color: #999; font-size: 12px;">未分配方案</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" align="center">
          <template v-slot="scope">
            <el-link type="success" :underline="false" @click="openStudentProgress(scope.row)" :disabled="!scope.row.planId">修读明细</el-link>
            <el-link type="primary" :underline="false" @click="handleEdit(scope.row)" style="margin-left: 10px;">编辑</el-link>
            <el-link type="danger" :underline="false" @click="del(scope.row.id)" style="margin-left: 10px;">删除</el-link>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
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

    <el-dialog title="" :visible.sync="fromVisible" width="40%" :close-on-click-modal="false" destroy-on-close>
      <el-form label-width="100px" style="padding-right: 50px" :model="form">
        <el-form-item prop="username" label="用户名">
          <el-input v-model="form.username" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input v-model="form.name" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
              class="avatar-uploader"
              :action="$baseUrl + '/files/upload'"
              :headers="{ token: user.token }"
              list-type="picture"
              :on-success="handleAvatarSuccess"
          >
            <el-button type="primary">上传头像</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="phone" label="电话">
          <el-input v-model="form.phone" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="email" label="邮箱">
          <el-input v-model="form.email" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="planId" label="培养方案ID">
          <el-input v-model="form.planId" autocomplete="off" placeholder="请输入培养方案ID"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog :title="`【${currentStudentName}】 的学分与修读明细`" :visible.sync="progressVisible" width="60%" :close-on-click-modal="false">

      <div style="background: #f5f7fa; padding: 20px; border-radius: 8px; display: flex; align-items: center; margin-bottom: 20px;">
        <div style="flex: 1;">
          <div style="font-size: 13px; color: #909399;">要求总学分</div>
          <div style="font-size: 24px; font-weight: bold;">{{ currentStudentTotalCredit }}</div>
        </div>
        <div style="flex: 1;">
          <div style="font-size: 13px; color: #909399;">已获学分</div>
          <div style="font-size: 24px; font-weight: bold; color: #67C23A;">{{ currentStudentEarnedCredit }}</div>
        </div>
        <div style="flex: 2; padding-left: 20px; border-left: 1px dashed #dcdfe6;">
          <div style="font-size: 13px; color: #909399; margin-bottom: 5px;">学业完成度</div>
          <el-progress :percentage="completionRate" :stroke-width="15" text-inside></el-progress>
        </div>
      </div>

      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane label="已修完课程 (通过)" name="finished">
          <el-table :data="finishedList" stripe size="medium" height="300" empty-text="暂无已修完的课程">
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

        <el-tab-pane label="待修读/进行中课程" name="unfinished">
          <el-table :data="unfinishedList" stripe size="medium" height="300" empty-text="无需修读额外课程，或方案为空">
            <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
            <el-table-column prop="code" label="课程代码" width="120"></el-table-column>
            <el-table-column prop="name" label="课程名称"></el-table-column>
            <el-table-column prop="credit" label="目标学分" width="100" align="center"></el-table-column>
            <el-table-column prop="type" label="类型" width="100" align="center">
              <template v-slot="scope">
                <el-tag :type="scope.row.type === '必修' ? 'danger' : 'info'" size="small">
                  {{ scope.row.type || '未定' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="progressVisible = false">关 闭</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
export default {
  name: "User",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      username: null,
      fromVisible: false,
      form: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      baseUrl: process.env.VUE_APP_BASEURL,
      ids: [],

      // ---- 课程进度大礼包弹窗相关 ----
      progressVisible: false,
      activeTab: 'finished',
      currentStudentName: '',
      currentStudentTotalCredit: 0,
      currentStudentEarnedCredit: 0,
      finishedList: [],
      unfinishedList: [],
    }
  },
  computed: {
    // 计算百分比
    completionRate() {
      if (!this.currentStudentTotalCredit || this.currentStudentTotalCredit === 0) return 0;
      let rate = (this.currentStudentEarnedCredit / this.currentStudentTotalCredit) * 100;
      return rate > 100 ? 100 : Math.round(rate);
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    // ---- 打开明细弹窗 ----
    openStudentProgress(row) {
      this.currentStudentName = row.name || row.username;
      this.currentStudentTotalCredit = row.credit || 0;
      this.currentStudentEarnedCredit = row.earnedCredit || 0;
      this.finishedList = row.finishedCourses || [];
      this.unfinishedList = row.unfinishedCourses || [];

      this.activeTab = 'finished';
      this.progressVisible = true;
    },

    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/user/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          username: this.username,
        }
      }).then(res => {
        // 【核心】过滤掉二级角色是 TEA 的数据，只展示学生
        let allData = res.data?.list || [];
        this.tableData = allData.filter(u => u.level !== 'TEA');
        this.total = res.data?.total;
      })
    },

    handleAdd() {
      // 默认新增的就是 STU
      this.form = { level: 'STU' }
      this.fromVisible = true
    },
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row))
      this.fromVisible = true
    },
    save() {
      this.$request({
        url: this.form.id ? '/user/update' : '/user/add',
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
        this.$request.delete('/user/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load(1)
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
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
        this.$request.delete('/user/delete/batch', {data: this.ids}).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功')
            this.load(1)
          } else {
            this.$message.error(res.msg)
          }
        })
      }).catch(() => {})
    },
    reset() {
      this.username = null
      this.load(1)
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    },
    handleAvatarSuccess(response, file, fileList) {
      this.form.avatar = response.data
    },
  }
}
</script>

<style scoped>
</style>