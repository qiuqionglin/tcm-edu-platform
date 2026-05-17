<template>
  <el-container style="overflow: hidden;">
    <!-- 考试标题 -->
    <el-header class="header">
      <h2 class="header-title">{{ examname }}</h2>
      <img src="../../assets/logo.png" alt="中医问答平台 Logo" class="header-logo" />
    </el-header>

    <hr class="divider-line" />

    <el-main>
      <div class="exam-container">
        <!-- 左侧题目列表 -->
        <div class="questions-container">
          <div
              v-for="(question, index) in questions"
              :key="index"
              :ref="'question-' + index"
              class="question-card"
          >
            <h3>题目 {{ index + 1 }} <span class="question-score">({{ question.score }} 分)</span></h3>
            <div class="question-stem">
              <p>{{ question.stem }}</p>
            </div>
            <div class="answer-container">
              <div class="answer-row">
                <!-- 左侧“你的答案” -->
                <div class="answer-section your-answer-box">
                  <p>你的答案</p>
                  <p><strong>病症：</strong> </p>
                  <el-input
                      type="textarea"
                      v-model="question.diagnosisAnswer"
                      placeholder="请输入病症答案"
                      @input="markAnswered(index)"
                      :autosize="{ minRows: 3, maxRows: 5 }"
                  ></el-input>
                  <p><strong>药方：</strong></p>
                  <el-input
                      type="textarea"
                      v-model="question.prescriptionAnswer"
                      placeholder="请输入药方答案"
                      @input="markAnswered(index)"
                      :autosize="{ minRows: 3, maxRows: 5 }"
                  ></el-input>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧倒计时和题目导航按钮 -->
        <div class="sidebar">
          <div class="timer">考试倒计时：{{ formattedTime }}</div>
          <div class="question-nav">
            <button
                v-for="(question, index) in questions"
                :key="index"
                :class="['nav-button', { 'answered': question.answered }]"
                @click="scrollToQuestion(index)"
            >
              {{ index + 1 }}
            </button>
          </div>
          <button class="submit-button" @click="confirmSubmit">交卷</button>
        </div>
      </div>
    </el-main>
  </el-container>
</template>


<script>
import { MessageBox } from 'element-ui';
import {getExamInfo,submitExam} from "@/api/studentUser";

export default {
  data() {
    return {
      examid: null,
      examname: "基本知识测试",
      questions: [],
      timer: 30 * 60, // 30分钟倒计时，单位为秒
      startexamtime: null,
      endexamtime: null,
    };
  },
  computed: {
    // 格式化时间为分钟:秒
    formattedTime() {
      const minutes = Math.floor(this.timer / 60);
      const seconds = this.timer % 60;
      return `${minutes}:${seconds.toString().padStart(2, '0')}`;
    }
  },
  methods: {
    
    async fetchExamData() {
      try {
        const response = await getExamInfo(this.examid);
        this.examname = response.data.data.examName;
        this.questions = response.data.data.questions.map(question => ({
          ...question,
          diagnosisAnswer: '', // 初始化病症答案
          prescriptionAnswer: '', // 初始化药方答案
          score: question.score || 5, // 默认每题 5 分，可以根据需求修改
          answered: false // 初始化已答状态
        }));
      } catch (error) {
        console.error("Failed to fetch exam data:", error);
      }
    },
    markAnswered(index) {
      const question = this.questions[index];
      question.answered = question.diagnosisAnswer !== '' || question.prescriptionAnswer !== '';

      const examAnswers = JSON.parse(localStorage.getItem(`exam_answers_${this.examid}`)) || [];
      examAnswers[index] = this.questions[index];
      localStorage.setItem(`exam_answers_${this.examid}`, JSON.stringify(examAnswers));
    },
    scrollToQuestion(index) {
      const questionElement = this.$refs[`question-${index}`][0];
      if (questionElement) {
        questionElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    },
    startTimer() {
      this.startexamtime = new Date(); // 记录开始时间
      this.timerInterval = setInterval(() => {
        if (this.timer > 0) {
          this.timer--;
        } else {
          clearInterval(this.timerInterval);
          this.submitExam(); // 倒计时结束自动提交
        }
      }, 1000);
    },
    confirmSubmit() {
      // 检查是否有未完成的题目
      const unAnsweredQuestions = this.questions.filter(question => !question.answered);

      if (unAnsweredQuestions.length > 0) {
        // 如果有未完成的题目，弹出提示框
        MessageBox.confirm(
          `你有 ${unAnsweredQuestions.length} 道题未回答，是否仍然提交考试？`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        ).then(() => {
          // 用户确认提交
          this.submitExam();
        }).catch(() => {
          console.log("用户取消了提交");
        });
      } else {
        MessageBox.confirm(
            `确认交卷吗`,
            '提示',
            {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }
        ).then(() => {
          // 用户确认提交
          this.submitExam();
        }).catch(() => {
          console.log("用户取消了提交");
        // 如果所有题目都已经回答，直接提交考试
      })
      }
    },
    async submitExam() {
      const loadingInstance = this.$loading({
        lock: true,
        text: '正在努力加载...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });
      try {
        this.endexamtime = new Date();
        // 提交答案
        const answers = this.questions.map(q => ({
          questionTypeId: q.questionTypeId,
          questionId: q.questionId,
          diagnosisAnswer: q.diagnosisAnswer,
          prescriptionAnswer: q.prescriptionAnswer
        }));

        // 提交到服务器
        const res = await submitExam(answers, this.startexamtime, this.endexamtime, this.examid, this.$store.state.userId);

        if (res.data.code === 1) {
          this.$message({
            message: '提交成功',
            type: 'success'
          });
          // 提交后清除 localStorage 数据
          localStorage.removeItem(`exam_answers_${this.examid}`);
          await this.$router.push({ path: '/afterExam', query: { ExamId: this.examid } });
        } else {
          this.$message.error(res.data.msg);
        }
      } catch (error) {
        console.error("Failed to submit exam:", error);
      } finally {
        loadingInstance.close();
      }
    }
  },
  async mounted() {
    this.examid = this.$route.query.examId;
    this.timer = this.$route.query.examTotalDuration; // 初始化倒计时
    await this.fetchExamData();

    // 从 localStorage 获取已保存的答案
    const savedAnswers = JSON.parse(localStorage.getItem(`exam_answers_${this.examid}`));
    if (savedAnswers) {
      this.questions = savedAnswers;
    }

    this.startTimer(); // 开始计时并记录开始时间
  },
  beforeDestroy() {
    // 清除计时器，防止内存泄漏
    clearInterval(this.timerInterval);
  },
};
</script>



<style scoped>
.header {
  text-align: center;
  font-size: 24px;
  margin-top: 5px;
  margin-bottom: 10px;
  color: #862828;
  display: flex;
  justify-content: center; /* 使标题居中 */
  align-items: center;
  position: relative; /* 为 logo 的绝对定位提供参考 */
}
.divider-line {
  width: 95%;
  border: none;
  border-top: 2px solid #ccc; /* 设置线条的颜色和粗细 */
  margin-top: 15px;
}

.header-title {
  flex: 1; /* 占据中间位置，使标题在中间 */
  text-align: center;
}

.header-logo {
  position: absolute;
  left: 15px; /* 将 logo 放置到右边 */
  width: 8%;
}

.exam-container {
  display: flex;
  flex-direction: row;
  margin-left: 10px;
}
.el-container {
  height: 100vh; /* 设置为视口高度 */
  overflow: hidden;
}

.sidebar {
  width: 230px;
  height: 80vh;
  padding: 20px;
  border-left: 1px solid #ccc; /* 左边分隔线 */
  text-align: center;
  overflow-y: auto;
}

.timer {
  margin-top: -5px;
  font-size: 18px;
  padding-top:10px ;
  padding-bottom: 10px;
  border-top: 1px solid #ddd;
  border-bottom: 1px solid #ddd; /* 分隔线 */
}

.question-nav {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 20px;
  justify-items: center;
  overflow: auto;
}

.nav-button {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: white;
  color: black;
  font-size: 16px;
  border: 1px solid #ccc;
  cursor: pointer;
}

.nav-button.answered {
  background-color: #ADD8E6; /* 蓝色表示已回答 */
  color: white;
  border: none;
}

.submit-button {
  margin-top: 50px;
  margin-left: 90px;
  transform: translateX(-50%);
  width: 80px;
  background-color: #e54d4d;
  color: white;
  border: none;
  padding: 10px;
  cursor: pointer;
}

.questions-container {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  height:  80vh;
  padding: 10px;
}

.question-card {
  border: 1px solid #ddd;
  padding: 30px;
  margin-bottom: 20px;
  border-radius: 8px;
  width: 95%;
}

.question-stem {
  border: 1px solid #f2e0c4;
  background-color: #fff7e6;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 10px;
}

.answer-section p {
  margin: 5px 0;
  line-height: 1.5;
}

.your-answer-box{
  padding: 15px;
  background-color: #fffff0;
  border-radius: 8px;
  width: 55%; /* 自动调整宽度 */
}

.answer-row {
  display: flex;
  gap: 20px;
}
</style>
