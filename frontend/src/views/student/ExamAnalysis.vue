<template>
  <el-main>
    <!-- 动态标题区域 -->
    <header class="header">
      <h2>{{ this.$route.query.ExamName }}</h2>
    </header>
    <div class="analysis-container">
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="header-info">
        <el-col :span="12">
          <div class="stat-card">
            <p class="stat-card-title">得分情况</p>
            <!-- 使用format定制显示内容 -->
            <el-progress 
              type="circle" 
              color=#e6a26d
              :percentage="studentPercentage"
              :format="formatProgressText"
              :width="120"
            ></el-progress> 
          </div>
        </el-col>
        <el-col :span="12">
          <div class="stat-card">
            <p class="stat-card-title">用时情况</p>
            <div class="result-details">
              <p>考试时间：{{ resultDetails.receivedTime }}</p>
              <p>结束时间：{{ resultDetails.submittedTime }}</p>
              <p>考试用时：{{ resultDetails.examDuration }}分钟</p>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 学生对知识库掌握程度 -->
      <el-row :gutter="20" class="chart-section">
        <el-col :span="24">
          <h3>知识库掌握程度</h3>
          <div ref="masteryChart" class="chart"></div>
        </el-col>
        <el-col :span="24">
          <h3>教师评语</h3>
          <div class="feedback-content" v-html="formattedComment"></div>
        </el-col>
      </el-row>

      <!-- 退出按钮 -->
      <el-row>
        <el-col :span="24" class="exit-btn-container">
          <el-button @click="closeWindow" type="danger" plain>退出</el-button>
        </el-col>
      </el-row>
    </div>
  </el-main>
</template>


<script>
import * as echarts from 'echarts';
import { getExamAnalyse, getCompletedDetails } from "@/api/studentUser";

export default {
  data() {
    return {
      rightTotalScore: null,
      studentTotalScore: null,
      feedback: {
        comment: ''
      },
      masteryData: [],
      resultDetails: {}
    };
  },
  computed: {
    formattedComment() {
      const comment = this.feedback.comment || '';
      return comment.replace(/\n/g, '<br/>');
    },
    studentPercentage() {
      return this.rightTotalScore && this.studentTotalScore
        ? (this.studentTotalScore / this.rightTotalScore) * 100
        : 0;
    },
  },
  methods: {
    async fetchAnalysisData(examId, studentId) {
      const loadingInstance = this.$loading({
        lock: true,
        text: '正在努力分析...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });
      try {
        const response = await getExamAnalyse(studentId, examId);
        if (response.data.code === 1) {
          this.studentTotalScore = response.data.data.score.studentTotalScore;
          this.rightTotalScore = response.data.data.score.rightTotalScore;
          this.feedback = response.data.data.feedback;
          this.masteryData = response.data.data.feedback.masteryOfQuestionBank;
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("Error fetching analysis data:", error);
      } finally {
        loadingInstance.close();
      }
    },
    closeWindow() {
      this.$router.push("/student_exam_manage");
    },

    async fetchCompletedDetails(examId, studentId) {
      try {
        const response = await getCompletedDetails(studentId, examId);
        if (response.data.code === 1) {
          const data = response.data.data;
          this.resultDetails = {
            name: data.name,
            receivedTime: data.receivedTime,
            submittedTime: data.submittedTime,
            examDuration: data.examDuration,
            score: data.score
          };
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("Error fetching exam details:", error);
      }
    },

    formatProgressText() {
      return `${this.studentTotalScore}分 / ${this.rightTotalScore}分`;
    },

    initMasteryChart() {
      const masteryChart = echarts.init(this.$refs.masteryChart);
      const option = {
        xAxis: {
          type: 'category',
          data: this.masteryData.map(item => item.questionTypeName),
          axisLabel: { fontSize: 12 }
        },
        yAxis: {
          type: 'value',
          max: 100,
          interval: 10,
          axisLabel: { fontSize: 15 }
        },
        series: [
          {
            data: this.masteryData.map(item => item.percent),
            type: 'bar',
            itemStyle: { color: '#c8926d' },
            barWidth: '10%',
            label: {
              show: true,
              position: 'top',
              fontSize: 15,
              color: '#333',
              formatter: function (params) {
                return `${params.value}%`;
              }
            }
          }
        ]
      };
      masteryChart.setOption(option);
    }
  },

  async mounted() {
    const examId = this.$route.query.ExamId;
    const studentId = this.$store.state.userId;
    await this.fetchAnalysisData(examId, studentId);
    await this.fetchCompletedDetails(examId, studentId);
    this.initMasteryChart();
  }
};
</script>

<style scoped>
/* 基础布局和外观 */
.el-main {
  padding: 20px;
}
/* 退出按钮样式 */
.exit-btn-container {
  text-align: center;
  margin-top: 20px;
}

.exit-btn-container .el-button {
  width: 120px;
  height: 40px;
}
.analysis-container {
  padding: 20px;
  border-radius: 7px;
  background-color: #f4f4f4; /* 轻微背景色 */
}

/* 标题区域 */
.header {
  text-align: center;
  color: #c8926d;
  font-size: 24px;
}

/* 卡片样式 */
.stat-card {
  text-align: center;
  height: 200px;
  background: linear-gradient(to right, #e0cfc3, #c6a58d);
  color: white;
  padding: 10px;
  border-radius: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.stat-card-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 5px;
}

/* 结果详情部分 */
.result-details p {
  font-size: 16px;
  color: #444;
  margin: 10px 0;
}

/* 图表区 */
.chart-section {
  margin-top: 20px;
}

.chart {
  height: 400px;
  width: 100%;
}

.feedback-content {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.5;
}

/* 小细节调整 */
h3 {
  color: #444;
  font-size: 20px;
  margin-bottom: 20px;
}
</style>
