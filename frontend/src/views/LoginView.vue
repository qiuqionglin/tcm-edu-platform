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
        <h2>登录</h2>
        <h3>发现更多知识</h3>
        <el-form :model="loginData" :rules="rules" ref="loginForm" >
          <!-- 添加用户类型选择的下拉框 -->
          <el-form-item prop="userType" style="margin-left: 170px; width: 60%; margin-top: 0px;">
            <el-select v-model.number="loginData.userType " placeholder="请选择用户类型">
              <el-option label="教务人员" :value="2"></el-option>
              <el-option label="教师" :value="1"></el-option>
              <el-option label="学生" :value="0"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item prop="account" style="margin-left: 170px;width: 60%; margin-top:20px">
            <el-input
                v-model="loginData.account"
                placeholder="请输入账号"
                prefix-icon="el-icon-user"
                clearable
            />
          </el-form-item>
          <el-form-item prop="password" style="margin-left: 170px;width: 60%">
            <el-input
                type="password"
                v-model="loginData.password"
                placeholder="请输入密码"
                prefix-icon="el-icon-lock"
                clearable
                show-password
            />
          </el-form-item>
          <div class="forgot-password">
            <router-link to="/forgetpassword">忘记密码？</router-link>
          </div>
          <el-button style="width: 50% ; margin-left: 180px;border-color: #ffa500;background-image: linear-gradient(to right, #f36405, #ffa500); " type="primary" @click="login">
            登录
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>
<script>
import {login} from "@/api/studentUser";

export default {
  data() {
    return {
      loginData: { // 登录数据
        account: '',
        password: '',
        userType:null
      },
      rules: { // 验证规则
        account: [
          { required: true, message: '请输入账户', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    // login_test() {
    //   this.$refs['loginForm'].validate((valid) => {
    //     if (valid) {
    //       localStorage.setItem('userRole', this.loginData.userType);
    //       if(this.loginData.userType === 0) {
    //         this.$router.push("/doctor_aq");
    //       } else if(this.loginData.userType === 1) {
    //         this.$router.push("/doctor_aq");
    //       } else if(this.loginData.userType === 2) {
    //         this.$router.push("/question_bank_manage");
    //       }
    //     }
    //   })
    // },

    // 登录
    login() {
      this.$refs['loginForm'].validate((valid) => {
        if (valid) {
          login(this.loginData.account, this.loginData.password, this.loginData.userType).then((res) => {
            console.log(res);
            if (res.data.code === 1) {
            // 登录成功,拿到令牌
              sessionStorage.setItem('token', res.data.data.token);
              const loginUser = res.data.data; // 假设返回的数据中包含用户信息
              this.$message({
                message: '登录成功！',
                type: 'success',
                duration: 1000
              });

              // 将用户信息存储到 Vuex store 中
              this.$store.commit('setUserId', loginUser.userId);
              this.$store.commit('setUserName', loginUser.userName);
              this.$store.commit('setAvatarPath', loginUser.avatarPath);

              setTimeout(() => {
                localStorage.setItem('userRole', this.loginData.userType);
                if (this.loginData.userType === 0 || this.loginData.userType === 1) {
                  this.$router.push("/doctor_aq");
                } else if (this.loginData.userType === 2) {
                  this.$router.push("/question_bank_manage");
                }
              }, 1000);
            }
            else{
              this.$message.error(res.data.msg);
            }
          }).catch((error) => {
            console.log(error);
          });
        } else {
          console.log('valid error login');
          return;
        }
      });
    }
  }
}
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
  width: 155%;
  height: 100%;
  border-radius: 0px;
  margin-left: 119px;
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

h3{
  font-size: 10px;
  color: rgba(51, 51, 51, 0.44);
  margin-left: 180px;
}

.forgot-password {
  text-align: right;
  margin-bottom: 20px;
  font-size: 10px;
}

.forgot-password a {
  color: #d95b04;
  text-decoration: none;
}
</style>