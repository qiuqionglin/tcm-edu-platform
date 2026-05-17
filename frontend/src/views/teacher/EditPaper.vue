<template>
  <el-main>
    <!-- 筛选和新增按钮 -->
      <div class="header">
        <h3>{{ this.isEditing ? '编辑试卷' : '创建试卷' }}</h3>
        <div class="buttons">
          <el-button size="mini" @click="$router.go(-1)" style="height: 32px">取 消</el-button>
          <el-button size="mini" type="primary" @click="confirmAction" style="height: 32px">确 定</el-button>
        </div>
      </div>

      <el-form :model="currentPaper" :rules="rules" ref="paperForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="试卷名称" prop="paperName">
              <el-input v-model="currentPaper.paperName" placeholder="请输入试卷名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="题库分类">
              <el-select v-model="filterCategory" placeholder="请选择题库类别" @change="handleQuery" style="width: 240px">
                <el-option label="全部" value=""></el-option>
                <el-option
                    v-for="(questionType, index) in questionTypeList"
                    :key="index"
                    :label="questionType.questionTypeName"
                    :value="questionType.questionTypeName"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="搜索题目">
              <el-input v-model="searchQuery" placeholder="请输入题干关键词"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-button @click="handleQuery" style="width: 80px; margin-right: 200px">查询</el-button>
          </el-col>
        </el-row>
    </el-form>

    <div class="questionList">
      <span style="font-size: 12px">共 {{ total }} 条数据</span>
      <el-table :data="filteredQuestions" style="width: 100%">
        <el-table-column prop="isChosen" width="72">
          <template slot-scope="scope">
            <div :style="{ backgroundColor: scope.row.isChosen === '1' ? 'orange' : '',
                            color: 'white',
                            width: '48px',
                            textAlign: 'center',
                            borderRadius: '4px',
                            fontSize: '12px'}">
              {{ scope.row.isChosen === '1' ? '已选' : '' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="stem" label="题目内容" width="320"></el-table-column>
        <el-table-column prop="diagnosisAnswer" label="诊断" width="240"></el-table-column>
        <el-table-column prop="prescriptionAnswer" label="药方" width="240"></el-table-column>
        <el-table-column prop="category" label="题目类别" width="200"></el-table-column>
        <el-table-column prop="score" label="分值" width="80"></el-table-column>
        <el-table-column label="操作" width="160">
          <template slot-scope="scope">
            <el-button size="mini" :type="scope.row.isChosen === '0' ? 'success' : 'primary'" @click="toggleQuestion(scope.$index, scope.row)">
              {{ scope.row.isChosen === '0' ? '选择该题' : '取消选择' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-main>
</template>

<script>
import {createPaper, getQuestionTypeList} from "@/api/teacherUser";
import { getQuestions } from "@/api/teacherUser";
import { getSpecificPaper } from "@/api/teacherUser";
import { updatePaper } from "@/api/teacherUser";

export default {
  data() {
    return {
      userId: this.$store.getters.getUserId,
      isEditing: JSON.parse(this.$route.query.isEditing),
      questions: [],  // 题目列表
      questionTypeList: [],
      currentPaper: {
        paperId: null,
        paperName: '',
        totalScore: null,
        selectedQuestions: [],
      },
      filterCategory: '',
      latestModifyId: null,
      searchQuery: '',  // 搜索关键词
      filteredQuestions: [],
      rules: { // 验证规则
        paperName: [
          { required: true, message: '请输入试卷名称', trigger: 'blur' }
        ]
      }
    };
  },

  computed: {
    /* 计算数据条数 */
    total() {
      return this.searchQuery || this.filterCategory ? this.filteredQuestions.length : this.questions.length;
    }
  },

  methods: {
    initPaper() {
      if(this.isEditing) {
        const paperId = parseInt(this.$route.query.paperId);
        console.log('paperId: ', paperId)
        getSpecificPaper(paperId).then(res => {
          if (res.data.code === 1) {
            this.$message({
              type: 'success',
              message: '试卷获取成功'
            });
            console.log('res.data.data: ', res.data.data)
            this.currentPaper.paperId = paperId;
            this.currentPaper.paperName = res.data.data[0].paperName;
            this.currentPaper.selectedQuestions = res.data.data[0].questionBanks;
            this.getQuestions();
          } else {
            this.$message({
              type: 'error',
              message: '试卷获取失败'
            });
            console.log(res)
          }
        }).catch((error) => {
          console.log(error);
          this.$message({
            type: 'error',
            message: '出错了: ' + error.message
          });
        });
      } else {
        this.currentPaper = {
          paperId: null,
          paperName: '',
          totalScore: null,
          selectedQuestions: [],
        }
        this.getQuestions();
      }
    },

    /* 获取题目列表 */
    getQuestions() {
      try {
        getQuestions().then(res => {
          if (res.data.code === 1) {
            let index = 1;
            this.questions = res.data.data
                .filter(item => item.isEnabled !== 0)  // 仅展示启用的题目
                .map(item => ({
                  index: index++,
                  questionTypeId: item.id.questionTypeId,
                  questionId: item.id.questionId,
                  stem: item.stem,
                  diagnosisAnswer: item.diagnosisAnswer,
                  prescriptionAnswer: item.prescriptionAnswer,
                  diagnosisScore: item.diagnosisScore,
                  prescriptionScore: item.prescriptionScore,
                  category: item.questionTypeName,
                  score: item.score,
                  isChosen: '0'
                }));
            this.questions.forEach(item => {
              this.currentPaper.selectedQuestions.forEach(item2 => {
                if (item.questionId === item2.id.questionId && item.questionTypeId === item2.id.questionTypeId) {
                  item.isChosen = '1';
                }
              });
            });
            this.filteredQuestions = this.questions;
            console.log('selected:', this.currentPaper.selectedQuestions);
            console.log('questions:', this.questions);
          }
        })

        getQuestionTypeList().then(res => {
          if (res.data.code === 1) {
            console.log("res", res);
            this.questionTypeList = res.data.data
                .filter(item => item.isEnabled !== 0)  // 仅展示启用的题目
                .map(item => ({
                  questionTypeId: item.questionTypeId,
                  questionTypeName: item.questionTypeName,
                }));
            console.log("this.questionTypeList", this.questionTypeList);
          }
        })
      } catch (error) {
        this.$message({
          type: 'error',
          message: '获取题库列表失败，请检查网络或联系管理员'
        });
      }
    },

    /* 搜索题目 */
    handleQuery() {
      let filtered = this.questions;
      if (!this.filterCategory) {
        if (this.searchQuery) {
          this.filteredQuestions = filtered.filter(question => question.stem.toLowerCase().includes(this.searchQuery.toLowerCase()));
        } else {
          this.filteredQuestions = filtered;
        }
      } else {
        if (this.searchQuery) {
          this.filteredQuestions = filtered.filter(question => question.stem.toLowerCase().includes(this.searchQuery.toLowerCase()) && question.category === this.filterCategory);
        } else {
          this.filteredQuestions = filtered.filter(question => question.category === this.filterCategory);
        }
      }
    },

    /* 选择/取消选择题目 */
    async toggleQuestion(index, row) {
      if (row.isChosen === '1') {
        row.isChosen = '0';
        this.currentPaper.selectedQuestions = this.currentPaper.selectedQuestions.filter(item => (item.id.questionId !== row.questionId || item.id.questionTypeId !== row.questionTypeId));
      } else {
        row.isChosen = '1';
        this.currentPaper.selectedQuestions.push({
          id: {
            questionTypeId: row.questionTypeId,
            questionId: row.questionId,
          },
          score: row.score,
          stem: row.stem,
          diagnosisAnswer: row.diagnosisAnswer,
          prescriptionAnswer: row.prescriptionAnswer,
          diagnosisScore: row.diagnosisScore,
          prescriptionScore: row.prescriptionScore,
          category: row.questionTypeName,
        })
      }
      console.log('selected:', this.currentPaper.selectedQuestions);
    },

    /* 确认新增或编辑试卷 */
    confirmAction() {
      this.$refs['paperForm'].validate(valid => {
        if (valid) {
          const selectedQuestionsId = [];
          this.currentPaper.selectedQuestions.forEach(item => {
            selectedQuestionsId.push({
              questionTypeId: item.id.questionTypeId,
              questionId: item.id.questionId,
            });
          });

          const requestPaperQuestions = {
            paperId: this.currentPaper.paperId,
            paperName: this.currentPaper.paperName,
            totelScore: this.currentPaper.selectedQuestions.reduce((acc, cur) => acc + cur.score, 0),
            questions: selectedQuestionsId,
            questionBankList: this.currentPaper.selectedQuestions,
            creatorId: this.userId
          };
          console.log('requestPaperQuestions:', requestPaperQuestions);
          if(this.isEditing === true) {
            updatePaper(requestPaperQuestions).then(res => {
              if (res.data.code === 1) {
                this.$message({
                  type: 'success',
                  message: '试卷修改成功'
                });
                setTimeout(() => {
                  this.$router.go(-1);
                }, 2000);
              }
            }).catch((error) => {
              console.log(error);
              this.$message({
                type: 'error',
                message: '试卷修改失败，请检查网络或联系管理员'
              });
            });
          } else {
            createPaper(requestPaperQuestions).then(res => {
              if (res.data.code === 1) {
                this.$message({
                  type: 'success',
                  message: '试卷创建成功'
                });
                const url = this.$router.resolve({
                  name: 'paper_manage',
                }).href;
                window.open(url, '_self');
              }
            }).catch((error) => {
              console.log(error);
              this.$message({
                type: 'error',
                message: '试卷创建失败，请检查网络或联系管理员'
              });
            });
          }
        } else {
          this.$message({
            type: 'error',
            message: '请输入试卷名称'
          });
        }
      });

    },
  },

  created() {
    this.initPaper();
  }
};
</script>

<style scoped>
.questionList {
  padding: 0 20px 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 0 20px 20px;
}
</style>
