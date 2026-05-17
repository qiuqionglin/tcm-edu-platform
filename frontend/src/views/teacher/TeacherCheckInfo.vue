<template>
  <el-container class="profileContainer" v-if="isDataLoaded">
    <!-- 顶部灰色背景区域 -->
    <div class="sidebar">
      <span class="title">个人信息</span>
    </div>

    <!-- 中间的头像和个人信息 -->
    <div class="profileContent">
      <!-- 点击头像上传新图片 -->
      <input type="file" ref="fileInput" style="display: none;" @change="uploadAvatar"/>
      <img :src="this.avatarUrl" class="avatar" alt="个人头像" @click="selectAvatar" />

      <div class="profileInfo">
        <p><strong>工号：</strong>{{ this.userId }}</p>
        <p><strong>姓名：</strong>{{ this.name }}</p>
        <p><strong>性别：</strong>{{ this.gender === 0 ? '男' : '女' }}</p>
        <p><strong>手机号：</strong>{{ this.contact }}</p>
      </div>

      <!-- 底部的按钮 -->
      <div class="buttonGroup">
        <el-button type="primary" @click="goBack" class="actionButton">返回</el-button>
        <el-button type="primary" @click="editDialogVisible = true" class="actionButton">修改资料</el-button>
      </div>
    </div>

    <!-- 修改资料的模态窗口 -->
    <el-dialog title="修改资料" :visible.sync="editDialogVisible" width="30%">
      <el-form label-position="left" label-width="80px">
        <el-form-item label="工号">
          <el-input v-model="userId" disabled></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="name" disabled></el-input>
        </el-form-item>
        <el-form-item label="性别">
          <el-input v-model="gender" disabled></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="contact"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialogFooter">
          <el-button @click="editDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="saveChanges">确 定</el-button>
        </span>
    </el-dialog>
  </el-container>
</template>

<script>
import { getInfo } from "@/api/teacherUser";
import { updateInfo } from "@/api/teacherUser";
import { uploadAvatar } from "@/api/teacherUser";

export default {
  data() {
    return {
      userId: this.$store.state.userId,
      userType: parseInt(this.$store.state.role),
      avatarUrl: "", // 默认头像地址
      name: "",
      gender: null,
      contact: "",
      editDialogVisible: false,
      isDataLoaded: false, // 新增一个标志位
    };
  },

  methods: {
    /* 获取个人数据 */
    async getInfo() {
      getInfo(this.userId, this.userType).then(res => {
        if (res.data.code === 1) {
          console.log('res:', res)
          this.name = res.data.data.name;
          this.gender = res.data.data.gender;
          this.contact = res.data.data.contact;
          this.avatarUrl = res.data.data.avatarPath;
          this.isDataLoaded = true;
        } else {
          this.$message({
            type: 'error',
            message: '获取个人信息失败'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取个人信息失败: ' + error.message
        });
      });
    },

    /* 保存更改 */
    async saveChanges(){
      updateInfo(this.userId, this.userType, this.contact).then(res => {
        if (res.data.code === 1) {
          this.$message({
            type: 'success',
            message: '个人信息修改成功'
          });
          this.$router.go(0);
        } else {
          this.$message({
            type: 'error',
            message: '个人信息修改失败'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '个人信息修改失败: ' + error.message
        });
      });
    },

    /* 选择头像 */
    selectAvatar() {
      this.$refs.fileInput.click(); // 触发文件选择
    },

    /* 上传头像 */
    async uploadAvatar(event) {
      const file = event.target.files[0];
      if (!file) return;

      const formData = new FormData();
      formData.append('file', file);

      uploadAvatar(this.userId, this.userType, formData).then(res => {
        if(res.data.code===1){
          this.avatarUrl = res.data.data;
          this.$store.commit('setAvatarPath', this.avatarUrl);
          this.$message({
            type: 'success',
            message: '头像上传成功！'
          });
        }
        else {
          this.$message({
            type: 'error',
            message: '头像上传失败'
          });
        }
      }).catch(error => {
        console.error(error);
        this.$message({
          type: 'error',
          message: '头像上传失败:' + error.message
        });
      })
    },

    /* 返回上个页面 */
    goBack() {
      this.$router.go(-1);
    },
  },

  created() {
    this.avatarUrl = this.$store.state.avatarPath;
    this.getInfo();
  },
};
</script>


<style scoped>
.profileContainer {
  margin-top: 40px;
  margin-left: 350px;
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  max-width: 800px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
  overflow: hidden;
}

.sidebar {
  background-color: #e0e0e0;
  padding: 20px;
  width: 800px;
}
.title{
  font-size: 20px;
  margin-left: 350px;
  margin-top: 20px;
}

.profileContent {
  flex: 1;
  text-align: center  ;
  padding: 20px;
}

.avatar {
  width: 80px;
  height: 80px;
  margin-bottom: 10px;
  border: 2px solid #ddd;
  border-radius: 50%;
  object-fit: cover;
}

.profileInfo {
  margin-left: 290px;
  font-size: 18px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 20px;
  text-align: left; /* 左对齐文本 */
}

.buttonGroup {
  display: flex;
  justify-content: center;
  gap: 120px;
  margin-top: 30px;
}

.actionButton {
  background-color: #f0b27a;
  border-color: #f0b27a;
  width: 100px;
  border-radius: 20px;
}
</style>
