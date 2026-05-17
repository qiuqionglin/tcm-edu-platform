<template>
  <el-container>
    <el-main style="padding: 0;">
      <div class="detailsHeader">
        <div class="details">
          <span style="font-size: 24px; font-family: 'SimSun', serif; font-weight: bolder;">{{ examName }}</span>
          <span style="font-size: 16px; font-family: 'SimSun', serif; font-weight: normal; margin-left: 100px;">
          姓名: {{ studentName }}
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
            <h3>题目 {{ index + 1 }} （总分：{{ question.correctDiagnosisScore + question.correctPrescriptionScore }} 分）</h3>
            <div class="question-stem">
              <p>{{ question.questionStem }}</p>
            </div>

            <!-- 答案区域 -->
            <div class="answer-container">
              <div class="answer-row">
                <div class="my-answer">
                  <p>学生答案:</p>
                  <p><strong>病症(得分：{{ question.myDiagnosisScore }})：</strong> {{ question.myDiagnosis }}</p>
                  <p><strong>药方(得分：{{ question.myPrescriptionScore }})：</strong> {{ question.myPrescriptionAnswer }}</p>
                  <el-button @click="modifyScores(question)">修改评分</el-button>
                </div>

                <div class="correct-answer">
                  <p>正确答案：</p>
                  <p><strong>病症(满分：{{ question.correctDiagnosisScore }})：</strong> {{ question.correctDiagnosisAnswer }}</p>
                  <p><strong>药方(满分：{{ question.correctPrescriptionScore }})：</strong> {{ question.correctPrescriptionAnswer }}</p>
                </div>
              </div>
            </div>

            <div style="margin: 20px 0 10px">教师评语: </div>
            <div style="display: flex; margin-top: 4px">
              <el-input
                  v-model="question.myTeacherComment"
                  placeholder="请输入教师评语"
                  ref="teacherCommentInput"
              >
              </el-input>
              <el-button type="warning" style="margin-left: 12px" @click="saveComment(index)">保存评语</el-button>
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

      <!-- 新增/编辑试卷弹窗 -->
      <el-dialog title="修改得分" :visible.sync="dialogVisible" width="75%" style="font-weight: 700">
        <el-form :model="currentQuestion" label-width="100px">
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="试题题干: ">
                <h2 style="margin: 0">{{ currentQuestion.stem }}</h2>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="病症: ">
                <h3 style="margin: 0">{{ currentQuestion.diagnosisAnswer }}</h3>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="原得分">
                <el-input disabled v-model.number="currentQuestion.diagnosisScore" type="number" placeholder="请输入病症分数"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="修改得分">
                <el-input v-model.number="currentQuestion.newDiagnosisScore" type="number" placeholder="请输入病症分数"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="药方: ">
                <h3 style="margin: 0">{{ currentQuestion.prescriptionAnswer }}</h3>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="原得分">
                <el-input disabled v-model.number="currentQuestion.prescriptionScore" type="number" placeholder="请输入药方分数"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="修改得分">
                <el-input v-model.number="currentQuestion.newPrescriptionScore" type="number" placeholder="请输入药方分数"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible=false">取 消</el-button>
        <el-button type="warning" @click="confirmAction">确 定</el-button>
      </span>
      </el-dialog>

    </el-main>
  </el-container>
</template>

<script>
import {changeScores, getExamInfo, saveComment} from "@/api/teacherUser";
import { getStudentsDetails } from "@/api/teacherUser";

export default {
  data() {
    return {
      userId: this.$store.getters.getUserId,
      examId: parseInt(this.$route.query.examId),
      studentId: this.$route.query.studentId,
      studentName: this.$route.query.studentName,
      examName: '',
      paperId: null,
      totalScore: 0,
      questions: [],
      currentQuestion: {
        questionId: null,
        questionTypeId: null,
        stem: '',
        diagnosisAnswer: '',
        prescriptionAnswer: '',
        diagnosisScore: 0,
        prescriptionScore: 0,
        newDiagnosisScore: 0,
        newPrescriptionScore: 0,
        correctDiagnosisScore: 0,
        correctPrescriptionScore: 0,
      },
      showSidebar: false,
      dialogVisible: false
    };
  },

  methods: {
    /* 获取详细信息 */
    async getDetails() {
      /* 获取考试详情 */
      getExamInfo(this.examId, this.userId).then(res => {
        if (res.data.code === 1) {
          this.examName = res.data.data.examName;
          this.paperId = res.data.data.paperId;
        } else {
          this.$message({
            type: 'error',
            message: '获取考试详情失败'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取考试详情失败，请刷新重试或联系管理员'
        });
      });

      /* 获取学生试题详情 */
      getStudentsDetails(this.studentId, this.examId).then(res => {
        if (res.data.code === 1) {
          console.log('student details:', res);
          let index = 1;
          this.questions = res.data.data.map(item => ({
            index: index++,
            questionId: item.questionId,
            questionTypeId: item.questionTypeId,
            questionStem: item.questionStem,
            myDiagnosis: item.myDiagnosis,
            myDiagnosisScore: item.myDiagnosisScore,
            myPrescriptionAnswer: item.myPrescriptionAnswer,
            myPrescriptionScore: item.myPrescriptionScore,
            correctDiagnosisAnswer: item.correctDiagnosisAnswer,
            correctDiagnosisScore: item.correctDiagnosisScore,
            correctPrescriptionAnswer: item.correctPrescriptionAnswer,
            correctPrescriptionScore: item.correctPrescriptionScore,
            myTeacherComment: item.myTeacherComment,
          }))
          this.questions.forEach(item => {
            this.totalScore = this.totalScore + item.myDiagnosisScore + item.myPrescriptionScore;
          })
        } else {
          this.$message({
            type: 'warning',
            message: '该学生未完成考试'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取试题详情失败，请检查网络或联系管理员'
        });
      });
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

    /* 修改评分 */
    modifyScores(question) {
      this.dialogVisible = true;
      console.log(question);
      this.currentQuestion = {
        questionId: question.questionId,
        questionTypeId: question.questionTypeId,
        stem: question.questionStem,
        diagnosisAnswer: question.myDiagnosis,
        prescriptionAnswer: question.myPrescriptionAnswer,
        diagnosisScore: question.myDiagnosisScore,
        prescriptionScore: question.myPrescriptionScore,
        newDiagnosisScore: question.myDiagnosisScore,
        newPrescriptionScore: question.myPrescriptionScore,
        correctDiagnosisScore: question.correctDiagnosisScore,
        correctPrescriptionScore: question.correctPrescriptionScore,
      };
    },

    confirmAction() {
      if (this.currentQuestion.diagnosisScore > this.currentQuestion.correctDiagnosisScore
          || this.currentQuestion.prescriptionScore > this.currentQuestion.correctPrescriptionScore) {
        this.$message({
          type: 'error',
          message: '新分数不能超过正确分数'
        });
      } else if (this.currentQuestion.diagnosisScore < 0 || this.currentQuestion.prescriptionScore < 0) {
        this.$message({
          type: 'error',
          message: '分数不能小于0'
        });
      } else {
        const requestChangeScore = {
          examId: this.examId,
          studentId: this.studentId,
          questionId: this.currentQuestion.questionId,
          questionTypeId: this.currentQuestion.questionTypeId,
          diagnosisScore: this.currentQuestion.newDiagnosisScore,
          prescriptionScore: this.currentQuestion.newPrescriptionScore,
        }
        changeScores(requestChangeScore).then(res => {
          if (res.data.code === 1) {
            this.dialogVisible = false;
            this.$message({
              type: 'success',
              message: '修改成功'
            });
            this.currentQuestion = {
              questionId: null,
              questionTypeId: null,
              stem: '',
              diagnosisAnswer: '',
              prescriptionAnswer: '',
              diagnosisScore: 0,
              prescriptionScore: 0,
              newDiagnosisScore: 0,
              newPrescriptionScore: 0,
              correctDiagnosisScore: 0,
              correctPrescriptionScore: 0,
            };
            setTimeout(() => {
              this.$router.go(0);
            }, 1000);
          } else {
            this.$message({
              type: 'error',
              message: '修改失败'
            });
          }
        })
      }
    },

    /* 保存评语 */
    saveComment(index) {
      const requestComment = {
        examId: this.examId,
        studentId: this.studentId,
        questionId: this.questions[index].questionId,
        questionTypeId: this.questions[index].questionTypeId,
        comment: this.questions[index].myTeacherComment
      }
      console.log(requestComment);
      saveComment(requestComment).then(res => {
        if (res.data.code === 1) {
          this.$message({
            type: 'success',
            message: '保存评语成功'
          });
        } else {
          this.$message({
            type: 'error',
            message: '保存评语失败，请检查网络或联系管理员'
          });
        }
      })
    },

    closeWindow() {
      window.close();
    }
  },

  created() {
    this.getDetails();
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
}

.answer-row {
  display: flex;
  justify-content: space-between;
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

::v-deep .el-input__inner:focus,
::v-deep .el-input__inner:hover {
  border-color: #e6a23c;
}

::v-deep .el-button--default:hover,
::v-deep .el-button--default:active,
::v-deep .el-button--default:focus {
  border-color: #e6a23c;
  background-color: #e6a23c;
  color: #FFFFFF;
}
</style>
