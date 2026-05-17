<template>
  <el-main>
    <div class="scroll-container">
      <div
          class="subject-item"
          v-for="(subject, index) in subjects"
          :key="index"
          @click="navigateToSubject(subject.message.questionTypeId,subject.message.questionTypeName)"
      >
        <div class="subject-title-container">
          <div class="subject-title">{{ subject.message.questionTypeName }}</div>
        </div>
        <div class="subject-info-container">
          <div class="subject-info">已完成 {{ subject.message.questionCount }} 题</div>
        </div>
      </div>
    </div>
  </el-main>
</template>

<script>
import {getQuestionBank} from "@/api/studentUser";

export default {
  data() {
    return {
      subjects: [
      ],
    };
  },
  mounted() {
    this.fetchSubjects();
  },
  methods: {
    async fetchSubjects() {
      try {
        const response = await getQuestionBank(this.$store.state.userId);
        if(response.data.code === 1) {
          this.subjects = response.data.data;
        }
        else{
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("Failed to fetch subjects:", error);
      }
    },
    navigateToSubject(questionTypeId,questionTypeName) {
      this.$router.push({name: 'questionBankList', query: {id: questionTypeId, name:questionTypeName}});
    },
  },
};
</script>


<style scoped>
.scroll-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  overflow-y: auto;
  max-height: 80vh;
  padding: 20px;
}

.subject-item {
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  justify-content: center;
  height: 320px;
  padding: 5px;
  gap: 5px;
  border-radius: 8px;
  transition: transform 0.2s;
  position: relative; /* 添加相对定位，用于定位伪元素 */
}

.subject-item:hover {
  transform: scale(1.03);
  color: red;
}

/* 为subject-item添加顶部连贯线条 */
.subject-item::before {
  content: '';
  position: absolute;
  top: 10px; /* 调整与顶部的距离 */
  left: 75px; /* 缩短线条左端距离 */
  right: 75px; /* 缩短线条右端距离 */
  height: 1px;
  background: #ccc;
}

.subject-title-container,
.subject-info-container {
  display: flex;
  gap: 5px;
  flex-direction: column;
  align-items: center;
}

.subject-title {
  text-align: center;
  font-size: 28px;
  margin-top: 45%;
  font-weight: bold;
  color: #333;
  writing-mode: vertical-rl;
  margin-bottom: 5px;
  font-family: "SimSun", serif;
}
.subject-title span {
  writing-mode: vertical-rl;  /* 确保数字也垂直 */
}

.subject-info {
  font-size: 20px;
  color: gray;
  margin-top: 60%;
  text-align: center;
  writing-mode: vertical-rl;
  text-orientation: upright;
  font-family: "SimSun", serif;
}

.subject-item:hover.subject-title,
.subject-item:hover.subject-info {
  color: red;
}
</style>