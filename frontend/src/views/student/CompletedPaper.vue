<template>
  <el-container>
    <!-- 考试标题和总分 -->
    <el-header class="header">
      <h2 class="header-title">{{ examname }}</h2>
      <img src="../../assets/logo.png" alt="中医问答平台 Logo" class="header-logo" />
      <button class="exit-btn-container" @click="closeWindow">退出</button>
    </el-header>
    <p class="total-score">总分：{{ totalScore }} 分</p>
    <hr class="divider-line" />

    <el-main>
      <!-- 控制 exam-container 宽度的动态类 -->
      <div :class="['exam-container', { 'sidebar-open': showSidebar }]">
        <!-- 左侧题目列表 -->
        <div class="questions-container">
          <div v-for="(question, index) in questions" :key="index" :ref="'question-' + index" class="question-card">
            <!-- 题目区域 -->
            <h3>题目 {{ index + 1 }} （总分：{{ question.correctDiagnosisScore + question.correctPrescriptionScore }} 分）</h3>
            <div class="question-stem">
              <p>{{ question.questionStem }}</p>
            </div>

            <!-- 答案区域 -->
            <div class="answer-container">
              <div class="answer-row">
                <!-- 左侧“你的答案” -->
                <div class="my-answer">
                  <p>你的答案:</p>
                  <p><strong>病症(得分：{{ question.myDiagnosisScore }})：</strong> {{ question.myDiagnosis }}</p>
                  <p><strong>药方(得分：{{ question.myPrescriptionScore }})：</strong> {{ question.myPrescriptionAnswer }}</p>
                </div>

                <!-- 右侧“正确答案” -->
                <div class="correct-answer">
                  <p>正确答案：</p>
                  <p><strong>病症(满分：{{ question.correctDiagnosisScore }})：</strong> {{ question.correctDiagnosisAnswer }}</p>
                  <p><strong>药方(满分：{{ question.correctPrescriptionScore }})：</strong> {{ question.correctPrescriptionAnswer }}</p>
                </div>
              </div>

              <!-- 显示评语 -->
              <div class="feedback">
                <p class="teacher-comment"><strong>教师评语：</strong>{{ question.myTeacherComment }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧导航栏（折叠部分） -->
        <aside class="collpase-right" :class="{'collpase-open': showSidebar, 'collpase-closed': !showSidebar}">
          <div class="sidebar-content">
            <div>答题卡</div>
            <div class="question-nav">
              <button
                v-for="(_, index) in questions"
                :key="index"
                :class="['nav-button']"
                @click="scrollToQuestion(index)"
              >
                {{ index + 1 }}
              </button>
            </div>
          </div>
        </aside>

        <!-- 始终显示的按钮 -->
        <button class="toggle-sidebar" @click="toggleSidebar">
          答题卡
        </button>
      </div>
    </el-main>
  </el-container>
</template>

<script>
import { getExamResult } from "@/api/studentUser";

export default {
  data() {
    return {
      examid: null,
      examname: "",
      totalScore: 0,
      questions: [],
      showSidebar: false,  // 控制答题卡的显示和隐藏
    };
  },
  async mounted() {
    this.examid = this.$route.query.examid;
    await this.fetchExamData();
  },
  methods: {
    closeWindow() {
      this.$router.push("/student_exam_manage");
    },
    async fetchExamData() {
      try {
        const response = await getExamResult(this.$store.state.userId, this.examid);
        if (response.data.code === 1) {
          this.examname = response.data.data.examName;
          this.totalScore = response.data.data.totalScore;
          this.questions = response.data.data.resultList;
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("Failed to fetch exam data:", error);
      }
    },
    scrollToQuestion(index) {
      const questionElement = this.$refs[`question-${index}`][0];
      if (questionElement) {
        questionElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    },
    toggleSidebar() {
      this.showSidebar = !this.showSidebar;  // 切换答题卡的显示状态
    },
  }
};
</script>

<style scoped>
/* 禁止最外层的滚动条 */
html, body {
  overflow: hidden;  /* 禁用整个页面的滚动条 */
  margin: 0;
  padding: 0;
  height: 100%;
}
.divider-line {
  width: 95%;
  border: none;
  border-top: 2px solid #ccc;
  margin-top: 5px;
}
/* 页面整体布局 */
.exam-container {
  display: flex;
  justify-content: space-between;
  padding: 20px;
  position: relative;
  width: 100%;
  height: 100%;
  transition: width 0.3s ease;  /* 给容器宽度添加平滑过渡 */
}

/* 当答题卡展开时，exam-container 宽度减少 */
.exam-container.sidebar-open {
  width: calc(100% - 300px);  /* 假设右侧导航栏的宽度为 250px，减去该宽度 */
}
/* 退出按钮样式 */
.exit-btn-container {
  background-color: #e0c6b4;
  color: white;
  font-size: 18px;
  border: 1px ;
  padding: 12px;
  cursor: pointer;
  position: fixed;
  top: 15px;
  right: 110px;
  z-index: 20;
  border-radius: 8%;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.2s ease;
}

.exit-btn-container:hover, 
.el-button--primary:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 8px rgba(0, 0, 0, 0.2);
}
/* 左侧题目列表 */
.questions-container {
  flex: 1;
  overflow-y: auto;
  height: 85%;
  padding: 20px;
  border-radius: 8px;
  background-color: #f8f9fa;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.question-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.question-stem {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 15px;
}

/* 标题和总分 */
.header {
  text-align: center;
  font-size: 24px;
  margin-top: 5px;
  color: #862828;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.total-score {
  font-size: 22px;
  color: #862828;
  text-align: center;
}

/* 顶部标题 */
.header-title {
  flex: 1;
  text-align: center;
}

.answer-row {
  display: flex;
  justify-content: space-between;
}

.header-logo {
  position: absolute;
  left: 15px;
  width: 8%;
  height: auto;
}

/* 右侧折叠导航栏 */
.collpase-right {
  position: fixed;
  right: 0;
  top:50px;
  width: 250px;
  height: 80vh;
  padding: 20px;
  text-align: center;
  background-color: #f8f9fa;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border-radius: 15px;
  overflow-y: auto;
  transition: transform 0.3s ease, box-shadow 0.2s ease;
}

.collpase-open {
  transform: translateX(0);
}

.collpase-closed {
  transform: translateX(100%);
}

.sidebar-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-nav {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 20px;
}

.nav-button {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: #e0c6b480;
  color: white;
  font-size: 18px;
  border: 1px solid #fff;
  cursor: pointer;
  transition: background-color 0.3s, transform 0.2s;
}

.nav-button:hover {
  background-color: #e0c6b4;
  transform: scale(1.1);
}

.toggle-sidebar {
  background-color: #e0c6b4;
  color: white;
  font-size: 18px;
  border: 1px ;
  padding: 12px;
  cursor: pointer;
  position: fixed;
  top: 15px;
  right: 20px;
  z-index: 20;
  border-radius: 8%;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.2s ease;
}

.toggle-sidebar:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 8px rgba(0, 0, 0, 0.2);
}


.answer-container {
  margin-top: 10px;
  gap: 50px;
}

.my-answer,
.correct-answer {
  flex: 1;
  padding: 10px;
  margin-right: 10px;
  background-color: #debba21c;
  border-radius: 8px;
}

.teacher-comment {
  margin-top: 20px;
  font-size: 16px;
  color: #555;
}
</style>
