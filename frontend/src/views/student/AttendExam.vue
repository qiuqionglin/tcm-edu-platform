<template>
  <el-container>
    <!-- 顶部标题栏 -->
    <el-header class="header">
      <div class="header-title">考试</div>
    </el-header>

    <el-main>
      <div class="result-page">
        <div class="result-card">
          <h2 class="title" style="margin-bottom: 40px; margin-top: -15px"><b>考试详情</b></h2>

          <div class="result-details">
            <p>考试名称：{{ resultDetails.name }}</p>
            <p>开始时间：{{ resultDetails.startTime }}</p>
            <p>结束时间：{{ resultDetails.endTime }}</p>
            <p>考试总时长：{{ resultDetails.examTotalDuration }}分钟</p>
            <p>总分：{{ resultDetails.totalScore }}</p>
          </div>

          <!-- 进入考试按钮 -->
          <el-button
            v-if="isExamTime"
            type="primary"
            plain
              class="details-button"
            @click="enterExam"
          >
          进入考试
          </el-button>
          <p v-else style="color: red; margin-top: 10px;">未到考试时间，暂时无法进入考试</p>
        </div>
      </div>
    </el-main>
  </el-container>
</template>

<script>
import {getIncompletedDetails} from "@/api/studentUser";
export default {
  name: "AttendExam",
  data() {
    return {
      resultDetails: {
      },
      isExamTime: false, // 检查是否在考试时间内
    };
  },
  async mounted() {
    // 获取 URL 中传递的 ExamId 参数
    const ExamId = this.$route.query.ExamId;

    try {
      // 请求后端接口，传递 ExamId 获取考试详情
      const response = await getIncompletedDetails(this.$store.state.userId, ExamId);
      if(response.data.code !== 1){
        this.$message.error(response.data.msg);
      }
      else {
        // 将后端返回的数据填充到 resultDetails
        const data = response.data.data;
        this.resultDetails = {
          name: data.name,
          startTime: data.startTime,
          endTime: data.endTime,
          examTotalDuration: data.examDuration,
          totalScore: data.score
        };
      }
      // 延迟检查考试时间，确保页面已加载完
      setTimeout(() => {
        this.checkExamTime();
      }, 100);  // 延迟 100ms 执行 checkExamTime
    } catch (error) {
      console.error("Error fetching exam details:", error);
    }
  },

  methods: {
    // 进入考试
    enterExam() {
      // 跳转到考试页面，并通过 URL 参数传递 examId
      const ExamId = this.$route.query.ExamId;
      const currentTime = new Date();
      const endTime=new Date(this.resultDetails.endTime);
      const timeDifference = endTime-currentTime;
      const examDuration = Math.floor(timeDifference / 1000);
      this.$router.push({
        name: 'incompletedpaper', // 假设考试页面的路由名称是 ExamPage
        query: { examId: ExamId, examTotalDuration: examDuration}
      });
      // 在此处加入实际的进入考试页面跳转逻辑
    },
    // 检查当前时间是否在考试时间范围内
    checkExamTime() {
      const currentTime = new Date();
      const startTime = new Date(this.resultDetails.startTime);
      const endTime = new Date(this.resultDetails.endTime);

      // 如果当前时间在考试开始和结束时间之间，启用按钮
      this.isExamTime = currentTime >= startTime && currentTime <= endTime;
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

.resultCard {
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

.resultDetails {
  text-align: left;
  background-color: #f7f9fc;
  padding: 15px;
  border-radius: 5px;
  font-size: 14px;
  color: #333;
  margin-bottom: 20px;
}

.detailsButton {
  color: #409eff;
  border-color: #409eff;
}

.details-button:hover {
  background-color: #f0f9ff;
  border-color: #409eff;
}
</style>