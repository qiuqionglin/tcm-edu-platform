<template>
  <el-container style="overflow: hidden">
    <!-- 考试标题 -->
    <el-header class="header">
      <h2 class="header-title">题库训练</h2>
      <img src="../../assets/logo.png" alt="中医问答平台 Logo" class="header-logo" />
    </el-header>
    <div>
      <hr class="divider-line">
    </div>
    <el-main>
      <div class="exam-container">
        <!-- 左侧题目展示 -->
        <div class="questions-container">
          <div v-if="currentQuestion" class="question-card">
            <h3>题目 {{ currentIndex + 1 }}</h3>
            <div class="question-stem">
              <p>{{ currentQuestion.stem }}</p>
            </div>

            <div class="answer-container">
              <div class="answer-row">
                <!-- 左侧“你的答案” -->
                <div class="answer-section your-answer-box">
                  <p>你的答案</p>
                  <p><strong>病症：</strong><i>(满分：{{ currentQuestion.diagnosisScore }}分)</i> </p>
                  <el-input
                      type="textarea"
                      v-model="currentQuestion.diagnosisAns"
                      placeholder="请输入病症答案"
                      @input="markAnswered(currentIndex)"
                      :autosize="{ minRows: 3, maxRows: 5 }"
                  ></el-input>
                  <p><strong>药方：</strong><i>(满分：{{ currentQuestion.prescriptionScore }}分)</i></p>
                  <el-input
                      type="textarea"
                      v-model="currentQuestion.prescriptionAns"
                      placeholder="请输入药方答案"
                      @input="markAnswered(currentIndex)"
                      :autosize="{ minRows: 3, maxRows: 5 }"
                  ></el-input>
                  <div v-if="currentQuestion.studentDiagnosisScore !== -1 || currentQuestion.studentPrescriptionScore !== -1">
                    <p><strong>病症得分：</strong> {{ currentQuestion.studentDiagnosisScore }}</p>
                    <p><strong>药方得分：</strong> {{ currentQuestion.studentPrescriptionScore }}</p>
                  </div>
                </div>

                <!-- 右侧“正确答案” -->
                <div v-if="showCorrectAnswer" class="answer-section correct-answer-box">
                  <p><strong>病症：</strong> {{ currentQuestion.diagnosisAnswer }}</p>
                  <p><strong>药方：</strong> {{ currentQuestion.prescriptionAnswer }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧操作按钮 -->
        <div class="sidebar">
          <div class="nav-buttons">
            <button class="nav-button" @click="prevQuestion" :disabled="currentIndex === 0">上一题</button>
            <button class="nav-button" @click="nextQuestion" :disabled="currentIndex === questions.length - 1">下一题</button>
            <button class="answer-button" @click="toggleAnswerVisibility">查看答案</button>
            <button class="nav-button" @click="confirmAdd">添加至错题集</button>
          </div>
          <button class="submit-button" @click="confirmSubmit">提交答案</button>
          <button class="exit-button" @click="confirmExit">退出练习</button>
        </div>
      </div>
    </el-main>
  </el-container>
</template>



<script>
import { MessageBox } from 'element-ui';
import { getQuestionBankInfo, updateTrainingRecord, submitTrainingRecord } from "@/api/studentUser";

export default {
  data() {
    return {
      questionTypeId: 0,
      questions: [],
      currentIndex: 0,
      showCorrectAnswer: false,
      noQuestions: false,
      initialQuestionID: null,
      isAnswerSubmitted: false,  // 标记是否已提交答案
    };
  },
  computed: {
    currentQuestion() {
      return this.questions[this.currentIndex];
    }
  },
  methods: {
    async fetchQuestions() {
      try {
        const response = await getQuestionBankInfo(this.$store.state.userId, this.questionTypeId);
        if (response.data.code === 1) {
          this.questions = response.data.data.map(question => {
            return {
              ...question,  // 保留原有的数据
              diagnosisAns:question.diagnosisAns||'',
              prescriptionAns:question.prescriptionAns||'',
              studentDiagnosisScore: question.studentDiagnosisScore>=0?question.studentDiagnosisScore :-1 ,  // 如果没有得分，默认设为
              studentPrescriptionScore: question.studentPrescriptionScore>=0?question.studentPrescriptionScore :-1  // 同上
            };
          });

          if (this.questions.length === 0) {
            this.noQuestions = true;
            this.showNoQuestionsAlert();
          } else {
            this.noQuestions = false;
          }
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("Failed to fetch questions:", error);
      }
    },
    showNoQuestionsAlert() {
      MessageBox.alert('所有题目已完成', '提示', {
        confirmButtonText: '退出',
        type: 'info',
        callback: () => {
          this.exitTest();
        }
      });
    },
    toggleAnswerVisibility() {
      this.showCorrectAnswer = !this.showCorrectAnswer;
    },
    markAnswered(index) {
      const question = this.questions[index];
      question.answered = question.diagnosisAns !== '' || question.prescriptionAns !== '';
    },
    prevQuestion() {
      if (this.currentIndex > 0) {
        this.currentIndex--;
        this.showCorrectAnswer = false;
      }
    },
    nextQuestion() {
      if (this.currentIndex < this.questions.length - 1) {
        this.currentIndex++;
        this.showCorrectAnswer = false;
      }
    },
    confirmAdd() {
      if (!this.isAnswerSubmitted ||(this.currentQuestion.studentDiagnosisScore === -1 ||  this.currentQuestion.studentPrescriptionScore === -1)) {
        this.$message.warning('请先提交答案，再添加至错题集');
        return;
      }

      MessageBox.confirm('确定要添加至错题集吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.addWrongQuestions();
      }).catch(() => {
        console.log("用户取消了操作");
      });
    },

    async addWrongQuestions() {
      try {
        const currentQuestion = this.questions[this.currentIndex];
        const res = await updateTrainingRecord(this.$store.state.userId, this.questionTypeId, currentQuestion.questionId, currentQuestion.diagnosisAns, currentQuestion.prescriptionAns);
        if (res.data.code === 1) {
          this.$message.success("添加成功！");
        } else {
          this.$message.error(res.data.msg + ',请检查是否已经添加过到错题集');
        }
      } catch (error) {
        console.error("Failed to add wrong questions:", error);
      }
    },
    confirmSubmit() {
      const currentQuestion = this.questions[this.currentIndex];
      if (!currentQuestion.diagnosisAns && !currentQuestion.prescriptionAns) {
        this.$message.warning('答案不能为空，请填写答案后再提交');
        return;
      }

      MessageBox.confirm('确定要提交吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.submitQuestion();
      }).catch(() => {
        console.log("用户取消了操作");
      });
    },
    async submitQuestion() {
      const loadingInstance = this.$loading({
        lock: true,
        text: '正在努力批改...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });
      try {
        const currentQuestion = this.questions[this.currentIndex];
        const res = await submitTrainingRecord(this.$store.state.userId, this.questionTypeId, currentQuestion.questionId, currentQuestion.diagnosisAns, currentQuestion.prescriptionAns);

        if (res.data.code === 1) {
          this.$message.success("提交成功！");
          currentQuestion.studentDiagnosisScore = res.data.data.studentDiagnosisScore;
          currentQuestion.studentPrescriptionScore = res.data.data.studentPrescriptionScore;
          this.isAnswerSubmitted = true;  // 设置为已提交
        } else {
          this.$message.error(res.data.msg);
        }
      } catch (error) {
        console.error("Failed to submit:", error);
      }finally {
        loadingInstance.close();
      }
    },
    confirmExit() {
      MessageBox.confirm('确定要退出训练吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.exitTest();
      }).catch(() => {
        console.log("用户取消了操作");
      });
    },
    exitTest() {
      //window.close();
      this.$router.push({ name: 'questionBankList', query: { id: this.questionTypeId, name: this.$route.query.name } });
    }
  },
  async mounted() {
    this.questionTypeId = this.$route.query.questionTypeId;
    this.initialQuestionID = Number(this.$route.query.questionId);
    await this.fetchQuestions();
    const index = this.questions.findIndex(question => question.questionId === this.initialQuestionID);
    if (index !== -1) {
      this.currentIndex = index;
    } else {
      console.warn("未找到对应的初始题目");
      this.currentIndex = 0;
    }
  }
};
</script>



<style scoped>
/* Header */
.header {
  text-align: center;
  font-size: 24px;
  margin-top: 5px;
  margin-bottom: 10px;
  color: #862828;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.divider-line {
  width: 95%;
  border: none;
  border-top: 2px solid #ccc;
  margin-top: 15px;
}

.header-title {
  flex: 1;
  text-align: center;
  margin-top: 3%;
}

.header-logo {
  position: absolute;
  left: 15px;
  margin-top: 20px;
  width: 80px; 
  height: 72px;
}

/* Main container */
.exam-container {
  display: flex;
  flex-direction: row;
  margin-left: 10px;
  height: 85vh;
}

.sidebar {
  width: 240px;
  padding: 20px;
  text-align: center;
  border-left: 2px solid #ddd;
  position: relative;
}

.nav-button, .submit-button,.exit-button {
  width: 100%;
  height: 50px;
  margin-bottom: 20px;
  background-color: #c3865e;
  color: white;
  font-size: 18px;
  border: 1px solid #ccc;
  cursor: pointer;
  border-radius: 5px;
  transition: all 0.3s ease;
}

.nav-button:hover, .submit-button:hover,.exit-button:hover {
  background-color: #c3865e;
}

.nav-button:disabled {
  background-color: #bdbdbd;
  cursor: not-allowed;
}

.answer-button {
  width: 100%;
  height: 50px;
  background-color: #ffc42f;
  color: white;
  font-size: 18px;
  border: 1px solid #ccc;
  cursor: pointer;
  border-radius: 5px;
  overflow: hidden;
  margin-bottom: 20px;
}

.questions-container {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.question-card {
  border: 2px solid #c3865e;
  padding: 20px;
  margin-bottom: 20px;
  border-radius: 8px;
  background-color: #f9f9f9;
}

.question-stem {
  background-color: #f1f1f1;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 10px;
}

.answer-section {
  margin-top: 20px;
}

.answer-row {
  display: flex;
  justify-content: space-between;
  gap: 20px;
}

.your-answer-box,
.correct-answer-box {
  padding: 15px;
  background-color: #fff;
  border-radius: 8px;
  flex: 1;
}

.correct-answer-box {
  background-color: #f4f4f4;
  border-left: 5px solid #c3865e;
}

.el-input__inner {
  font-size: 14px;
  color: #333;
  border: 1px solid #ccc;
  border-radius: 5px;
}
/* 设置题目分隔横线样式 */
.divider-liner {
    border: none;
    border-top: 1px solid #680d0d; /* 横线颜色和粗细设置，可根据需求调整 */
    margin: 10px 0; /* 上下边距，使横线位置更合适 */
}
@media (max-width: 768px) {
  .exam-container {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
  }

  .your-answer-box,
  .correct-answer-box {
    width: 100%;
  }
}
</style>