<template>
  <div>
    <div class="table">
      <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px">
        <div style="display: flex; align-items: center;">
          <el-input placeholder="请输入被诉教师ID查询" style="width: 200px" v-model="goalId" clearable></el-input>
          <el-button type="primary" plain style="margin-left: 10px" @click="load(1)">查询</el-button>
          <el-button plain style="margin-left: 10px" @click="reset">重置</el-button>
        </div>
        <el-button type="info" plain @click="handleAdd">+ 录入投诉工单</el-button>
      </div>

      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="工单编号" width="100" align="center" sortable></el-table-column>
        <el-table-column prop="userId" label="投诉学生ID" show-overflow-tooltip></el-table-column>
        <el-table-column prop="goalId" label="被诉教师ID" show-overflow-tooltip></el-table-column>
        <el-table-column prop="whatQuestion" label="投诉类别" show-overflow-tooltip></el-table-column>
        <el-table-column prop="question" label="投诉事由" show-overflow-tooltip></el-table-column>

        <el-table-column label="详细内容" align="center">
          <template v-slot="scope">
            <div style="display: flex; align-items: center; justify-content: center;">
              <el-button v-if="scope.row.content"
                         @click="openContent(scope.row.content)" size="mini" type="primary" plain>查看详情
              </el-button>
              <span v-else style="color: #999; font-size: 12px;">暂无详情</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="处理状态" align="center">
          <template v-slot="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">{{ scope.row.status || '待处理' }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="replay" label="教务处回复" show-overflow-tooltip></el-table-column>
        <el-table-column prop="comFinally" label="最终处理结果" show-overflow-tooltip></el-table-column>

        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template v-slot="scope">
            <el-link type="primary" :underline="false" @click="handleEdit(scope.row)">处理/编辑</el-link>
            <el-link type="danger" :underline="false" @click="del(scope.row.id)" style="margin-left: 15px;">删除</el-link>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination" style="margin-top: 20px; text-align: right;">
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

    <el-dialog title="教务投诉工单详情" :visible.sync="fromVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <el-form label-width="110px" style="padding-right: 40px" :model="form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item prop="userId" label="投诉学生ID">
              <el-input v-model="form.userId" autocomplete="off" placeholder="请输入发起投诉的学生ID"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item prop="goalId" label="被诉教师ID">
              <el-input v-model="form.goalId" autocomplete="off" placeholder="请输入被投诉的教师ID"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item prop="whatQuestion" label="投诉类别">
              <el-select v-model="form.whatQuestion" placeholder="请选择类别" style="width: 100%">
                <el-option label="教学态度" value="教学态度"></el-option>
                <el-option label="成绩评定异议" value="成绩评定异议"></el-option>
                <el-option label="课堂纪律" value="课堂纪律"></el-option>
                <el-option label="排课调课问题" value="排课调课问题"></el-option>
                <el-option label="其他教务问题" value="其他教务问题"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item prop="status" label="处理状态">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="待处理" value="待处理"></el-option>
                <el-option label="调查中" value="调查中"></el-option>
                <el-option label="已解决" value="已解决"></el-option>
                <el-option label="已驳回" value="已驳回"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item prop="question" label="投诉事由">
          <el-input v-model="form.question" autocomplete="off" placeholder="一句话概括投诉内容"></el-input>
        </el-form-item>

        <el-form-item prop="content" label="详细内容">
          <div id="contentEditor"></div>
        </el-form-item>

        <el-form-item prop="replay" label="教务处回复">
          <el-input type="textarea" :rows="3" v-model="form.replay" autocomplete="off" placeholder="请输入教务处的反馈或安抚话术..."></el-input>
        </el-form-item>

        <el-form-item prop="comFinally" label="最终处理结果">
          <el-input v-model="form.comFinally" autocomplete="off" placeholder="例如：已约谈该教师，核实情况并修正成绩"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 认 保 存</el-button>
      </div>
    </el-dialog>

    <el-dialog title="投诉详细内容" :visible.sync="contentVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <div style="padding: 10px 20px; font-size: 15px; line-height: 1.8; color: #333; background-color: #f9fafc; border-radius: 4px;">
        <div class="w-e-text">
          <div v-html="content"></div>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="contentVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import E from 'wangeditor'

export default {
  name: "Complain",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      goalId: null, // 将搜索字段从 userId 改为 goalId
      fromVisible: false,
      contentVisible: false,
      content: "",
      form: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      baseUrl: process.env.VUE_APP_BASEURL,
      ids: []
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    // 动态返回状态标签的颜色
    getStatusType(status) {
      switch (status) {
        case '已解决': return 'success';
        case '调查中': return 'warning';
        case '已驳回': return 'info';
        case '待处理':
        default: return 'danger';
      }
    },
    handleAdd() {
      this.form = {}
      this.fromVisible = true
      this.setRichText('')
    },
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row))
      this.fromVisible = true
      this.setRichText(this.form.content)
    },
    setRichText(html) {
      this.$nextTick(() => {
        this.contentEditor = new E(`#contentEditor`)
        this.contentEditor.config.uploadImgServer = this.baseUrl + '/files/editor/upload' // 修复了这里原本 this.$baseUrl 的潜在报错
        this.contentEditor.config.uploadFileName = 'file'
        this.contentEditor.config.uploadImgHeaders = {
          token: this.user.token
        }
        this.contentEditor.config.uploadImgParams = {
          type: 'img',
        }
        this.contentEditor.create()
        this.contentEditor.txt.html(html)
      })
    },
    save() {
      this.form.content = this.contentEditor.txt.html()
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
      this.$confirm('确定要删除这条投诉记录吗？', '确认删除', {type: "warning"}).then(() => {
        this.$request.delete('/complain/delete/' + id).then(res => {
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
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request.get('/complain/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          goalId: this.goalId, // 接口传参改为 goalId (被诉教师ID)
        }
      }).then(res => {
        this.tableData = res.data?.list || []
        this.total = res.data?.total || 0
      })
    },
    reset() {
      this.goalId = null // 重置搜索字段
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
/* 增加了一点表单布局的优化，防止弹窗显得过于拥挤 */
::v-deep .el-dialog__body {
  padding: 20px 30px;
}
</style>