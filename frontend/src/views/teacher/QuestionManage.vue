<template>
  <el-main>
    <div class="questionList">
      <!-- 筛选和新增按钮 -->
      <div class="header">
      <div class="search">
        <el-select v-model="filterCategory" placeholder="请选择题库类别" @change="handleFilter" style="width: 240px">
          <el-option label="全部" value=""></el-option>
          <el-option
              v-for="(questionType, index) in questionTypeList"
              :key="index"
              :label="questionType.questionTypeName"
              :value="questionType.questionTypeName"
          ></el-option>
        </el-select>
        <el-input v-model="searchQuery" placeholder="请输入题干关键字" style="width: 300px;"></el-input>
        <el-button @click="handleFilter" style="width: 80px;">查询</el-button>
      </div>
      <el-button type="warning" icon="el-icon-plus" @click="addNewQuestion">新增</el-button>
    </div>

    <!-- 试题列表 -->
    <el-table :data="filteredQuestions" style="width: 100%">
      <el-table-column prop="index" label="试题编号" width="80"></el-table-column>
      <el-table-column prop="stem" label="试题题干" width="220"></el-table-column>
      <el-table-column prop="diagnosisAnswer" label="病症" width="150"></el-table-column>
      <el-table-column prop="prescriptionAnswer" label="药方" width="150"></el-table-column>
      <el-table-column label="题库类别" width="150">
        <template slot="header" slot-scope="{}">
          <el-select v-model="filterCategory" class="second-select" @change="handleFilter" style="width: 100%;">
            <el-option label="题库类别" value=""></el-option>
            <el-option
                v-for="(questionType, index) in questionTypeList"
                :key="index"
                :label="questionType.questionTypeName"
                :value="questionType.questionTypeName"
            ></el-option>
          </el-select>
        </template>
        <template slot-scope="scope">
          {{ scope.row.category }}
        </template>
      </el-table-column>

      <el-table-column prop="score" label="分值" width="60"></el-table-column>
      <el-table-column prop="isEnabled" label="状态" width="80">
        <template slot-scope="scope">
          <div :style="{ backgroundColor: scope.row.isEnabled === '0' ? 'grey' : 'green',
                          color: 'white',
                          width: '48px',
                          textAlign: 'center',
                          borderRadius: '4px',
                          fontSize: '12px'}">
            {{ scope.row.isEnabled === '0' ? '已停用' : '已启用' }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template slot-scope="scope">
          <el-button size="mini" @click="editQuestion(scope.$index, scope.row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="deleteQuestion(scope.$index, scope.row)">删除</el-button>
          <el-button size="mini" :type="scope.row.isEnabled === '0' ? 'success' : 'primary'" @click="toggleQuestion(scope.$index, scope.row)">
            {{ scope.row.isEnabled === '0' ? '启用' : '停用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>


      <!-- 数据条数和分页 -->
      <div class="footer">
        <span style="font-size: 12px">共 {{ total }} 条数据</span>
        <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="pageSize"
            @current-change="handlePageChange"
        ></el-pagination>
      </div>
    </div>

    <!-- 新增/编辑试卷弹窗 -->
    <el-dialog :title="isEditing ? '编辑试题' : '新增试题'" :visible.sync="showDialog" width="75%" style="font-weight: 700">
      <el-form :model="currentQuestion" :rules="rules" ref="questionForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="试题类别">
              <el-select v-model="currentQuestion.category" :disabled="isEditing" placeholder="请选择试题类别（必选）">
                <el-option
                    v-for="(questionType, index) in questionTypeList"
                    :key="index"
                    :label="questionType.questionTypeName"
                    :value="questionType.questionTypeName"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="总分" prop="score">
              <el-input v-model.number="currentQuestion.score" type="number" placeholder="请输入总分"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item label="是否启用">
              <el-switch
                  v-model="currentQuestion.isEnabled"
                  active-value="1"
                  inactive-value="0">
              </el-switch>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="试题题干" prop="stem">
              <el-input v-model="currentQuestion.stem" type="textarea"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="病症答案" prop="diagnosisAnswer">
              <el-input v-model="currentQuestion.diagnosisAnswer"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="病症分数" prop="diagnosisScore">
              <el-input v-model.number="currentQuestion.diagnosisScore" type="number" placeholder="请输入诊断分数"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="药方答案" prop="prescriptionAnswer">
              <el-input v-model="currentQuestion.prescriptionAnswer"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="药方分数" prop="prescriptionScore">
              <el-input v-model.number="currentQuestion.prescriptionScore" type="number" placeholder="请输入处方分数"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="showDialog=false">取 消</el-button>
        <el-button type="primary" @click="confirmAction">确 定</el-button>
      </span>
    </el-dialog>
  </el-main>
</template>

<script>
import {getQuestions, getQuestionTypeList} from "@/api/teacherUser";
import { createQuestions } from "@/api/teacherUser";
import { changeQuestion } from "@/api/teacherUser";
import { deleteQuestion } from "@/api/teacherUser";
import { changeState } from "@/api/teacherUser";

export default {
  data() {
    return {
      questions: [],  // 试题列表
      questionTypeList: [],
      currentQuestion: {
        index: null,
        questionTypeId: null,
        questionId: null,
        stem: '',
        diagnosisAnswer: '',
        diagnosisScore: null,
        prescriptionAnswer: '',
        prescriptionScore: null,
        category: '',
        score: null,
        isEnabled: '0',
      },
      filterCategory: '',
      currentPage: 1,
      pageSize: 5,
      showDialog: false,
      isEditing: false,
      editIndex: null,
      searchQuery: '',
      filteredQuestions: [],
      total: null,
      rules: { // 验证规则
        stem: [
          { required: true, message: '请输入题干', trigger: 'blur' }
        ],
        score: [
          { required: true, message: '请输入总分', trigger: 'blur' },
          { validator: this.validateScore, trigger: ['blur', 'change'] }
        ],
        diagnosisAnswer: [
          { required: true, message: '请输入病症答案', trigger: 'blur' },
        ],
        diagnosisScore: [
          { required: true, message: '请输入病症分数', trigger: 'blur' },
          { validator: this.validateScore, trigger: ['blur', 'change'] }
        ],
        prescriptionAnswer: [
          { required: true, message: '请输入药方答案', trigger: 'blur' },
        ],
        prescriptionScore: [
          { required: true, message: '请输入药方分数', trigger: 'blur' },
          { validator: this.validateScore, trigger: ['blur', 'change'] }
        ],
      }
    };
  },

  // computed: {
  //   /* 计算数据条数 */
  //   total() {
  //     let filtered = this.questions;
  //     if (!this.filterCategory) {
  //       if (this.searchQuery) {
  //         filtered = filtered
  //             .filter(question => question.stem.toLowerCase().includes(this.searchQuery.toLowerCase()));
  //       }
  //     } else {
  //       if (this.searchQuery) {
  //         filtered = filtered
  //             .filter(question => question.stem.toLowerCase().includes(this.searchQuery.toLowerCase()) && question.category === this.filterCategory);
  //       } else {
  //         filtered = filtered
  //             .filter(question => question.category === this.filterCategory);
  //       }
  //     }
  //     return filtered.length;
  //   }
  // },

  methods: {
    /* 获取库内试题列表 */
    async getAllQuestions() {
      getQuestions().then(res => {
        let index = 1;
        if (res.data.code === 1) {
          console.log("res", res);
          this.questions = res.data.data.map(item => ({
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
            isEnabled: item.isEnabled.toString()
          }));
          console.log("this.question", this.questions);
          this.filteredQuestions = this.questions.slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize);
          this.total = this.questions.length;
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取问题列表失败，请检查网络或联系管理员'
        });
      });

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
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取题库列表失败，请检查网络或联系管理员'
        });
      });
    },

    validateScore(rule, value, callback) {
      const score = this.currentQuestion.score;
      const diagnosisScore = this.currentQuestion.diagnosisScore;
      const prescriptionScore = this.currentQuestion.prescriptionScore;
      if (score === null || diagnosisScore === null || prescriptionScore === null) {
        callback();
      } else if (score * diagnosisScore * prescriptionScore === 0) {
        callback(new Error('分数不能为0'));
      } else if (score !== diagnosisScore + prescriptionScore) {
        callback(new Error('分数与总分不等'));
      } else {
        callback();
      }
    },

    /* 新增题目 */
    addNewQuestion() {
      this.isEditing = false;
      this.currentQuestion = {
        index: null,
        questionTypeId: null,
        questionId: null,
        stem: '',
        diagnosisAnswer: '',
        diagnosisScore: null,
        prescriptionAnswer: '',
        prescriptionScore: null,
        category: '',
        score: null,
        isEnabled: '0',
      };
      this.showDialog = true;
    },

    /* 编辑题目 */
    editQuestion(index, row) {
      this.isEditing = true;
      this.editIndex = index;
      this.currentQuestion = { ...row };
      this.showDialog = true;
    },

    /* 弹窗确认事件 */
    async confirmAction() {
      this.$refs['questionForm'].validate(valid => {
        if (valid) {
          if (this.currentQuestion.category === '') {
            this.$message({
              type: 'warning',
              message: '请选择试题分类'
            });
            return;
          }
          // requestQuestionBank具有固定格式，用于提交给后端
          const requestQuestionBank = {
            oldQuestionTypeId: this.isEditing ? parseInt(this.currentQuestion.questionTypeId) : 0,
            oldQuestionId: this.isEditing ? parseInt(this.currentQuestion.questionId) : 0,
            questionTypeName: this.currentQuestion.category,
            stem: this.currentQuestion.stem,
            diagnosisAnswer: this.currentQuestion.diagnosisAnswer,
            prescriptionAnswer: this.currentQuestion.prescriptionAnswer,
            diagnosisScore: parseInt(this.currentQuestion.diagnosisScore),
            prescriptionScore: parseInt(this.currentQuestion.prescriptionScore),
            score: parseInt(this.currentQuestion.score),
            isEnabled: parseInt(this.currentQuestion.isEnabled)
          };

          if (this.isEditing) {
            changeQuestion(requestQuestionBank).then(response => {
              if (response.data.code === 1) {
                this.$message({
                  type: 'success',
                  message: '试题修改成功!'
                });
                // 关闭弹窗并刷新数据
                this.showDialog = false;
                this.currentQuestion = {
                  index: null,
                  questionTypeId: null,
                  questionId: null,
                  stem: '',
                  diagnosisAnswer: '',
                  diagnosisScore: null,
                  prescriptionAnswer: '',
                  prescriptionScore: null,
                  category: '',
                  score: null,
                  isEnabled: '0',
                };
                setTimeout(() => {
                  this.$router.go(0);
                }, 1000);
              } else {
                this.$message({
                  type: 'error',
                  message: '试题修改失败: ' + response.data.message
                });
              }
            }).catch(error => {
              this.$message({
                type: 'error',
                message: '请求失败: ' + error.message
              })
            })
          } else {
            // 调用后端接口创建新试题
            createQuestions(requestQuestionBank).then(response => {
              if (response.data.code === 1) {
                this.$message({
                  type: 'success',
                  message: '试题创建成功!'
                });
                // 关闭弹窗并刷新数据
                this.showDialog = false;
                this.currentQuestion = {
                  index: null,
                  questionTypeId: null,
                  questionId: null,
                  stem: '',
                  diagnosisAnswer: '',
                  diagnosisScore: null,
                  prescriptionAnswer: '',
                  prescriptionScore: null,
                  category: '',
                  score: null,
                  isEnabled: '0',
                };
                setTimeout(() => {
                  this.$router.go(0);
                }, 1000);
              } else {
                this.$message({
                  type: 'error',
                  message: '试题创建失败: ' + response.data.message
                });
              }
            }).catch(error => {
              this.$message({
                type: 'error',
                message: '请求失败: ' + error.message
              });
            });
          }
        } else {
          this.$message({
            type: 'error',
            message: '输入不合法，请检查'
          });
        }
      });
    },

    /* 删除题目 */
    async deleteQuestion(index, row) {
      this.$confirm('此操作将永久删除该试题, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 删除试题
        deleteQuestion(row.questionTypeId, row.questionId).then(response => {
          if (response.data.code === 1) {
            this.$message({
              type: 'success',
              message: '试题删除成功!'
            });
            this.$router.go(0);
          } else {
            this.$message({
              type: 'error',
              message: '试题删除失败: ' + response.data.message
            });
          }
        }).catch(() => {
         this.$message({
           type: 'error',
           message: '响应延迟，请等待刷新后重试......'
         })
          this.$router.go(0);
        })
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },

    /* 启用题目 */
    async toggleQuestion(index, row) {
      this.$confirm('是否确认启用/停用?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        changeState(row.questionTypeId, row.questionId).then(response => {
          if (response.data.code === 1) {
            if(row.isEnabled === '0') {
              this.$message({
                type: 'success',
                message: '试题启用成功!'
              });
              row.isEnabled = '1';
            }
            else {
              this.$message({
                type: 'success',
                message: '试题停用成功!'
              });
              row.isEnabled = '0';
            }
          } else {
            this.$message({
              type: 'error',
              message: '试题启用失败: ' + response.data.message
            });
          }
        }).catch(error => {
          this.$message({
            type: 'error',
            message: '请求失败: ' + error.message
          })
          console.log(this.currentQuestion)
        })
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消启用'
        });
      })
    },

    /* 处理分类筛选 */
    handleFilter() {
      this.currentPage = 1; // 先设置当前页为第一页
      this.handlePageChange(this.currentPage); // 再调用分页处理方法以更新过滤后的试题列表
    },

    /* 处理翻页 */
    handlePageChange(page) {
      this.currentPage = page;
      let filtered = this.questions;
      if (!this.filterCategory) {
        if (this.searchQuery) {
          this.filteredQuestions = filtered
              .filter(question => question.stem.toLowerCase().includes(this.searchQuery.toLowerCase()))
        } else {
          this.filteredQuestions = filtered
        }
      } else {
        if (this.searchQuery) {
          this.filteredQuestions = filtered
              .filter(question => question.stem.toLowerCase().includes(this.searchQuery.toLowerCase()) && question.category === this.filterCategory)
        } else {
          this.filteredQuestions = filtered
              .filter(question => question.category === this.filterCategory)
        }
      }
      this.total = this.filteredQuestions.length;
      this.filteredQuestions = this.filteredQuestions
          .slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize);
    }
  },

  created() {
    this.getAllQuestions();
  }
};
</script>

<style scoped>
.questionList {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.search {
  display: flex;
  width: 640px;
  justify-content: space-between;
}

.footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

::v-deep .el-pagination.is-background .el-pager li:not(.disabled).active {
  background-color: #E99D42;
  color: #fff;
}

::v-deep .el-pagination .el-pager li:not(.active):not(.disabled):hover {
  color: #E99D42;
}

/* 去掉el-select的边框 */
::v-deep .second-select .el-input__inner {
  border: none;
}
</style>
