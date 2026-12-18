<template>
  <div>
    <div class="table">
      <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px">
        <div style="display: flex; align-items: center;">
          <el-input placeholder="搜索文件名称..." style="width: 200px" v-model="params.name" clearable></el-input>
          <el-input placeholder="教师ID" style="width: 120px; margin-left: 10px" v-model="params.teaId" clearable></el-input>

          <el-select placeholder="解析状态" v-model="params.status" style="width: 130px; margin-left: 10px" clearable>
            <el-option label="待审批" value="待审批"></el-option>
            <el-option label="通过" value="通过"></el-option>
            <el-option label="已解析" value="已解析"></el-option>
          </el-select>

          <el-button plain style="margin-left: 10px" @click="load(1)">查询</el-button>
          <el-button plain style="margin-left: 10px" @click="reset">重置</el-button>
        </div>

        <div>
          <el-button type="warning" plain icon="el-icon-cpu" @click="handleTrainRag" :loading="trainLoading" style="margin-right: 10px;">
            全量重构RAG知识库
          </el-button>
          <el-button type="info" plain @click="handleAdd">+ 新增系统文件</el-button>
        </div>
      </div>

      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="序号" width="70" align="center" sortable></el-table-column>

        <el-table-column prop="teaId" label="所属教师" width="100" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.teaId">{{ scope.row.teaId }}</span>
            <el-tag size="mini" type="info" effect="plain" v-else>系统公用</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="文件名称" show-overflow-tooltip></el-table-column>
        <el-table-column prop="type" label="分类" width="100" align="center"></el-table-column>
        <el-table-column prop="format" label="格式" width="80" align="center">
          <template slot-scope="scope">
            <el-tag size="mini" type="info">{{ scope.row.format || 'txt' }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="解析预览" width="100" align="center">
          <template v-slot="scope">
            <el-link type="primary" :underline="false" v-if="scope.row.content" @click="openContent(scope.row.content)">查看内容</el-link>
            <span v-else style="color: #999; font-size: 12px;">无数据</span>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100" align="center">
          <template slot-scope="scope">
            <el-tag size="mini" :type="getStatusType(scope.row.status)">{{ scope.row.status || '待处理' }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="time" label="上传时间" width="160" show-overflow-tooltip></el-table-column>

        <el-table-column label="操作" width="300" align="center">
          <template v-slot="scope">
            <el-link type="success" :underline="false" @click="downloadUrl(scope.row)">下载</el-link>

            <el-link type="primary" :underline="false" @click="parseFile(scope.row)" :disabled="scope.row.isParsing" style="margin-left: 10px;">
              {{ scope.row.isParsing ? '解析中...' : 'Tika解析' }}
            </el-link>

            <el-link type="warning" :underline="false" @click="pushToRag(scope.row)" style="margin-left: 10px;">推送RAG</el-link>

            <el-link type="info" :underline="false" @click="handleEdit(scope.row)" style="margin-left: 10px;">编辑</el-link>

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

    <el-dialog :title="form.id ? '编辑文件' : '上传文件'" :visible.sync="fromVisible" width="40%" :close-on-click-modal="false" destroy-on-close>
      <el-form label-width="100px" style="padding-right: 50px" :model="form" ref="formRef">
        <el-form-item prop="name" label="文件名称" :rules="[{ required: true, message: '请输入名称', trigger: 'blur' }]">
          <el-input v-model="form.name" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="所属教师ID">
          <el-input v-model="form.teaId" placeholder="留空为系统文件"></el-input>
        </el-form-item>
        <el-form-item label="业务分类">
          <el-select v-model="form.type" style="width: 100%" filterable allow-create>
            <el-option label="课程课件" value="课程课件"></el-option>
            <el-option label="参考资料" value="参考资料"></el-option>
            <el-option label="培养方案" value="培养方案"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%" filterable allow-create>
            <el-option label="待审批" value="待审批"></el-option>
            <el-option label="通过" value="通过"></el-option>
            <el-option label="拒绝" value="拒绝"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="源文件">
          <el-upload
              :action="baseUrl + '/files/upload'"
              :headers="{ token: user.token }"
              :on-success="handleUrlSuccess"
              :show-file-list="false">
            <el-button size="small" type="primary">点击上传</el-button>
            <span v-if="form.url" style="margin-left: 10px; color: #67C23A">已存在文件</span>
          </el-upload>
        </el-form-item>
        <el-form-item label="解析文本内容">
          <el-input type="textarea" :rows="5" v-model="form.content" placeholder="Tika解析后的文本将显示在此处"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="fromVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="文档解析内容预览" :visible.sync="contentVisible" width="50%" destroy-on-close>
      <div style="padding: 20px; background: #f8f9fa; border-radius: 5px; white-space: pre-wrap; max-height: 400px; overflow-y: auto;">
        {{ content }}
      </div>
      <div slot="footer">
        <el-button type="primary" @click="contentVisible = false">关 闭</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
export default {
  name: "AdminAllFile",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      params: { teaId: null, name: null, status: null },
      fromVisible: false,
      contentVisible: false,
      content: "",
      form: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      baseUrl: process.env.VUE_APP_BASEURL,
      ids: [],
      trainLoading: false,
    }
  },
  created() {
    this.load(1)
  },
  methods: {
    getStatusType(status) {
      if (status === '通过' || status === '已解析') return 'success';
      if (status === '拒绝' || status === '解析失败') return 'danger';
      return 'warning';
    },
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum;
      this.$request.get('/allFile/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          ...this.params
        }
      }).then(res => {
        this.tableData = (res.data?.list || []).map(item => ({...item, isParsing: false}));
        this.total = res.data?.total || 0;
      })
    },
    reset() {
      this.params = { teaId: null, name: null, status: null };
      this.load(1);
    },
    handleAdd() {
      this.form = { status: '通过' };
      this.fromVisible = true;
    },
    handleEdit(row) {
      this.form = JSON.parse(JSON.stringify(row));
      this.fromVisible = true;
    },
    handleUrlSuccess(response, file) {
      if (response.code === '200') {
        this.$set(this.form, 'url', response.data);
        const nameArr = file.name.split('.');
        if (nameArr.length > 1) this.$set(this.form, 'format', nameArr[nameArr.length - 1].toLowerCase());
        if (!this.form.name) this.$set(this.form, 'name', nameArr[0]);
        this.$message.success('文件上传成功');
      }
    },
    save() {
      this.$request({
        url: this.form.id ? '/allFile/update' : '/allFile/add',
        method: this.form.id ? 'PUT' : 'POST',
        data: this.form
      }).then(res => {
        if (res.code === '200') {
          this.$message.success('保存成功');
          this.load(1);
          this.fromVisible = false;
        } else {
          this.$message.error(res.msg);
        }
      })
    },
    del(id) {
      this.$confirm('您确定删除吗？', '确认删除', {type: "warning"}).then(() => {
        this.$request.delete('/allFile/delete/' + id).then(res => {
          if (res.code === '200') {
            this.$message.success('操作成功');
            this.load(1);
          }
        })
      }).catch(() => {});
    },
    downloadUrl(row) {
      if (!row.url) return this.$message.error("暂无文件地址");
      window.open(this.baseUrl + row.url, '_blank');
    },
    openContent(content) {
      this.content = content;
      this.contentVisible = true;
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum);
    },
    handleSelectionChange(rows) {
      this.ids = rows.map(v => v.id)
    },
    parseFile(item) {
      this.$confirm('确定要手动触发后端 Tika 解析该文档吗？', '提示', {type: 'info'}).then(() => {
        item.isParsing = true;
        this.$request.post('/allFile/parse/' + item.id).then(res => {
          if (res.code === '200') {
            this.$message.success("解析成功！已更新至数据库。");
            this.load(this.pageNum);
          } else {
            this.$message.error(res.msg || "解析异常");
          }
        }).finally(() => { item.isParsing = false; });
      }).catch(() => {});
    },

    /** RAG: 全量训练 */
    handleTrainRag() {
      this.$confirm('确定要清空旧向量库并重新训练全部文件吗？', '风险提示', {
        type: 'warning'
      }).then(() => {
        this.trainLoading = true;
        this.$request.post('/allFile/trainRag').then(res => {
          if (res.code === '200') {
            this.$message.success(res.data || '全量重构成功！');
          } else {
            this.$message.error(res.msg || '训练失败');
          }
        }).finally(() => { this.trainLoading = false; });
      }).catch(() => {});
    },

    /** RAG: 单个推送 */
    pushToRag(row) {
      if (!row.content) return this.$message.warning("请先解析文档内容！");
      this.$confirm(`确定推送《${row.name}》到 RAG 知识库吗？`, '入库提示', {
        type: 'info'
      }).then(() => {
        const loading = this.$loading({ lock: true, text: '同步中...', background: 'rgba(0, 0, 0, 0.7)' });
        this.$request.post('/allFile/pushRag/' + row.id).then(res => {
          if (res.code === '200') {
            this.$message.success(res.data || '推送成功！');
          } else {
            this.$message.error(res.msg || '推送失败');
          }
        }).finally(() => { loading.close(); });
      }).catch(() => {});
    }
  }
}
</script>

<style scoped>
/* 保持简洁布局，去除 main-container 的 flex 居中，让表格自然铺开 */
.table {
  padding: 10px;
}
.pagination {
  margin-top: 15px;
  text-align: right;
}
</style>