<template>
  <div>
    <div class="table">
      <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px">
        <div style="display: flex; align-items: center;">
          <el-input placeholder="请输入方案名称查询" style="width: 200px" v-model="name"></el-input>
          <el-button plain style="margin-left: 10px" @click="load(1)">查询</el-button>
          <el-button plain style="margin-left: 10px" @click="reset">重置</el-button>
        </div>
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增培养方案</el-button>
      </div>

      <el-table :data="tableData" stripe border :header-cell-style="{background:'#f9fafc', color:'#606266'}">
        <el-table-column prop="id" label="序号" width="70" align="center" sortable></el-table-column>
        <el-table-column prop="name" label="方案名称" show-overflow-tooltip></el-table-column>
        <el-table-column prop="major" label="所属专业" width="150" show-overflow-tooltip></el-table-column>

        <el-table-column label="总计学分" width="100" align="center">
          <template v-slot="scope">
            <span style="color: #E6A23C; font-weight: bold;">{{ scope.row.credit || 0 }} 分</span>
          </template>
        </el-table-column>

        <el-table-column label="方案构成" width="180" align="center">
          <template v-slot="scope">
            <el-tag size="mini" type="info">必修 {{ scope.row.num1 || 0 }}</el-tag>
            <el-tag size="mini" type="success" style="margin-left: 5px">选修 {{ scope.row.num2 || 0 }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template v-slot="scope">
            <el-link type="success" :underline="false" icon="el-icon-setting" @click="openCourseManage(scope.row)">管理课程</el-link>
            <el-link type="primary" :underline="false" icon="el-icon-edit" @click="handleEdit(scope.row)" style="margin-left: 15px;">编辑</el-link>
            <el-link type="danger" :underline="false" icon="el-icon-delete" @click="del(scope.row.id)" style="margin-left: 15px;">删除</el-link>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination background @current-change="handleCurrentChange" :current-page="pageNum"
                       :page-sizes="[10, 20]" :page-size="pageSize" layout="total, prev, pager, next" :total="total">
        </el-pagination>
      </div>
    </div>

    <el-dialog :title="form.id ? '编辑方案' : '新增方案'" :visible.sync="fromVisible" width="55%" destroy-on-close>
      <el-form label-width="100px" style="padding-right: 50px" :model="form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="方案名称" required>
              <el-input v-model="form.name" placeholder="请输入培养方案名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属专业">
              <el-input v-model="form.major" placeholder="请输入所属专业"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="总计学分">
              <el-input v-model="form.credit" disabled placeholder="自动计算"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="必修数量">
              <el-input v-model="form.num1" disabled placeholder="自动计算"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="选修数量">
              <el-input v-model="form.num2" disabled placeholder="自动计算"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="方案详情">
          <div id="contentEditor"></div>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="fromVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog :title="'管理课程内容 - ' + currentPlanName" :visible.sync="courseManageVisible" width="750px" destroy-on-close>

      <div style="background: #fdf6ec; padding: 20px; border-radius: 8px; margin-bottom: 20px; border: 1px dashed #e6a23c;">
        <h4 style="margin: 0 0 15px 0; color: #e6a23c;"><i class="el-icon-plus"></i> 为本方案关联新课程</h4>
        <el-form :inline="true" :model="planCourseForm" size="small">
          <el-form-item label="选择课程">
            <el-select v-model="planCourseForm.courseId" placeholder="搜索或选择课程..." filterable style="width: 280px">
              <el-option v-for="c in allCourseList" :key="c.id" :label="c.code + ' - ' + c.name" :value="c.id">
                <span style="float: left">{{ c.name }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">{{ c.code }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="性质">
            <el-select v-model="planCourseForm.type" style="width: 100px">
              <el-option label="必修" value="必修"></el-option>
              <el-option label="选修" value="选修"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="warning" @click="addCourseToPlan" icon="el-icon-check">确认添加</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="linkedCourseList" size="medium" border stripe max-height="400">
        <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
        <el-table-column label="课程代码" width="130" align="center">
          <template v-slot="scope">
            <el-tag size="medium" type="info" plain>{{ scope.row.courseCode || scope.row.code || '未知代码' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="courseName" label="课程名称" show-overflow-tooltip></el-table-column>

        <el-table-column prop="type" label="课程性质" width="100" align="center">
          <template v-slot="scope">
            <el-tag :type="scope.row.type === '必修' ? 'danger' : 'success'" size="mini">{{ scope.row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template v-slot="scope">
            <el-button type="text" style="color: #F56C6C" @click="removeCourse(scope.row.id)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import E from 'wangeditor'

export default {
  name: "Plan",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      name: null,
      fromVisible: false,
      form: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),

      // 课程管理相关
      courseManageVisible: false,
      currentPlanId: null,
      currentPlanName: '',
      allCourseList: [],
      linkedCourseList: [],
      planCourseForm: {
        planId: null,
        courseId: null,
        type: '必修'
      }
    }
  },
  created() {
    this.load(1)
    this.loadAllCourses()
  },
  methods: {
    loadAllCourses() {
      this.$request.get('/course/selectAll').then(res => {
        this.allCourseList = res.data || []
      })
    },

    openCourseManage(row) {
      this.currentPlanId = row.id
      this.currentPlanName = row.name
      this.courseManageVisible = true
      this.loadLinkedCourses()
    },

    loadLinkedCourses() {
      this.$request.get('/planCourse/selectAll', {
        params: { planId: this.currentPlanId }
      }).then(res => {
        this.linkedCourseList = res.data || []
      })
    },

    addCourseToPlan() {
      if (!this.planCourseForm.courseId) {
        this.$message.warning('请先选择一门课程')
        return
      }
      this.planCourseForm.planId = this.currentPlanId
      this.$request.post('/planCourse/add', this.planCourseForm).then(res => {
        if (res.code === '200') {
          this.$message.success('添加成功')
          this.planCourseForm.courseId = null
          this.loadLinkedCourses()
          this.load(1)
        } else {
          this.$message.error(res.msg)
        }
      })
    },

    removeCourse(id) {
      this.$confirm('确定将该课程从培养方案中移除吗？', '确认操作', {type: "warning"}).then(() => {
        this.$request.delete('/planCourse/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('移除成功')
            this.loadLinkedCourses()
            this.load(1)
          }
        })
      }).catch(() => {})
    },

    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/plan/selectPage', {
        params: { pageNum: this.pageNum, pageSize: this.pageSize, name: this.name }
      }).then(res => {
        this.tableData = res.data?.list || []
        this.total = res.data?.total || 0
      })
    },
    reset() { this.name = null; this.load(1) },
    handleCurrentChange(pageNum) { this.load(pageNum) },
    handleAdd() {
      this.form = { credit: 0, num1: 0, num2: 0 };
      this.fromVisible = true;
      this.setRichText('')
    },
    handleEdit(row) { this.form = JSON.parse(JSON.stringify(row)); this.fromVisible = true; this.setRichText(this.form.content) },
    setRichText(html) {
      this.$nextTick(() => {
        if (!this.contentEditor) {
          this.contentEditor = new E(`#contentEditor`)
          this.contentEditor.create()
        }
        this.contentEditor.txt.html(html)
      })
    },
    save() {
      this.form.content = this.contentEditor.txt.html()
      this.$request({
        url: this.form.id ? '/plan/update' : '/plan/add',
        method: this.form.id ? 'PUT' : 'POST',
        data: this.form
      }).then(res => {
        if (res.code === '200') {
          this.$message.success('保存成功'); this.load(1); this.fromVisible = false
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    del(id) {
      this.$confirm('您确定删除吗？该方案关联的课程记录也将一并受影响。', '确认删除', {type: "warning"}).then(() => {
        this.$request.delete('/plan/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功');
            this.load(1)
          }
        })
      }).catch(() => {
      })
    }
  }
}
</script>

<style scoped>
.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>