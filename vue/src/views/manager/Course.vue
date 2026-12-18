<template>
  <div>
    <div class="table">
      <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px">
        <div style="display: flex; align-items: center;">
          <el-input placeholder="请输入课程代码查询" style="width: 200px" v-model="code"></el-input>
          <el-button plain style="margin-left: 10px" @click="load(1)">查询</el-button>
          <el-button plain style="margin-left: 10px" @click="reset">重置</el-button>
        </div>
        <el-button type="info" plain @click="handleAdd">+ 新增数据</el-button>
      </div>

      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="序号" width="80" align="center" sortable></el-table-column>
        <el-table-column prop="code" label="课程代码" show-overflow-tooltip></el-table-column>
        <el-table-column prop="name" label="课程名称" show-overflow-tooltip></el-table-column>
        <el-table-column label="课程封面">
          <template v-slot="scope">
            <div style="display: flex; align-items: center">
              <el-image style="width: 40px; height: 40px; border-radius: 50%" v-if="scope.row.photo"
                        :src="baseUrl+scope.row.photo" :preview-src-list="[baseUrl+scope.row.photo]"></el-image>
              <span v-else style="color: #999; font-size: 12px;">无图片</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="credit" label="课程学分" show-overflow-tooltip></el-table-column>
        <el-table-column label="课程简介">
          <template v-slot="scope">
            <div style="display: flex; align-items: center">
              <el-button v-if="scope.row.content"
                         @click="openContent(scope.row.content)" size="mini" type="primary">查看
              </el-button>
              <p v-else style="color: #999; font-size: 12px;margin-left: 10px">无内容</p>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="teaId" label="教课老师ID" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template v-slot="scope">
            <el-link type="primary" :underline="false" @click="handleEdit(scope.row)">编辑</el-link>
            <el-link type="danger" :underline="false" @click="del(scope.row.id)" style="margin-left: 10px;">删除
            </el-link>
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
        <el-form-item prop="code" label="课程代码">
          <el-input v-model="form.code" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="name" label="课程名称">
          <el-input v-model="form.name" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="课程封面">
          <el-upload
              class="avatar-uploader"
              :action="$baseUrl + '/files/upload'"
              :headers="{ token: user.token }"
              list-type="picture"
              :on-success="handlePhotoSuccess"
          >
            <el-button type="primary">上传课程封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="credit" label="课程学分">
          <el-input v-model="form.credit" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="content" label="课程简介">
          <div id="contentEditor"></div>
        </el-form-item>
        <el-form-item prop="teaId" label="教课老师ID">
          <el-input v-model="form.teaId" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="课程简介" :visible.sync="contentVisible" width="40%" :close-on-click-modal="false"
               destroy-on-close>
      <div style="padding: 10px 20px; font-size: 16px; line-height: 1.8; color: #333;">
        <div class="w-e-text">
          <div v-html="content"></div>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="contentVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import E from 'wangeditor'

export default {
  name: "Course",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      code: null,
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
    handleAdd() {
      this.form = {}
      this.fromVisible = true
      this.setRichText('')
    },
    handleEdit(row) {   // 编辑数据
      this.form = JSON.parse(JSON.stringify(row))
      this.fromVisible = true
      this.setRichText(this.form.content)
    },
    setRichText(html) {
      this.$nextTick(() => {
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

      })
    },
    save() {
      this.form.content = this.contentEditor.txt.html()
      this.$request({
        url: this.form.id ? '/course/update' : '/course/add',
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
        this.$request.delete('/course/delete/' + id).then(res => {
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
        this.$request.delete('/course/delete/batch', {data: this.ids}).then(res => {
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
      this.$request.get('/course/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          code: this.code,
        }
      }).then(res => {
        this.tableData = res.data?.list
        this.total = res.data?.total
      })
    },
    reset() {
      this.code = null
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

</style>·1