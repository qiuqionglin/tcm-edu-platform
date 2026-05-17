<template>
  <div class="container">
    <div class="login-container">
      <!-- 左侧图片部分 -->
      <div class="image-container">
        <img src="../assets/frontCover.png" alt="中医问答平台图片" />
      </div>
      <!-- 右侧登录表单部分 -->
      <div class="login-content">
        <div class="logo-title">
          <img src="../assets/logo.png" alt="中医问答平台 Logo" />
          <p>中医问答平台</p>
        </div>
        <h2>修改密码</h2>
        <el-form :model="verifyData" :rules="rules" ref="modifyForm">
          <el-form-item prop="newpassword" style="margin-left: 170px;width: 60%; margin-top:20px">
            <el-input
                v-model="verifyData.newpassword"
                placeholder="请输入新密码"
                prefix-icon="el-icon-apple"
                clearable
            />
          </el-form-item>
          <el-form-item prop="verification" style="margin-left: 170px;width: 60%">
            <el-input
                v-model="verifyData.verification"
                placeholder="请再次输入密码"
                prefix-icon="el-icon-watermelon"
                clearable
            >
            </el-input>
          </el-form-item>
          <el-button
              style="width: 50% ; margin-left: 180px;border-color: #ffa500;background-image: linear-gradient(to right, #f36405, #ffa500);"
              type="primary"
              @click="verifyCode"
          >
            确认修改
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import{modifyPassword} from "@/api/studentUser";

export default {
  data() {
    return {
      userId:'',
      userType:null,
      verifyData: {
        newpassword: '',
        verification: '',
      },
      rules: {
        newpassword: [
          { required: true, message: '请输入新密码，不能为空', trigger: 'blur' },
          { pattern: /^.*(?=.{6,16})(?=.*\d)(?=.*[A-Z])(?=.*[a-z])(?=.*[!@#$%^&*?.]).*$/, message: '6-16位，包括至少1个大写字母，1个小写字母，1个数字，1个特殊字符', trigger: 'blur' }
        ],
        verification: [
          { required: true, message: '请再次输入密码', trigger: 'blur' },
        ]
      },
    };
  },
  created() {
    this.userId = this.$route.query.userId;
    this.userType = this.$route.query.userType;
  },
  methods: {
    verifyCode() {
      this.$refs.modifyForm.validate((valid) => {
        if (valid) {
          //确认验证码
          if(this.verifyData.newpassword !== this.verifyData.verification){
            this.$message.error('两次输入的密码不一致');
          }
          modifyPassword(this.userId,this.userType,this.verifyData.newpassword).then(res => {
            if (res.data.code === 1) {
              this.$message.success('密码修改成功');
              this.$router.push('/');
            }else{
              this.$message.error(res.data.msg);
            }
          });
        } else {
          this.$message.error('请检查输入信息');
          return false;
        }
      });
    },
  },
};
</script>

<style scoped>
.container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f0f2f5;
}

.login-container {
  display: flex;
  width: 60%;
  max-width: 1200px;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.image-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
}

.image-container img {
  width: 158%;
  height: auto;
  border-radius: 0px;
  margin-left: 125px;
}

.login-content {
  flex: 1;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.logo-title {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
}

.logo-title img {
  width: 50px;
  margin-left: 180px;
  margin-right: 1px;
}

.logo-title p {
  font-size: 24px;
  font-weight: bold;
  color: #5b2e04;
  margin: 0;
}

h2 {
  margin-top: 2px;
  margin-bottom: 0px;
  color: #333;
  margin-left: 180px;
}

h3 {
  font-size: 10px;
  color: rgba(51, 51, 51, 0.44);
  margin-left: 180px;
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
