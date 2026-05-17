<template>
  <el-main>
    <div class="header">
      <el-button type="text" style="color: #666666;" @click="$router.go(-1)">返回</el-button>
      <span>{{ examName }}</span>
    </div>

    <div class="analysisContainer">
      <!-- 统计卡片 -->
      <div class="dataSection">
        <div class="statCard" style="background-color: #E99D42">
          <h4>考试人数</h4>
          <span class="statValue">{{ totalCounts }}</span>
          <span class="statUnit">人</span>
        </div>

        <div class="statCard" style="background-color: #4095E5">
          <h4>考试总分</h4>
          <span class="statValue">{{ totalScore }}</span>
          <span class="statUnit">分</span>
        </div>

        <div class="statCard" style="background-color: #54BCBD">
          <h4>优秀人数</h4>
          <span class="statValue">{{ goodCounts }}</span>
          <span class="statUnit">人</span>
        </div>

        <div class="statCard" style="background-color: #DE868F">
          <h4>不及格人数</h4>
          <span class="statValue">{{ badCounts }}</span>
          <span class="statUnit">人</span>
        </div>

      </div>

      <!-- 图表部分 -->
      <div class="chartSection">
        <!-- 难度分布条形图 -->
        <h3 style="margin-bottom: 0">题目难度分布</h3>
        <div ref="difficultyChart" class="chart"></div>

        <!-- 分数比例饼图 -->
        <h3 style="margin-bottom: 0">分数比例</h3>
        <div ref="scoreRatioChart" class="chart"></div>
      </div>
    </div>
  </el-main>
</template>

<script>
import * as echarts from 'echarts';
import {getClasses, getExamAllInfo, getSpecificPaper} from "@/api/teacherUser";

export default {
  data() {
    return {
      examId: this.$route.query.examId,
      userId: this.$store.getters.getUserId,
      examName: this.$route.query.examName,
      paperId: parseInt(this.$route.query.paperId),
      students: [],
      totalScore: null,
      goodScore: null,
      badScore: null,
      difficultyData: [0, 0, 0, 0],
      scoreRatio: [0, 0, 0, 0]
    };
  },

  async mounted() {
    await this.getPaperData();
    await this.getStudentsData(this.examId);
  },

  computed: {
    /* 计算学生人数 */
    totalCounts() {
      return this.students.length;
    },
    /* 计算优秀人数 */
    goodCounts() {
      return this.students.filter(item => item.score >= this.totalScore * 0.8).length;
    },
    /* 计算不及格人数 */
    badCounts() {
      return this.students.filter(item => item.score < this.totalScore * 0.6).length;
    }
  },

  methods: {
    /* 获取试卷数据 */
    async getPaperData() {
      getSpecificPaper(this.paperId).then(res => {
        if (res.data.code === 1) {
          this.totalScore = 0;
          res.data.data.forEach(item => {
            item.questionBanks.forEach(item => {
              this.totalScore += item.score;
              if (item.score >= 0 && item.score < 2) {
                this.difficultyData[0]++;
              } else if (item.score >= 2 && item.score < 5) {
                this.difficultyData[1]++;
              } else if (item.score >= 5 && item.score < 10) {
                this.difficultyData[2]++;
              } else {
                this.difficultyData[3]++;
              }
            })
          })
        }
        this.initDifficultyChart();
      })
    },

    /* 获取学生数据 */
    async getStudentsData(examId) {
      getClasses(this.userId).then(res => {
        if (res.data.code === 1) {
          const classIds = res.data.data.map(item => item.classId);
          const params = {
            examId: examId,
            classId: classIds
          };
          console.log(params);
          getExamAllInfo(params).then(res => {
            if (res.data.code === 1) {
              this.students = res.data.data.map(item => ({
                studentId: item.studentId,
                score: item.score,
              }));
            }
            this.students.forEach(item => {
              if (item.score >= 0 && item.score < this.totalScore * 0.6) {
                this.scoreRatio[0]++;
              } else if (item.score >= this.totalScore * 0.6 && item.score < this.totalScore * 0.75) {
                this.scoreRatio[1]++;
              } else if (item.score >= this.totalScore * 0.75 && item.score < this.totalScore * 0.9) {
                this.scoreRatio[2]++;
              } else {
                this.scoreRatio[3]++;
              }
            })
            this.initScoreRatioChart();
          })
        } else {
          this.$message({
            type: 'error',
            message: '获取学生详情失败'
          });
        }
      })
    },

    /* 初始化题目难度分布图 */
    initDifficultyChart() {
      const difficultyChart = echarts.init(this.$refs.difficultyChart);
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'value',
          axisLabel: {fontSize: 12}
        },
        yAxis: {
          type: 'category',
          data: ['简单', '一般', '困难', '非常困难'], // 与颜色顺序一致
          axisLabel: {fontSize: 12}
        },
        series: [
          {
            data: this.difficultyData,
            type: 'bar',
            itemStyle: {
              color: function(params) {
                const colorList = ['#54BCBD', '#4095E5', '#E99D42', '#ff5d6b']; // 黄绿色, 黄色, 橙色, 红色
                return colorList[params.dataIndex];
              }
            },
            barWidth: '50%'
          }
        ]
      };
      difficultyChart.setOption(option);
    },

    /* 初始化错题比例饼图 */
    initScoreRatioChart() {
      const scoreRatioChart = echarts.init(this.$refs.scoreRatioChart);
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        series: [
          {
            name: '分数比例',
            type: 'pie',
            radius: '65%',
            data: [
              { value: this.scoreRatio[3], name: '优秀', itemStyle: { color: '#E99D42' } },
              { value: this.scoreRatio[2], name: '良好', itemStyle: { color: '#54BCBD' } },
              { value: this.scoreRatio[1], name: '及格', itemStyle: { color: '#4095E5' } },
              { value: this.scoreRatio[0], name: '不及格', itemStyle: { color: 'rgb(168,168,168)' } }
            ],
          }
        ]
      };
      scoreRatioChart.setOption(option);
    }
  }
};
</script>

<style scoped>
.el-main {
  padding: 0;
}

.header {
  display: flex;
  margin-bottom: 20px;
  padding: 0 40px;
  text-align: center;
  font-size: 24px;
  width: 100%;
  height: 48px;
  line-height: 48px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); /* 添加阴影 */
}

.header span {
  margin: auto;
  font-size: 20px;
  font-weight: bold;
}

.analysisContainer {
  padding: 40px 40px;
}

.dataSection {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-evenly;
}

.statCard {
  margin-bottom: 40px;
  text-align: center;
  color: #fff;
  width: 200px;
  height: 120px;
  padding: 20px;
  border-radius: 8px;
}

.statCard h4 {
  margin: 0 10px;
  text-align: left;
  font-weight: normal;
}

.statValue {
  font-size: 72px;
  font-weight: bolder;
}

.statUnit {
  margin-left: 8px;
  font-weight: bolder;
}

.chartSection {
  margin-top: 20px;
}

.chart {
  height: 300px;
}
</style>
