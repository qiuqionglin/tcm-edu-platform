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
        <h2>找回密码</h2>
        <h3>请填写完整的电话号码{{ formattedPhone }}验证身份</h3>
        <el-form :model="verifyData" :rules="rules" ref="forgetForm">
          <el-form-item prop="phone" style="margin-left: 170px;width: 60%; margin-top:20px">
            <el-input
                v-model="verifyData.phone"
                placeholder="请输入手机号"
                prefix-icon="el-icon-mobile-phone"
                clearable
            />
          </el-form-item>
          <el-form-item prop="verificationCode" style="margin-left: 170px;width: 60%">
            <el-input
                v-model="verifyData.verificationCode"
                placeholder="请输入验证码"
                prefix-icon="el-icon-key"
                clearable
            >
              <template #append>
                <el-button
                    type="primary"
                    size="mini"
                    :disabled="!isgetCode"
                    @click="getVerificationCode"
                    style="background-color: #409eff;
                    color: white;
                    font-size: 12px;
                    border: none;
                    height: 40px;
                    margin-right: -20px;"
                >
                  {{ isgetCode ? "点击获取" : (countdown > 0 ? `${countdown}s` : "重新发送") }}
                </el-button>
              </template>
            </el-input>
          </el-form-item>
          <el-button
              style="width: 50% ; margin-left: 180px;border-color: #ffa500;background-image: linear-gradient(to right, #f36405, #ffa500);"
              type="primary"
              @click="verifyCode"
          >
            确认
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import {getVerifyCode,confirmCode} from "@/api/studentUser";

export default {
  data() {
    return {
      userType: null,
      userId: '',
      verifyData: {
        account:'',
        phone: '',
        verificationCode: '',
        userType: null,
      },
      rules: {
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
        ],
        verificationCode: [
          { required: true, message: '请输入验证码', trigger: 'blur' },
          { min: 6, max: 6, message: '验证码长度为6位', trigger: 'blur' }
        ]
      },
      countdown: 60, // 倒计时时间
      isgetCode: true, // 是否可以获取验证码
      timer: null, // 定时器
    };
  },
  created() {
    this.userId=this.$route.query.userId;
    this.userType=this.$route.query.userType;
  },
  computed:{
    formattedPhone() {
      const phone = this.$store.state.phone;
      if (phone.length === 11) {
        return `${phone.slice(0, 3)}****${phone.slice(7)}`;
      }
      return phone;
    }
  },
  methods: {
    getVerificationCode() {
      this.$refs.forgetForm.validateField('phone',(errorMessage) => {
        if( this.verifyData.phone!==this.$store.state.phone ){
          this.$message.error('手机号与注册手机号不一致');
          return;
        }
        if (errorMessage) {
          return;
        }
        //后端交互
        getVerifyCode(this.userType,this.userId,this.verifyData.phone).then(res => {
          if (res.data.code === 1) {
            // 验证码发送成功
            this.$message.success('验证码发送成功,请查看你的手机');
            // 启动倒计时
            this.isgetCode = false;
            this.countdown = 60;
            this.timer = setInterval(() => {
              this.countdown -= 1;
              if (this.countdown <= 0) {
                clearInterval(this.timer);
                this.isgetCode = true;
              }
            }, 1000);
          } else {
            // 验证码发送失败
            this.$message.error(res.data.msg);
          }
        }).catch(error => {
          this.$message.error(error);
        });
      });
    },
    verifyCode() {
      this.$refs.forgetForm.validate((valid) => {
        if (valid) {
          //确认验证码
          confirmCode(this.userType,this.userId,this.verifyData.phone,this.verifyData.verificationCode).then(res => {
            if (res.data.code === 1) {
              // 验证码验证成功
              this.$message.success('验证码验证成功');
              this.$router.push({
                path:'/modifypassword',
                query: {
                  userId: this.userId,
                  userType: this.userType
                }
              });
            } else {
              // 验证码验证失败
              this.$message.error(res.data.msg);
            }
          })
        } else {
          this.$message.error('请检查输入信息');
          return false;
        }
      });
    },
  },
  beforeDestroy() {
    // 清除定时器，防止内存泄漏
    if (this.timer) clearInterval(this.timer);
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
