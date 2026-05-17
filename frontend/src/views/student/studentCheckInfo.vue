<template>
    <el-container class="profile-container" v-if="isDataLoaded">
      <!-- 顶部灰色背景区域 -->
      <div class="sidebar">
        <span class="title">个人信息</span>
      </div>

      <!-- 中间的头像和个人信息 -->
      <div class="profile-content">
        <!-- 点击头像上传新图片 -->
        <input type="file" ref="fileInput" style="display: none;" @change="uploadAvatar"/>
        <img :src="this.avatarUrl" class="avatar" alt="个人头像" @click="selectAvatar" />

        <div class="profile-info">
          <p><strong>学号：</strong>{{ this.studentId }}</p>
          <p><strong>姓名：</strong>{{ this.name }}</p>
          <p><strong>性别：</strong>{{ this.gender === 0 ? '男' : '女' }}</p>
          <p><strong>手机号：</strong>{{ this.contact }}</p>
        </div>

        <!-- 底部的按钮 -->
        <div class="button-group">
          <el-button type="primary" @click="goBack" class="action-button">返回</el-button>
          <el-button type="primary" @click="showEditDialog" class="action-button">修改资料</el-button>
        </div>
      </div>

      <!-- 修改资料的模态窗口 -->
      <el-dialog title="修改资料" :visible.sync="editDialogVisible" width="30%">
        <el-form label-position="left" label-width="80px">
          <el-form-item label="学号">
            <el-input v-model="studentId" disabled></el-input>
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="name" disabled></el-input>
          </el-form-item>
          <el-form-item label="性别">
            <el-input :value="genderText" disabled></el-input>
<!--            <el-select v-model="gender" placeholder="请选择性别">-->
<!--              <el-option label="男" :value=0></el-option>-->
<!--              <el-option label="女" :value=1></el-option>-->
<!--            </el-select>-->
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="contact"></el-input>
          </el-form-item>
        </el-form>
        <span slot="footer" class="dialog-footer">
          <el-button @click="editDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="saveChanges">确 定</el-button>
        </span>
      </el-dialog>
    </el-container>
</template>

<script>
import {getInfo, modifyUserInfo, upload} from '@/api/studentUser';

export default {
  data() {
    return {
      avatarUrl: "", // 默认头像地址
      studentId: "",
      name: "",
      gender: null,
      contact: "",
      editDialogVisible: false,
      isDataLoaded: false, // 新增一个标志位
    };
  },
  computed: {
    genderText() {
      return this.gender === 0 ? '男' : '女';
    }
  },
  async mounted() {
    this.avatarUrl = this.$store.state.avatarPath;
    await this.handleRouteParams();
  },
  methods: {

    goBack() {
      this.$router.go(-1);
    },
    showEditDialog() {
      this.editDialogVisible = true;
    },
    selectAvatar() {
      this.$refs.fileInput.click(); // 触发文件选择
    },
    async uploadAvatar(event) {
      const file = event.target.files[0];
      if (!file) return;

      const formData = new FormData();
      formData.append('file', file);

      try {
        const response = await upload(this.$store.state.userId, parseInt(this.$store.state.role), formData);
        if(response.data.code===1){
          this.avatarUrl = response.data.data;
          this.$store.commit('setAvatarPath', this.avatarUrl);
          this.$message.success("头像更新成功！");
        }
        else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("上传头像失败:", error);
        this.$message.error("上传头像失败，请重试。");
      }
    },
    async handleRouteParams() {
      try {
        const response = await getInfo(this.$store.state.userId, parseInt(this.$store.state.role));
        if(response.data.code ===1) {
          const userInfo = response.data.data;
          this.studentId = userInfo.studentId;
          this.name = userInfo.name;
          this.gender = userInfo.gender;
          this.contact = userInfo.contact;
          this.isDataLoaded = true; // 数据加载完成后设置标志位
          console.log("User info fetched successfully:", userInfo);
        }
        else{
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("获取用户信息失败:", error);
        this.$message.error("获取用户信息失败，请重试。");
      }
    },
    async saveChanges(){
      try{
        const response = await modifyUserInfo(this.$store.state.userId, parseInt(this.$store.state.role), this.contact);
        if(response.data.code === 1){
          this.$message.success("修改成功！");
          this.editDialogVisible = false;
        }
        else{
          this.$message.error(response.data.msg);
        }
      }catch(error){
        this.$message.error(error);
      }

    }
  },
};
</script>


<style scoped>
.profile-container {
  margin-top: 40px;
  margin-left: 350px;
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  max-width: 800px;
  box-shadow: 0px 0px 10px rgba(0, 0, 0, 0.1);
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

.profile-content {
  flex: 1;
  text-align: center  ;
  padding: 20px;
}

.avatar {
  width: 100px;  /* 或者你可以根据需要设置任何固定宽度 */
  height: 100px; /* 高度也要设为相同的数值，确保是正方形 */
  margin-bottom: 10px;
  border: 2px solid #ddd;
  border-radius: 50%; /* 50% 确保圆形效果 */
  object-fit: cover; /* 确保图片不被拉伸，保持比例 */
}

.profile-info {
  margin-left: 290px;
  font-size: 18px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 20px;
  text-align: left; /* 左对齐文本 */
}

.button-group {
  display: flex;
  justify-content: center;
  gap: 120px;
  margin-top: 30px;
}

.action-button {
  background-color: #f0b27a;
  border-color: #f0b27a;
  width: 100px;
  border-radius: 20px;
}
</style>
