<template>
  <el-container>
    <!-- 主内容区域 -->
    <el-main>
      <!-- 页头 -->
      <el-page-header @back="goBack">
        <template #content>
          <el-row>
            <el-col :span="24">
              <span class="bold-text">题库名称：{{ $route.query.name }}</span>
            </el-col>
          </el-row>
        </template>
      </el-page-header>

      <div class="search-and-filter" style="display: flex;">
        <!-- 搜索框 -->
        <div class="search-and-add" style="margin-top: 10px; display: flex; justify-content: flex-end;">
          <el-input v-model="inputSearchQuery" clearable placeholder="输入题目编号或内容搜索..."
                    style="width: 300px; margin-right: 10px;"></el-input>
          <el-button type="primary" style="margin-right: 20px;" @click="handleSearch">查询</el-button>
        </div>

        <!-- 筛选框 -->
        <div class="filter-box" style="margin-top: 10px; margin-right: 20px; display: flex; align-items: center;">
          <el-select v-model="filterStatus" clearable placeholder="请选择">
            <el-option label="全部" value="all"></el-option>
            <el-option label="已完成" value="completed"></el-option>
            <el-option label="未完成" value="uncompleted"></el-option>
          </el-select>     
        </div>
      </div>

      <!-- 题目列表 -->
      <div
          class="subject-item"
          v-for="(question, index) in questionList"
          :key="index"
          @click="navigateToSubject( question.questionId)"
      >
        <div class="question-content" >
          <div class="question-info-wrapper" style="display: flex;">
            <div>
              <div class="question-id">题目编号：{{ question.questionId }}</div>
                <div class="question-stem">题目内容: {{ question.stem }}</div>
            </div>
            <div class="question-status">
              <div v-if="question.prescriptionAns && question.diagnosisAns">
                <el-progress type="circle" :percentage="100" :width="40"></el-progress>                  
              </div>
              <div v-else-if="question.prescriptionAns || question.diagnosisAns">
                <el-progress type="circle" :percentage="50" :width="40"></el-progress>                  
              </div>
              <div v-else>
                <el-progress type="circle" :percentage="0" :width="40"></el-progress>
              </div>
            </div>
          </div>
          <hr class="question-divider"> <!-- 添加用于分隔的横线 -->
        </div>
      </div>
    </el-main>
  </el-container>
</template>

<script>
import { getQuestionBankInfo } from "@/api/studentUser";
export default {
  data() {
    return {
      questionBankId: 0,
      questionBankName: '',
      inputSearchQuery: '',
      searchQuery: '', // 搜索框的查询内容
      allQuestionList: [], // 显示题目列表
      questionList: [],
      filterStatus: 'all' // 初始值为 'all'
    };
  },
  methods: {
    navigateToSubject(questionId) {
      // const url = this.$router.resolve({
      //   name: "question_test_paper",
      //   query: { questionTypeId: this.$route.query.id, questionId: questionId }
      // }).href;
      //window.open(url, '_blank');
      this.$router.push({ name: 'question_test_paper', query: { questionTypeId: this.$route.query.id, questionId: questionId, name: this.$route.query.name } });
    },
    goBack() {
      this.$router.push({ name: 'question_test' });
    },
    async fetchQuestionList() {
      try {
        const response = await getQuestionBankInfo(this.$store.state.userId, this.questionBankId);
        if (response.data.code === 1) {
          this.allQuestionList = response.data.data;
          this.questionList = [...this.allQuestionList]; // 初始显示所有题目
          if (this.questionList.length === 0) {
            this.$message.warning('该题库没有题目');
          }
        } else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("Failed to fetch questions:", error);
      }
    },
    filterQuestions(query, status) {
      let filteredList = [...this.allQuestionList];
      console.log("query: "+query + " status:"+status);

      // 根据搜索内容进行筛选
      if (query) {
        filteredList = filteredList.filter(question => {
          const questionIdStr = question.questionId.toString();
          return question.stem.includes(query) || questionIdStr.includes(query);
        });
      }

      // 根据筛选状态进一步筛选
      if (status === 'completed') {
        filteredList = filteredList.filter(question => {
          return question.prescriptionAns && question.diagnosisAns;
        });
        console.log("Filtered List:", filteredList);
      } else if (status === 'uncompleted') {
        filteredList = filteredList.filter(question => {
          return !question.prescriptionAns || !question.diagnosisAns;
        });
        console.log("Filtered List:", filteredList);
      }
      
      this.questionList = filteredList;
      if (filteredList.length === 0) {
        if (query) {
          this.$message.warning('没有找到匹配的题目');
        } else if (status === 'completed') {
          this.$message.warning('未没有完成任何题目');
        } else if (status === 'uncompleted') {
          this.$message.warning('已完成所有题目');
        }
      }
    },
    handleSearch() {
      this.searchQuery = this.inputSearchQuery.trim();
    },
  },
  watch: {
    // 监听搜索框的变化
    searchQuery(newQuery) {
      this.filterQuestions(newQuery, this.filterStatus); // 执行筛选
    },
    // 监听筛选状态的变化
    filterStatus(newStatus) {
      this.filterQuestions(this.searchQuery, newStatus); // 执行筛选
    },
    inputSearchQuery(newQuery) {
      if (newQuery === '') {
        this.searchQuery = newQuery;
      }
    }
  },
  mounted() {
    this.questionBankId = this.$route.query.id;
    this.questionBankName = this.$route.query.name;
    this.fetchQuestionList(); // 获取题库数据
  }
};
</script>

<style scoped>
.el-main {
  padding: 20px;
  height: calc(100vh - 90px);
  overflow-y: auto; /* 修改为 auto，超出部分可滚动查看 */
}
.search-and-filter {
  display: flex;
  margin-bottom: 20px; 
  align-items: center;
  justify-content: flex-end;
  padding-right: 20px; /* 添加右内边距，避免太贴近边缘 */
}


.bold-text {
  font-family: "SimSun", serif;
  font-weight: bold; /* 加粗文本 */
}

.el-main {
  padding: 20px; /* 给主内容区域添加内边距 */
}

/* 优化字体 */
.question-content {
  padding: 15px;
  margin-bottom: 20px;
  font-family: "SimSun", serif; /* 设置字体，可替换为其他合适字体 */
}
.question-id {
  font-size: 16px;
  color: #666;
  line-height: 1.5;
  margin-bottom: 5px;
}
.question-stem {
  font-size: 18px;
  color: #333;
  line-height: 1.6;
}

.question-info-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.question-status {
  position: relative;
  left: auto;
  margin-left: 10px;
}

/* 设置题目分隔横线样式 */
.question-divider {
  border: none;
  border-top: 1px solid #680d0d; /* 横线颜色和粗细设置，可根据需求调整 */
  margin: 10px 0; /* 上下边距，使横线位置更合适 */
}
</style>