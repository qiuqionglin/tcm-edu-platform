<template>
  <el-container>
    <el-main style="padding: 0;">
      <div class="detailsHeader">
        <div class="details">
          <span style="font-family: 'SimSun', serif; font-weight: bolder; margin: auto; font-size: 24px">
          {{ examName }}
        </span>
          <span style="font-size: 16px; font-family: 'SimSun', serif; font-weight: normal; margin-left: 100px;">
          考试时长: {{ lastingTime }}
        </span>
          <span style="font-size: 16px; font-family: 'SimSun', serif; font-weight: normal; margin-left: 100px;">
          总分:
          <span style="font-size: 24px; font-family: 'SimSun', serif; color: #862828; font-weight: bolder;">
            {{ totalScore }}
          </span>
        </span>
        </div>

        <el-button type="text" @click="closeWindow" style="align-self: center; color: #862828">退 出</el-button>
      </div>

      <!-- 控制 exam-container 宽度的动态类 -->
      <div :class="['exam-container', { 'sidebar-open': showSidebar }]">
        <!-- 左侧题目列表 -->
        <div class="questions-container">
          <div v-for="(question, index) in questions" :key="index" :ref="'question-' + index" class="question-card">
            <!-- 题目区域 -->
            <h3>题目 {{ index + 1 }} （总分：{{ question.diagnosisScore + question.prescriptionScore }} 分）</h3>
            <div class="question-stem">
              <p>{{ question.stem }}</p>
            </div>

            <!-- 答案区域 -->
            <div class="answer-container">
              <p>正确答案:</p>
              <p><strong>病症(满分：{{ question.diagnosisScore }})：</strong> {{ question.diagnosisAnswer }}</p>
              <p><strong>药方(满分：{{ question.prescriptionScore }})：</strong> {{ question.prescriptionAnswer }}</p>
            </div>
          </div>
        </div>

        <!-- 右侧导航栏（折叠部分） -->
        <aside class="collapse-right" :class="{'collapse-open': showSidebar, 'collapse-closed': !showSidebar}">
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
          <el-icon-d-arrow-left>答题卡</el-icon-d-arrow-left>
        </button>
      </div>
    </el-main>
  </el-container>
</template>


<script>
import {getExamInfo, getSpecificPaper} from "@/api/teacherUser";

export default {
  data() {
    return {
      examId: parseInt(this.$route.query.examId),
      examName: '',
      paperId: parseInt(this.$route.query.paperId),
      userId: this.$route.query.userId,
      paperName: '',
      lastingTime: '',
      totalScore: 0,
      questions: [],
      currentIndex: null, // 新增数据属性，记录当前选中的题目索引
      showSidebar: false,  // 控制答题卡的显示和隐藏
    };
  },

  methods: {
    /* 获取试卷 */
    async getPaper() {
      getSpecificPaper(this.paperId).then(res => {
        if (res.data.code === 1) {
          this.$message({
            type: 'success',
            message: '试卷获取成功'
          });
          console.log(res.data.data);
          getExamInfo(this.examId, this.userId).then(res => {
            if (res.data.code === 1) {
              this.examName = res.data.data.examName;
              this.lastingTime = this.calculateDuration(res.data.data.startTime, res.data.data.endTime);
            }
          }).catch((error) => {
            console.log(error);
          });
          this.paperName = res.data.data[0].paperName;
          this.questions = res.data.data[0].questionBanks;
          this.questions.forEach(item => {
            this.totalScore = this.totalScore + item.diagnosisScore + item.prescriptionScore;
          })
        } else {
          this.$message({
            type: 'error',
            message: '试卷获取失败'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取试卷失败: ' + error.message
        });
      });
    },

    /* 根据时间戳计算考试时间 */
    calculateDuration(startTime, endTime) {
      const start = new Date(startTime);
      const end = new Date(endTime);
      return (end.getTime() - start.getTime()) / 1000 / 60 + "分钟";
    },

    /* 滚动试题 */
    scrollToQuestion(index) {
      const questionElement = this.$refs[`question-${index}`][0];
      if (questionElement) {
        questionElement.scrollIntoView({
          behavior: 'smooth',
          block: 'start'
        });
      }
    },

    toggleSidebar() {
      this.showSidebar = !this.showSidebar;  // 切换答题卡的显示状态
    },

    closeWindow() {
      window.close();
    }
  },


  created() {
    this.getPaper();
  }
}
</script>

<style scoped>
.detailsHeader {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  padding: 0 20px;
  height: 72px;
  line-height: 72px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); /* 添加阴影 */
}

/* 当答题卡展开时，exam-container 宽度减少 */
.exam-container.sidebar-open {
  width: calc(100% - 300px);
}

/* 左侧题目列表 */
.questions-container {
  flex: 1;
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

/* 右侧折叠导航栏 */
.collapse-right {
  position: fixed;
  right: 0;
  top: 80px;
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

.collapse-open {
  transform: translateX(0);
}

.collapse-closed {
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
  right: 80px;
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
  flex: 1;
  padding: 10px 20px;
  margin-right: 10px;
  background-color: #debba21c;
  border-radius: 8px;
}
</style>



