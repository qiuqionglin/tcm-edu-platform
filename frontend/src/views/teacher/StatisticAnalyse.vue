<template>
  <el-main>
    <div class="header">
      <el-select v-model="filterExamId" placeholder="请选择考试" @change="handleFilter" style="width: 250px">
        <el-option
            v-for="(exam, index) in exams"
            :key="index"
            :label="exam.examName"
            :value="exam.examId"
        ></el-option>
      </el-select>
      <el-select v-model="filterClassId" multiple placeholder="请选择班级" @change="handleFilter" style="width: 250px">
        <el-option
            v-for="(c, index) in classes"
            :key="index"
            :label="c.className"
            :value="c.classId"
        ></el-option>
      </el-select>
      <el-input v-model="searchQuery" placeholder="请输入学生姓名" style="width: 300px;justify-self: flex-end"></el-input>
      <el-button @click="getStudents" style="width: 80px; margin-right: 200px">查询</el-button>
    </div>

    <el-table :data="filteredStudents" style="width: 100%">
      <el-table-column prop="index" label="班级" width="150"></el-table-column>
      <el-table-column prop="studentId" label="学号" width="300"></el-table-column>
      <el-table-column prop="studentName" label="姓名" width="300"></el-table-column>
      <el-table-column prop="studentScore" label="分数" width="200"></el-table-column>
      <el-table-column label="操作" width="300">
        <template slot-scope="scope">
          <el-button size="mini" type="text" :disabled="!scope.row.isFinished" @click="viewPaper(scope.$index, scope.row)">查看试题详情</el-button>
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

  </el-main>
</template>

<script>
import {getClasses, getExamAllInfo, getAllExams} from "@/api/teacherUser";

export default {
  data() {
    return {
      userId: this.$store.getters.getUserId,
      exams: [],
      classes: [],
      students: [],
      filterExamId: null,
      filterClassId: [],
      currentPage: 1,
      pageSize: 5,
      searchQuery: '',
      filteredStudents: [],
      total: 0
    };
  },
  // computed: {
  //   /* 计算数据条数 */
  //   total() {
  //     return this.searchQuery ? this.students.filter(student => student.studentName.toLowerCase().includes(this.searchQuery.toLowerCase())).length : this.students.length;
  //   }
  // },

  methods: {
    async getFinishedExams() {
      getAllExams(this.userId).then(res => {
        if (res.data.code === 1) {
          console.log(res.data.data);
          this.exams = res.data.data.map(item => ({
              examId: item.examId,
              examName: item.examName,
              examTime: item.examTime,
          })).reverse();
        }
      })
    },

    async getClasses() {
      getClasses(this.userId).then(res => {
        if (res.data.code === 1) {
          console.log(res.data.data);
          this.classes = res.data.data.map(item => ({
            classId: item.classId,
            className: item.className,
          }));
        } else {
          this.$message({
            type: 'warning',
            message: '班级列表为空'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取班级列表失败: ' + error.message
        });
      });
    },

    getStudents() {
      this.students = [];
      console.log(this.filterExamId);
      if(!this.filterExamId && this.filterClassId.length === 0) {
        this.$message({
          type: 'warning',
          message: '请选择考试'
        });
      } else if (this.filterExamId && this.filterClassId.length === 0) {
        const params = {
          examId: this.filterExamId,
          classId: this.classes.map(item => item.classId)
        };
        console.log(params);
        getExamAllInfo(params).then(res => {
          console.log(res);
          if (res.data.code === 1) {
            let index = 1;
            if (res.data.data.length === 0) {
              this.$message({
                type: 'warning',
                message: '无统计数据'
              });
            } else {
              this.students = res.data.data.map(item => ({
                index: index++,
                studentId: item.studentId,
                studentName: item.studentName,
                studentScore: item.score,
                isFinished: item.score !== null
              }));
              this.filteredStudents = this.students;
              this.handleFilter();
            }
          }
        })
      } else {
        const params = {
          examId: this.filterExamId,
          classId: this.filterClassId
        };
        console.log(params);
        getExamAllInfo(params).then(res => {
          if (res.data.code === 1) {
            if (res.data.data.length === 0) {
              this.$message({
                type: 'warning',
                message: '无统计数据'
              });
            } else {
              let index = 1;
              this.students = res.data.data.map(item => ({
                index: index++,
                studentId: item.studentId,
                studentName: item.studentName,
                studentScore: item.score,
                isFinished: item.score !== null
              }));
              this.filteredStudents = this.students;
              this.handleFilter();
            }
          }
        })
      }

    },

    viewPaper(index, row) {
      const url = this.$router.resolve({
        name: 'view_student_paper',
        query: {
          examId: this.filterExamId,
          studentId: row.studentId,
          studentName: row.studentName,
        }
      }).href;
      window.open(url, '_blank');
    },

    handleFilter() {
      this.currentPage = 1;
      this.handlePageChange(this.currentPage); // 再调用分页处理方法以更新过滤后的试题列表
    },

    handlePageChange(page) {
      this.currentPage = page;
      let filtered = this.students;
      if (this.searchQuery) {
        this.filteredStudents = filtered
            .filter(student => student.studentName.toLowerCase().includes(this.searchQuery.toLowerCase()))
      } else {
        this.filteredStudents = filtered;
      }
      this.total = this.filteredStudents.length;
      this.filteredStudents = this.filteredStudents
          .slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize);
    }
  },
  created() {
    this.getFinishedExams();
    this.getClasses();
  },
};
</script>

<style scoped>
.el-main {
  padding: 40px;
}

.header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 40px;
  width: 100%;
}

.header span {
  margin: auto;
  font-size: 20px;
  font-weight: bold;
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
</style>
