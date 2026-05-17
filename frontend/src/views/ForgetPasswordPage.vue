<template>
  <div class="container">
    <div class="login-container">
      <!-- 左侧图片部分 -->
      <div class="image-container">
        <img src="../assets/frontCover.png" alt="中医问答平台图片" />
      </div>
      <!-- 右侧登录表单部分 -->
      <div class="login-content">
        <el-button
            icon="el-icon-arrow-left"
            @click="$router.go(-1)"
            style="border: none; background-color: transparent; color: #5b2e04;position: absolute; right: 530px; top: 150px;">
          返回
        </el-button>
        <div class="logo-title">
          <img src="../assets/logo.png" alt="中医问答平台 Logo" />
          <p>中医问答平台</p>
        </div>
        <h2>忘记密码</h2>
        <h3>安全中心</h3>
        <el-form :model="forgetData" :rules="rules" ref="forgetForm">
          <!-- 添加用户类型选择的下拉框 -->
          <el-form-item prop="userType" style="margin-left: 170px; width: 60%; margin-top: 0px;">
            <el-select v-model.number="forgetData.userType" placeholder="请选择用户类型">
              <el-option label="教务人员" :value="2"></el-option>
              <el-option label="教师" :value="1"></el-option>
              <el-option label="学生" :value="0"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item prop="account" style="margin-left: 170px;width: 60%; margin-top:20px">
            <el-input
                v-model="forgetData.account"
                placeholder="请输入账号"
                prefix-icon="el-icon-user"
                clearable
            />
          </el-form-item>
          <el-button
              style="width: 50% ; margin-left: 180px;border-color: #ffa500;background-image: linear-gradient(to right, #f36405, #ffa500);"
              type="primary"
              @click="verifyCode"
          >
            下一步
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import {getPhone} from "@/api/studentUser";

export default {
  data() {
    return {
      forgetData: {
        account:'',
        userType: null,
      },
      rules: {
        userType: [
          { required: true, message: '请选择用户类型', trigger: 'change' }
        ],
        account: [
          { required: true, message: '请输入账号', trigger: 'blur' }
        ],
      },
    };
  },
  methods: {
    verifyCode() {
      this.$refs.forgetForm.validate((valid) => {
        if (valid) {
          getPhone(this.forgetData.account, this.forgetData.userType).then(res => {
            if (res.data.code === 1) {
              this.$store.commit('setPhone', res.data.data);
              this.$router.push({
                path:'/getverifycode',
                query: {
                  userId: this.forgetData.account,
                  userType: this.forgetData.userType
                }
              });
            }else {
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
  height: 100%;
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
</style>
