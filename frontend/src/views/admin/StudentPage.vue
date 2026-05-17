<template>
  <el-container>
    <!-- 主内容区域 -->
    <el-main>
      <!-- 页头 -->
      <el-page-header @back="goBack">
        <template #content>
          <el-row>
            <el-col :span="24">
              <span class="bold-text">班级名称：{{ $route.query.name }}</span>
            </el-col>
          </el-row>
        </template>
      </el-page-header>

      <!-- 搜索框和添加按钮 -->
      <div class="search-and-add" style="margin-top: 10px; display: flex; justify-content: flex-end;">
        <el-input v-model="inputSearchQuery" clearable placeholder="输入学号或姓名搜索学生..." style="width: 300px; margin-right: 20px;"></el-input>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button type="primary" @click="openAddDialog">添加学生</el-button>
      </div>

      <!-- 学生表格 -->
      <el-table :data="paginatedStudentList" style="width: 100%" >
        <el-table-column type="expand">
          <template slot-scope="props">
            <el-form label-position="left" inline class="demo-table-expand">
              <el-form-item label="学生姓名:">
                <span>{{ props.row.name }}</span>
              </el-form-item>
              <el-form-item label="学号：">
                <span>{{ props.row.studentId }}</span>
              </el-form-item>
              <el-form-item label="性别：">
                <span v-if="props.row.gender">女</span>
                <span v-else>男</span>
              </el-form-item>
              <el-form-item label="入学年份：">
                <span>{{ props.row.enrollmentYear }}</span>
              </el-form-item>
              <el-form-item label="专业：">
                <span>{{ props.row.majorName }}</span>
              </el-form-item>
              <el-form-item label="出生日期：">
                <span>{{ props.row.birthDate }}</span>
              </el-form-item>
              <el-form-item label="联系方式：">
                <span>{{ props.row.contact }}</span>
              </el-form-item>
            </el-form>
          </template>
        </el-table-column>

        <el-table-column label="学号" prop="studentId" align="center"></el-table-column>
        <el-table-column label="学生姓名" prop="name" align="center"></el-table-column>
        <el-table-column label="专业" prop="majorName" align="center"></el-table-column>

        <!-- 添加操作列 -->
        <el-table-column label="操作" align="center">
          <template slot-scope="scope">
            <el-button size="small" type="danger" @click.stop="deleteStudent(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
          :total="totalStudents"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
          layout="prev, pager, next"
          style="margin-top: 20px; text-align: center;">
      </el-pagination>

      <!-- 添加学生弹窗 -->
      <el-dialog title="添加学生" :visible.sync="dialogVisible" width="25%">
        <el-form :model="newStudent" ref="studentForm">
          <el-form-item label="学生姓名:" prop="name" :rules="[{ required: true, message: '请输入学生姓名', trigger: 'blur' }]">
            <el-input v-model="newStudent.name" placeholder="请输入学生姓名"></el-input>
          </el-form-item>
          <el-form-item label="学号:" prop="id" :rules="[{ required: true, message: '请输入学号', trigger: 'blur' }]">
            <el-input v-model="newStudent.id" placeholder="请输入学号"></el-input>
          </el-form-item>
        </el-form>

        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="addStudent">确定</el-button>
        </div>
      </el-dialog>

    </el-main>
  </el-container>
</template>

<script>
import {getClassStudentList,addStudentToClass,removeStudent} from "@/api/manageUser";
export default {
  data() {
    return {
      classId: 0,
      className: '',
      dialogVisible: false, // 控制弹窗显示
      newStudent: {
        id: '',
        name: ''
      },
      allStudentList: [],
      inputSearchQuery: '',
      searchQuery: '', // 搜索框的查询内容
      currentPage: 1, // 当前页
      pageSize: 8, // 每页数据量
      totalStudents: 0, // 学生总数
      StudentList: [], // 原始的所有学生列表
      paginatedStudentList: [], // 当前页的学生列表
    };
  },
  methods: {
    handleSearch() {
      this.searchQuery = this.inputSearchQuery.trim();
    },
    openAddDialog() {
      this.newStudent.id = '';
      this.newStudent.name = '';
      this.dialogVisible = true; // 显示弹窗
    },
    addStudent() {
      this.$refs.studentForm.validate((valid) => {
        if (valid) {
          const addedStudentInfo = {
            studentId: this.newStudent.id,
            name: this.newStudent.name,
            classId: this.classId,
          };
          addStudentToClass(addedStudentInfo).then(response => {
            if (response.status === 200 && response.data.code === 1) {
              // 后端添加成功，更新前端列表数据
              this.allStudentList.push({...response.data.data });
              this.StudentList = [...this.allStudentList];
              this.totalStudents = this.StudentList.length;
              this.currentPage = 1;
              this.updatePaginatedList();
              this.$message({
                type: 'success',
                message: '添加成功!'
              });
              this.dialogVisible = false; // 关闭弹窗
            } else {
              console.error('添加学生失败，后端返回错误:', response);
              this.$message({
                type: 'info',
                message: response.data.msg
              });
            }
          }).catch(error => {
            console.error('请求出错:', error);
            this.$message({
              type: 'error',
              message: '添加学生出现网络问题，请检查网络或联系管理员'
            });
          });
        } 
      });
    },
    goBack() {
      this.$router.push({name: 'class_manage'});
    },
    // 处理分页变化
    handlePageChange(page) {
      this.currentPage = page;
      this.updatePaginatedList(); // 更新当前页数据
    },
    // 更新当前页的学生数据
    updatePaginatedList() {
      const start = (this.currentPage - 1) * this.pageSize;
      const end = this.currentPage * this.pageSize;
      this.paginatedStudentList = this.StudentList.slice(start, end); // 获取当前页数据
    },
    deleteStudent(row) {
      this.$confirm(`此操作将移除学生 "${row.name}"（Id: ${row.studentId}），是否继续?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const deletedStudentInfo = { // 构建删除参数
          studentId : row.studentId,// 获取当前要删除学生的Id
          classId : this.classId,
        };
        removeStudent(deletedStudentInfo).then(response => {
          if (response.status === 200 && response.data.code === 1) {
            // 后端删除成功，更新前端列表数据
            this.allStudentList.forEach((item, index) => {
              if (item.studentId === row.studentId) {
                this.allStudentList.splice(index, 1);
              }
            });
            console.log(this.allStudentList);
            console.log(row.studentId);
            this.StudentList = [...this.allStudentList];
            this.totalStudents = this.allStudentList.length;
            this.currentPage = 1;
            this.updatePaginatedList();
            this.$message({
              type: 'success',
              message: '删除成功!'
            });
          } else {
            console.error('删除学生失败，后端返回错误:', response);
            this.$message({
              type: 'error',
              message: '删除学生失败，请检查网络或联系管理员'
            });
          }
        }).catch(error => {
          console.error('请求出错:', error);
          this.$message({
            type: 'error',
            message: '删除学生出现网络问题，请检查网络或联系管理员'
          });
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },
    async fetchStudentList() {
      try {
        console.log(this)
        const classInfo = {
          classId: Number(this.classId)
        };
        const response = await getClassStudentList(classInfo);
        if (response.status === 200 && response.data.code === 1) {
          this.allStudentList = response.data.data;
          this.StudentList = [...this.allStudentList]; // 初始化学生数据
          this.totalStudents = this.StudentList.length; // 初始化总数
          this.updatePaginatedList(); // 更新分页数据
        } else {
          this.$message({
            type: 'info',
            message: '该班级未添加学生',
          });
        }
      } catch (error) {
        console.error('请求出错:', error);
        console.log('请求错误详细信息:', error.response);
        this.$message({
          type: 'error',
          message: error.message,
        });
      }
    },
  },
  watch: {
    // 监听搜索框的变化
    searchQuery(newQuery) {
      // 如果有输入内容，进行姓名或学号的模糊匹配
      if (newQuery) {
        this.StudentList = this.allStudentList.filter(student =>
            student.name.includes(newQuery) || student.studentId.includes(newQuery) // 同时检查姓名和学号
        );
      } else {
        this.StudentList = [...this.allStudentList]; // 恢复原始数据
      }
      this.totalStudents = this.StudentList.length; // 更新学生总数
      this.updatePaginatedList(); // 更新分页数据
    },
    inputSearchQuery() {
      if (this.inputSearchQuery === '') {
        this.searchQuery = this.inputSearchQuery;
      }
    }
  },

  mounted() {
    this.classId = this.$route.query.number;
    this.className = this.$route.query.name;
    this.fetchStudentList();
  },
};
</script>

<style scoped>
.search-and-add {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
.el-pagination {
  position: fixed;
  top: 90%;
  left: 60%;
  transform: translateX(-50%);
}
.bold-text {
  font-weight: bold; /* 加粗文本 */
}

.demo-table-expand {
  font-size: 0;
}

.demo-table-expand label {
  width: 90px;
  color: #99a9bf;
}

.demo-table-expand .el-form-item {
  margin-right: 0;
  margin-bottom: 0;
  width: 50%;
}

.dialog-footer {
  text-align: center;
  display: flex;
  justify-content: center; /* 居中按钮 */
  gap: 10px; /* 按钮之间的间距 */
}
</style>
