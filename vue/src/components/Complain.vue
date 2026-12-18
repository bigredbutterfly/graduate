<template>
  <div>
    <div class="floating-btn" @click="openDialog">
      <i class="el-icon-service icon-style"></i>
      <div class="text">教务反馈</div>
    </div>

    <el-dialog
        title="提交教务反馈工单"
        :visible.sync="visible"
        width="450px"
        :close-on-click-modal="false"
        destroy-on-close
        append-to-body
        custom-class="common-dialog"
    >
      <el-form :model="form" ref="formRef" label-position="top" size="medium">

        <el-form-item label="反馈对象" required>
          <el-radio-group v-model="targetType" @change="handleTargetChange">
            <el-radio label="智能体" border>智能体</el-radio>
            <el-radio label="平台" border>平台</el-radio>
            <el-radio label="教师" border>某位教师</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item
            v-if="targetType === '教师'"
            label="相关教师ID"
            prop="goalId"
            :rules="[{ required: true, message: '请输入相关教师的ID', trigger: 'blur' }]"
        >
          <el-input v-model="form.goalId" placeholder="请输入相关教师的系统ID"></el-input>
        </el-form-item>

        <el-form-item label="反馈类别" prop="whatQuestion" :rules="[{ required: true, message: '请选择反馈类别', trigger: 'change' }]">
          <el-select
              v-model="form.whatQuestion"
              placeholder="请选择类别"
              style="width: 100%"
          >
            <template v-if="targetType === '教师'">
              <el-option value="教学态度" label="教学态度"></el-option>
              <el-option value="成绩评定异议" label="成绩评定异议"></el-option>
              <el-option value="排课调课问题" label="排课调课问题"></el-option>
              <el-option value="其他教务问题" label="其他教务问题"></el-option>
            </template>
            <template v-else-if="targetType === '智能体'">
              <el-option value="回复超时" label="回复超时"></el-option>
              <el-option value="回复不是我想要的" label="回复不是我想要的"></el-option>
              <el-option value="胡乱回复" label="胡乱回复"></el-option>
            </template>
            <template v-else>
              <el-option value="选课系统问题" label="选课系统问题"></el-option>
              <el-option value="课表显示问题" label="课表显示问题"></el-option>
              <el-option value="显示Bug" label="显示Bug"></el-option>
              <el-option value="其他逻辑Bug" label="其他逻辑Bug"></el-option>
            </template>
          </el-select>
        </el-form-item>

        <el-form-item label="事由摘要 (一句话概括)" prop="question" :rules="[{ required: true, message: '请填写一句话摘要', trigger: 'blur' }]">
          <el-input v-model="form.question" placeholder="例如：软件工程期末成绩登记错误"></el-input>
        </el-form-item>

        <el-form-item label="详细说明" prop="content" :rules="[{ required: true, message: '请填写详细情况', trigger: 'blur' }]">
          <el-input
              type="textarea"
              :rows="4"
              v-model="form.content"
              placeholder="请详细描述您遇到的教务问题或系统Bug，以便教务处快速核实处理..."
          ></el-input>
        </el-form-item>

      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="visible = false" size="small">取 消</el-button>
        <el-button type="primary" @click="submitReport" size="small">提 交 工 单</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "FloatingReport",
  data() {
    return {
      visible: false,
      targetType: '智能体', // 本地控制变量，不直接传给后端
      form: {
        goalId: null,
        whatQuestion: '', // 对应后端：类别
        question: '',     // 对应后端：摘要
        content: ''       // 对应后端：详情
      },
      user: JSON.parse(localStorage.getItem('xm-user') || '{}')
    };
  },
  methods: {
    handleTargetChange() {
      // 切换对象时，清空相关表单数据防止脏数据提交
      this.form.goalId = null;
      this.form.whatQuestion = '';
    },
    openDialog() {
      this.targetType = '教师';
      this.form = { goalId: null, whatQuestion: '', question: '', content: '' };
      // 清理上一次的校验结果
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
      this.visible = true;
    },
    submitReport() {
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          const data = {
            userId: this.user.id,
            goalId: this.targetType === '教师' ? this.form.goalId : null,
            whatQuestion: this.form.whatQuestion,
            question: this.form.question,
            content: this.form.content,
            status: '待处理'
          };

          this.$request.post('/complain/add', data).then(res => {
            if (res.code === '200') {
              this.$message.success('反馈工单已提交，请留意教务处回复');
              this.visible = false;
              // 如果在“我的反馈”页面，可以触发事件让父组件刷新列表
              this.$emit('refresh-list');
            } else {
              this.$message.error(res.msg);
            }
          });
        }
      });
    }
  }
};
</script>

<style scoped>
.floating-btn {
  position: fixed;
  bottom: 50px;
  right: 50px;
  width: 65px;
  height: 65px;
  background-color: #ffffff;
  border-radius: 50%;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  z-index: 2000;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 1px solid #ebeef5;
}

.floating-btn:hover {
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.2);
  transform: translateY(-5px);
  border-color: #c6e2ff;
}

/* 换了一个更符合“咨询/工单”概念的图标 */
.icon-style {
  font-size: 26px;
  color: #409EFF;
  margin-bottom: 2px;
}

.text {
  font-size: 11px;
  color: #606266;
  font-weight: 500;
}

::v-deep .el-dialog__body {
  padding: 10px 25px 20px;
}
</style>