<template>  
  <el-main>  
    <el-container>   
      <div class="exam-container">  
        <!-- 搜索框和题库下拉框放在同一行 -->  
        <div class="search-container">  
          <!-- 搜索框 -->  
          <el-input  
            v-model="inputSearchQuery"  
            placeholder="搜索题目..."  
            clearable  
          >  
          </el-input>  
          <el-button type="primary" style="margin-left: 10px;" @click="handleSearch">查询</el-button>

          <!-- 题库下拉框 -->  
          <el-select  
            v-model="selectedSubjectId"  
            placeholder="选择题库"  
            clearable  
            @change="filterQuestions"  
            style="width: 100%; margin-left: 20px;"  
          >  
            <el-option  
              v-for="subject in subjects"  
              :key="subject.questionTypeId"  
              :label="subject.questionTypeName"  
              :value="subject.questionTypeId"  
            ></el-option>  
          </el-select>  
        </div>  
  
        <!-- 左侧题目列表 -->  
        <div class="questions-container">  
          <div v-for="(question, index) in filteredQuestions" :key="index" :ref="'question-' + index" class="question-card">  
            <!-- 题目区域 -->  
            <h3>错题 {{ index + 1 }} （满分：{{ question.rightDiagnosisScore + question.rightPrescriptionScore }} 分）</h3>  
            <div class="question-stem">  
              <p>{{ question.stem }}</p>  
            </div>  
  
            <!-- 答案区域 -->  
            <div class="answer-container">  
              <div class="answer-row">  
                <!-- 左侧“你的答案” -->  
                <div class="answer-section your-answer-box">  
                  <p>你的答案 (得分：{{ question.diagnosisScore + question.prescriptionScore }}):</p>  
                  <p><strong>病症(得分：{{ question.diagnosisScore }}):</strong> {{ question.diagnosisAnswer }}</p>  
                  <p><strong>药方(得分：{{ question.prescriptionScore }}):</strong> {{ question.prescriptionAnswer }}</p>  
                </div>  
  
                <!-- 右侧“正确答案” -->  
                <div class="answer-section correct-answer-box" style="margin-left: 150px;">  
                  <p style="color: rgb(191 121 79)">正确答案(满分：{{ question.rightDiagnosisScore + question.rightPrescriptionScore }}):</p>  
                  <p style="color: rgb(191 121 79)"><strong>病症(满分：{{ question.rightDiagnosisScore }}):</strong> {{ question.rightDiagnosisAnswer }}</p>  
                  <p style="color: rgb(191 121 79)"><strong>药方(满分：{{ question.rightPrescriptionScore }}):</strong> {{ question.rightPrescriptionAnswer }}</p>  
                </div>  
              </div>  
            </div>  
          </div>  
        </div>  
      </div>  
    </el-container>  
  </el-main>  
</template>  
  
<script>  
import { getWrongSet, getQuestionBank } from "@/api/studentUser";  
export default {  
  data() {  
    return {  
      questions: [], // 原始题目列表  
      filteredQuestions: [], // 筛选后的题目列表  
      subjects: [], // 题库列表  
      selectedSubjectId: null, // 当前选择的题库  
      inputSearchQuery: "",
      searchQuery: "", // 搜索关键词  
    };  
  },  
  mounted() {  
    this.fetchExamData();  
    this.fetchSubjects(); 
  },  
  methods: {  
    handleSearch() {
      this.searchQuery = this.inputSearchQuery.trim();
      this.filterQuestions();
    },
    async fetchSubjects() {  
      try {  
        const response = await getQuestionBank(this.$store.state.userId);  
        if(response.data.code === 1) {  
          console.log(response.data);
          this.subjects = response.data.data.map(subject => subject.message);  
        } else {  
          this.$message.error(response.data.msg);  
        }  
      } catch (error) {  
        console.error("Failed to fetch subjects:", error);  
      }  
    },  
    // 获取错题集数据  
    async fetchExamData() {  
      try {  
        const response = await getWrongSet(this.$store.state.userId);  
        if (response.data.code === 1) {  
          this.questions = response.data.data;  
          this.filteredQuestions = this.questions; // 初始化筛选列表  
          if (this.filteredQuestions.length === 0) {  
            this.$message.warning("错题集是空的");  
          }
        } else {  
          this.$message.error(response.data.msg);  
        }  
      } catch (error) {  
        console.error("Failed to fetch exam data:", error);  
      }  
    },  
  
    // 搜索和筛选功能  
    filterQuestions() {  
      let filtered = this.questions;  
      
      // 搜索框过滤  
      if (this.searchQuery.trim() !== "") {  
        const query = this.searchQuery.toLowerCase();  
        filtered = filtered.filter(question => {  
          return (  
            (question.stem && question.stem.toLowerCase().includes(query)) ||  
            (question.diagnosisAnswer && question.diagnosisAnswer.toLowerCase().includes(query)) ||  
            (question.prescriptionAnswer && question.prescriptionAnswer.toLowerCase().includes(query))  
          );  
        });  
      }  
      
      // 根据题库筛选  
      if (this.selectedSubjectId) {  
        filtered = filtered.filter(question => question.questionTypeId === this.selectedSubjectId);  
      }  
      
      this.filteredQuestions = filtered;  
      if (this.filteredQuestions.length === 0) {  
        if (this.searchQuery.trim() !== "") {  
          this.$message.warning("没有找到匹配的题目");  
        } else if (this.selectedSubjectId) {  
          this.$message.warning("没有保存该试题库题目");  
        }
      }
    },  
  },  
  watch: {  
    inputSearchQuery(newQuery) {  
      if(newQuery === ''){
        this.searchQuery = '';
        this.filterQuestions();
      }
      
    },  
  },
};  
</script>  
  
<style scoped>  
.search-container {  
  display: flex;
  width: 50%;  
  margin: 1%; 
  position: relative; 
  border-radius: 8px;  
}  
  
.answer-row {  
  display: flex;  
  gap: 20px; /* 控制左右两边间距 */  
}  
  
.answer-section {  
  flex: 1; /* 让左右两部分均匀分布 */  
}  
  
.exam-container {  
  display: flex;  
  flex-direction: column;  
  margin-left: 10px;  
  width: 100%;  
  overflow-x: hidden;
}  
  
.questions-container {  
  flex: 1;  
  overflow-y: auto;  
  height: 85vh;  
  padding: 10px;  
  overflow-x: hidden;
}  
  
.question-card {  
  border: 1px solid #ddd;  
  padding: 30px;  
  margin-bottom: 20px;  
  border-radius: 8px;  
  width: 95%;  
}  
  
/* 单独的题目区域边框和背景 */  
.question-stem {  
  border: 1px solid #f2e0c4; /* 浅棕色边框 */  
  background-color: #fff7e6; /* 浅黄色背景 */  
  padding: 15px;  
  border-radius: 8px;  
  margin-bottom: 10px;  
}  
  
/* 每个答案的文字样式 */  
.answer-section p {  
  margin: 5px 0;  
  line-height: 1.5;  
}  
</style>
