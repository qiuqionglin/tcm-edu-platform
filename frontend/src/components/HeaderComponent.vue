<template>
  <!-- 公共头部区域 -->
  <div style="display: flex; align-items: center; justify-content: space-between; width: 100%; height:100%;">
    <!-- 左侧 图片 -->
    <img src="../assets/logo.png" style="width: 80px; height: 72px;" alt="中医问答平台图片" />

    <!-- 中间文本 -->
    <span style="flex-grow: 1; font-size: 40px; font-family: 'SimSun', serif; font-weight: bold; text-align: center; color: #641013;">
      千济千问
    </span>

    <!-- 右侧个人信息部分 -->
    <el-dropdown ref="dropdown" @command="handleCommand">
      <span class="el-dropdown-link">
        <img :src="avatarPath" style="width: 50px; height: 50px; border-radius:50%; object-fit: cover;" alt="头像" />
        <i class="el-icon-more"></i>
      </span>
      <el-dropdown-menu>
        <el-dropdown-item command="person-info"><i class="el-icon-user"></i>个人信息</el-dropdown-item>
        <el-dropdown-item command="change-password"><i class="el-icon-key"></i> 修改密码</el-dropdown-item>
        <el-dropdown-item command="swiftAccount"><i class="el-icon-refresh"></i>切换用户</el-dropdown-item>
        <el-dropdown-item command="exit"><i class="el-icon-switch-button"></i>退出</el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
    <!-- 修改密码对话框部分包裹在一个 div 中，作为根元素 -->
    <el-dialog
        title="修改密码"
        :visible.sync="dialogVisible"
        width="400px"
        @close="resetForm"
    >
      <el-form :model="passwordForm" ref="passwordForm" :rules="passwordRules" label-width="100px">
        <!-- 旧密码输入框 -->
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input
              type="password"
              v-model="passwordForm.oldPassword"
              placeholder="请输入旧密码"
          />
        </el-form-item>

        <!-- 新密码输入框，带显示密码的功能 -->
        <el-form-item label="新密码" prop="newPassword">
          <el-input
              v-model="passwordForm.newPassword"
              placeholder="请输入新密码"
              show-password
          />
        </el-form-item>

        <!-- 确认密码输入框，带显示密码的功能 -->
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
              v-model="passwordForm.confirmPassword"
              placeholder="请确认新密码"
              show-password
          />
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>



<script>
import { mapState } from 'vuex';
import {changePassword} from "@/api/studentUser";

export default {
  name: 'HeaderComponent',
  data() {
    return {
      dialogVisible: false,  // 控制弹窗的显示与隐藏
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入旧密码', trigger: 'blur' },
        ],
        newPassword: [
          {
            required: true,
            message: '请输入新密码',
            trigger: 'blur'
          },
          {
            pattern:  /^.*(?=.{6,16})(?=.*\d)(?=.*[A-Z])(?=.*[a-z])(?=.*[!@#$%^&*?.]).*$/,
            message: '6-16位，包括至少1个大写字母，1个小写字母，1个数字，1个特殊字符',
            trigger: 'blur'
          }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value !== this.passwordForm.newPassword) {
                callback(new Error('两次输入的密码不一致'));
              } else {
                callback();
              }
            },
            trigger: 'blur'
          }
        ]
      }
    };
  },
  computed: {
    ...mapState(['avatarPath'])
  },
  methods: {
    // 处理下拉菜单的命令
    handleCommand(command) {
      this.$nextTick(() => {
        if (command === 'exit') {
          this.logOut();  // 退出操作
        } else if (command === 'person-info') {
          this.checkInfo();
          // 跳转到个人信息页面
        } else if (command === 'swiftAccount') {
          this.switchAccount();  // 跳转到登录页面
        } else if (command === 'change-password') {
          this.dialogVisible = true; // 弹出修改密码对话框
        }
      });
    },
    // 检查用户信息
    checkInfo() {
      // 跳转到不同角色的个人信息页面
      if(this.$store.state.role === '0') {
        this.$router.push({name: 'studentcheckInfo'});
      }
      else if (this.$store.state.role === '1'){
        this.$router.push({name: 'TeacherCheckInfo'});
      }
      else if (this.$store.state.role === '2'){
        // alert('教务的个人信息界面未做');
        this.$router.push({name: 'AdminCheckInfo'});
      }
    },
    // 退出登录
    logOut() {
      this.$confirm('确认退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        sessionStorage.clear();
        localStorage.clear();
        this.$message({
          type: 'success',
          message: '已退出登录!'
        });
        this.$router.push('/'); // 跳转到登录页面
      }).catch(() => {
        // 用户取消操作
      });
    },
    // 切换用户
    switchAccount() {
      this.$confirm('确认切换用户吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        sessionStorage.clear();
        localStorage.clear();
        this.$router.push('/');
      }).catch(() => {
        // 取消切换
      });
    },
    // 重置表单
    resetForm() {
      this.$refs.passwordForm.resetFields();
    },
    // 提交表单
    submitForm() {
      this.$refs.passwordForm.validate((valid) => {
        if (valid) {
          this.changePassword();  // 调用修改密码方法
        } else {
          this.$message.error('确保输入格式的正确！');
        }
      });
    },
    // 处理密码修改逻辑
    async changePassword() {
      // 调用后端 API 修改密码，传递旧密码和新密码
      const response = await changePassword(this.$store.state.userId, this.$store.state.role, this.passwordForm.oldPassword,this.passwordForm.newPassword)
      if(response.data.code === 1) {
        this.$message.success('密码修改成功！');
        this.dialogVisible = false;  // 关闭对话框
        this.resetForm();  // 重置表单
      }else{
        this.$message.error(response.data.msg);
      }
    }
  }
};
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 10px 20px;
}

.el-dialog {
  border-radius: 10px;
}

.el-button--primary {
  background-color: #409EFF;
  border-color: #409EFF;
}

.el-button {
  margin-left: 10px;
}

.el-form-item {
  margin-bottom: 34px;  /* 增加表单项之间的间距 */
}

.el-form-item .el-input {
  margin-bottom: 8px;  /* 给输入框与错误提示之间增加间距 */
}

.el-form-item .el-form-item__error {
  margin-top: 8px;  /* 错误提示与输入框之间增加间距 */
  font-size: 14px;
}
</style>
