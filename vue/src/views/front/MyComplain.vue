<template>
  <div class="main-container">
    <div class="box-card">
      <div class="search-box">
        <el-input placeholder="相关教师ID (留空为系统教务)" class="search-input" v-model="params.goalId"
                  clearable></el-input>

        <el-select placeholder="处理状态" v-model="params.status" class="search-select" clearable>
          <el-option label="待审批" value="待审批"></el-option>
          <el-option label="通过" value="通过"></el-option>
          <el-option label="拒绝" value="拒绝"></el-option>
        </el-select>

        <div class="search-btns">
          <el-button type="primary" plain icon="el-icon-search" @click="load(1)">查询</el-button>
          <el-button icon="el-icon-refresh-right" @click="reset">重置</el-button>
        </div>
      </div>

      <div class="table-container">
        <el-table :data="tableData" stripe style="width: 100%"
                  :header-cell-style="{background:'#f9fafc', color:'#606266'}">
          <el-table-column prop="id" label="工单编号" width="100" align="center" sortable></el-table-column>

          <el-table-column prop="whatQuestion" label="反馈类别" width="130" align="center">
            <template slot-scope="scope">
              <el-tag size="small" effect="plain" :type="scope.row.whatQuestion === '其他教务问题' ? 'info' : ''">
                {{ scope.row.whatQuestion || '默认' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="goalId" label="相关教师ID" width="120" align="center">
            <template slot-scope="scope">
              <span v-if="scope.row.goalId">{{ scope.row.goalId }}</span>
              <span v-else class="text-gray">教务平台</span>
            </template>
          </el-table-column>

          <el-table-column prop="question" label="反馈事由" width="180" show-overflow-tooltip></el-table-column>

          <el-table-column prop="status" label="处理状态" width="100" align="center">
            <template slot-scope="scope">
              <el-tag size="small" :type="getStatusType(scope.row.status)">
                {{ scope.row.status || '待审批' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="replay" label="教务处回复" show-overflow-tooltip>
            <template slot-scope="scope">
              <span v-if="scope.row.replay">{{ scope.row.replay }}</span>
              <span v-else class="text-gray">暂无回复</span>
            </template>
          </el-table-column>

          <el-table-column prop="comFinally" label="最终处理结果" width="150" align="center" show-overflow-tooltip>
            <template slot-scope="scope">
              <span class="result-text">{{ scope.row.comFinally || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template slot-scope="scope">
              <el-button
                  plain
                  v-if="scope.row.status === '待审批'"
                  type="danger"
                  size="mini"
                  @click="changeStatus(scope.row, '已撤回')"
              >撤回
              </el-button>
              <span v-else class="text-gray" style="font-size: 12px;">流程已结束</span>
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
    </div>
  </div>
</template>

<script>
export default {
  name: "UserComplainList",
  data() {
    return {
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      params: {
        goalId: null,
        status: null,
      },
      user: JSON.parse(localStorage.getItem('xm-user') || '{}')
    }
  },
  created() {
    this.load(1);
  },
  methods: {
    load(pageNum) {
      if (pageNum) this.pageNum = pageNum;
      let searchParams = {...this.params};
      searchParams.userId = this.user.id;

      this.$request.get('/complain/selectPage', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          ...searchParams
        }
      }).then(res => {
        this.tableData = res.data?.list || [];
        this.total = res.data?.total || 0;
      });
    },
    reset() {
      this.params = {goalId: null, status: null};
      this.load(1);
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum);
    },
    // 精简后的状态映射
    getStatusType(status) {
      switch (status) {
        case '通过':
          return 'success';
        case '拒绝':
          return 'danger';
        case '待审批':
        default:
          return 'warning'; // 待审批使用橘黄色，提醒感更强
      }
    },
    changeStatus(row, status) {
      this.$confirm(`确定要撤回这条反馈工单吗？`, '提示', {type: "warning"}).then(() => {
        // 虽然前端只展示三种，但撤回操作通常会将状态改为“已撤回”或删除
        // 这里依然保持逻辑，撤回后该条数据在“待审批”筛选中会消失
        let data = {id: row.id, status: status};
        this.$request.put('/complain/update', data).then(res => {
          if (res.code === '200') {
            this.$message.success('已成功撤回');
            this.load(1);
          } else {
            this.$message.error(res.msg);
          }
        });
      }).catch(() => {
      });
    }
  }
}
</script>

<style scoped>
.main-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
  background-color: transparent;
}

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
  width: 220px;
  margin-right: 15px;
  margin-bottom: 10px;
}

.search-select {
  width: 180px;
  margin-right: 15px;
  margin-bottom: 10px;
}

.search-btns {
  margin-bottom: 10px;
}

.pagination {
  margin-top: 25px;
  text-align: right;
}

.text-gray {
  color: #c0c4cc;
  font-size: 13px;
}

.result-text {
  font-weight: 500;
  color: #606266;
}
</style>