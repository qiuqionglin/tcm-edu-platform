<template>
  <el-container>
    <!-- 顶部标题栏 -->
    <el-header class="header">
      <div class="header-title">考试</div>
    </el-header>

    <el-main>
      <div class="result-page">
        <div class="result-card">
          <h2 class="title"><b>交卷成功</b></h2>
          <p class="score">本次成绩 <b>{{resultDetails.score}}</b> 分</p>

          <div class="result-details">
            <p>考试名称：{{ resultDetails.name }}</p>
            <p>领取时间：{{ resultDetails.receivedTime }}</p>
            <p>提交时间：{{ resultDetails.submittedTime }}</p>
            <p>考试用时：{{ resultDetails.examDuration }}分钟</p>
          </div>

          <el-button type="primary" plain class="details-button" @click="checkPaperDetails">查看试卷详情</el-button>
        </div>
      </div>
    </el-main>
  </el-container>
</template>


<script>
  import { getCompletedDetails } from '@/api/studentUser';
export default {
  name: "CheckPaper",
  data() {
    return {
      resultDetails: {
      },
    };
  },
  async mounted() {
    // 获取 URL 中传递的 examId 参数
    const ExamId = this.$route.query.ExamId;

    try {
      // 请求后端接口，传递 examId 获取考试详情
      const response = await getCompletedDetails(this.$store.state.userId, ExamId);
      if(response.data.code === 1){
        // 将后端返回的数据填充到 resultDetails
        const data = response.data.data;
        this.resultDetails = {
          name: data.name,
          receivedTime: data.receivedTime,
          submittedTime: data.submittedTime,
          examDuration: data.examDuration,
          score: data.score
        };
      }
      else {
        this.$message.error(response.data.msg);
      }
    } catch (error) {
      console.error("Error fetching exam details:", error);
    }
  },
  methods: {
    checkPaperDetails() {
      // 跳转到试卷详情页面，并将 examId 传递给详情页面
      this.$router.push({ name: 'completedpaper', query: { examid: this.$route.query.ExamId, studentId: this.$store.state.userId} });
    },
  }
};
</script>

<style scoped>
/* 顶部标题栏样式 */
.header {
  background-color: #333a56;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 10px;
}

.header-title {
  font-size: 18px;
  font-weight: bold;
}

/* 主内容区域样式 */
.result-page {
  display: flex;
  justify-content: center;
  align-items: center;
  height: calc(100vh - 118px); /* 减去标题栏的高度 */
  background-image: url('//mooc1.chaoxing.com/exam-ans/mooc2/images/result_img.png');
  background-size: 30%;
  background-position: bottom right;
  background-repeat: no-repeat;
}

.result-card {
  background-color: #fff;
  border-radius: 10px;
  padding: 40px 60px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  text-align: center;
  width:350px;
}

.title {
  font-size: 28px;
  color: #409eff;
  margin-bottom: 10px;
}

.score {
  font-size: 24px;
  color: #666;
  margin-bottom: 20px;
}

.result-details {
  text-align: left;
  background-color: #f7f9fc;
  padding: 15px;
  border-radius: 5px;
  font-size: 14px;
  color: #333;
  margin-bottom: 20px;
}

.details-button {
  color: #409eff;
  border-color: #409eff;
}

.details-button:hover {
  background-color: #f0f9ff;
  border-color: #409eff;
}
</style>
