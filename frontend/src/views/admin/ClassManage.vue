<template>
  <el-container>
    <!-- 主内容区域 -->
    <el-main>
      <div class="search-and-add">
        <el-input v-model="inputSearchQuery"  clearable placeholder="输入班级名称或科目搜索班级..." style="width: 300px; margin-right: 20px;"></el-input>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button type="primary" @click="openAddDialog">新增班级</el-button>
      </div>

      <!-- 班级信息列表 -->
      <el-table :data="paginatedClassList"  @row-click="handleRowClick" stripe style="width: 100%; ">
        <el-table-column prop="classId" label="班级编号" align="center"></el-table-column>
        <el-table-column prop="className" label="班级名称" align="center"></el-table-column>
        <el-table-column prop="teacherName" label="教师" align="center"></el-table-column>
        <el-table-column prop="subject" label="科目" align="center"></el-table-column>
        <el-table-column prop="semester" label="学期" align="center"></el-table-column>
        <el-table-column label="操作" align="center">
          <template slot-scope="scope">
            <el-button size="small" @click.stop="openEditDialog(scope.row)">修改</el-button>
            <el-button size="small" type="danger" @click.stop="deleteClass(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
          :total="totalClasses"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
          layout="prev, pager, next"
          style="margin-top: 20px; text-align: center;">
      </el-pagination>
    </el-main>

    <!-- 新增班级弹窗 -->
    <el-dialog :visible.sync="addDialogVisible" title="新增班级" center>
      <el-form :model="newClass" ref="newClassForm" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="班级名称：" prop="className" :rules="[{ required: true, message: '请输入班级名称', trigger: 'blur' }]">
              <el-input v-model="newClass.className" placeholder="请输入班级名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教师：" prop="teacherId" :rules="[{ required: true, message: '请输入教师名称', trigger: 'blur' }]">
              <el-select v-model="newClass.teacherId" filterable placeholder="请输入教师名称" style="width: 100%;">
                <el-option
                    v-for="item in options"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="科目：" prop="subject" :rules="[{ required: true, message: '请输入科目', trigger: 'blur' }]">
              <el-input v-model="newClass.subject" placeholder="请输入科目"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学期：" prop="semester" :rules="[{ required: true, message: '请输入学期', trigger: 'blur' }]">
              <el-input v-model="newClass.semester" placeholder="请输入学期"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 导入按钮 -->
        <el-row>
          <el-col :span="12">
            <el-form-item label="导入学生：" prop="importFile">
              <el-upload
                class="upload-demo"
                action="#"
                :show-file-list="true"
                :file-list="fileList"
                :auto-upload="false"
                :on-change="handleFileChange"
                :on-remove="handleRemove"
                :on-exceed="handleExceed"
                :limit="1"
                accept=".xlsx"
              >
                <el-button slot="trigger" type="primary">导入</el-button>
              </el-upload>

            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click.stop="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click.stop="submitAddForm">确定</el-button>
      </div>
    </el-dialog>



    <!-- 编辑班级弹窗 -->
    <el-dialog :visible.sync="editDialogVisible" title="修改班级" center width="400px">
      <el-form :model="currentClass" ref="editClassForm" label-width="90px">
        <el-form-item label="班级编号:" prop="classId" :rules="[{ required: true, message: '请输入班级名称', trigger: 'blur' }] ">
          <el-input v-model="currentClass.classId" :disabled="true" placeholder="请输入班级名称"></el-input>
        </el-form-item>
        <el-form-item label="班级名称:" prop="className" :rules="[{ required: true, message: '请输入班级名称', trigger: 'blur' }]">
          <el-input v-model="currentClass.className" placeholder="请输入班级名称"></el-input>
        </el-form-item>
        <el-form-item label="教师:" prop="teacherName" :rules="[{ required: true, message: '请输入教师名称', trigger: 'blur' }]">
          <el-select v-model="currentClass.teacherId" filterable placeholder="请输入教师名称" style="width: 100%;">
            <el-option
                v-for="item in options"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="科目:" prop="subject" :rules="[{ required: true, message: '请输入科目', trigger: 'blur' }]">
          <el-input v-model="currentClass.subject" placeholder="请输入科目"></el-input>
        </el-form-item>
        <el-form-item label="学期:" prop="semester" :rules="[{ required: true, message: '请输入学期', trigger: 'blur' }]">
          <el-input v-model="currentClass.semester" placeholder="请输入学期"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click.stop="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click.stop="submitEditForm">确定</el-button>
      </div>
    </el-dialog>
  </el-container>
</template>

<script>
import {getTecherAccount,getClassList,addClassWithFile,addClassWithoutFile,editClass,deleteClass} from "@/api/manageUser";
export default {
  data() {
    return {
      fileList: [],  // 手动管理文件列表
      inputSearchQuery: '',
      searchQuery: '',// 搜索框内容
      currentPage: 1,// 分页相关
      pageSize: 8,
      totalClasses: 0,
      classList: [], // 所有班级数据
      paginatedClassList: [], // 当前页的班级数据
      options: [],
      teachers:[],

      // 新增班级表单相关
      addDialogVisible: false,
      newClass: {
        className: '',
        teacherId: '',
        subject: '',
        semester: ''
      },

      // 编辑班级表单相关
      editDialogVisible: false,
      currentClass: {
        classId: '',
        className: '',
        teacherId: '',
        subject: '',
        semester: ''
      },
    };
  },
  methods: {
    handleSearch() {
      this.searchQuery = this.inputSearchQuery.trim();
    },
    handleExceed() {
      this.$message.warning('只能上传1个文件，请勿选择过多文件');
    },
    handleFileChange(file, fileList) {
      this.fileList = fileList;
    },
    handleRemove(file, fileList) {
      // 文件删除的回调
      this.fileList = fileList;  // 删除文件后更新文件列表
    },
    handleRowClick(row) {
      this.$router.push({name: 'studentPage', query: {number: row.classId, name: row.className}});
    },
    // 打开新增班级弹窗
    openAddDialog() {
      this.newClass = {className: '', teacherId: '', subject: '', semester: ''}; // 重置表单
      this.fileList = [];
      this.addDialogVisible = true;
    },
    // 打开编辑班级弹窗
    openEditDialog(row) {
      const index = this.classList.findIndex(item => item.className === row.className);
      this.currentClass = {...row};  // 将选中的班级信息复制到currentClass
      this.editDialogVisible = true;   // 打开编辑弹窗
      this.editIndex = index;  // 保存当前班级的index
    },

    // 提交新增表单
    submitAddForm() {
      this.$refs.newClassForm.validate(async (valid) => {
        if (valid) {
          if (this.fileList.length > 0) {        
            const file = this.fileList[0]; // 获取选择的文件（假设只处理一个文件，可根据实际调整）
            // 创建FormData实例
            const formData = new FormData();
            formData.append('className', this.newClass.className);
            formData.append('teacherId', this.newClass.teacherId);
            formData.append('subject', this.newClass.subject);
            formData.append('semester', this.newClass.semester);
            formData.append('file', file.raw);  
            try {
              const response = await addClassWithFile(formData);
              if (response.status === 200 && response.data.code === 1) {
                this.allClassList = response.data.data;
                this.classList = [...this.allClassList];
                this.totalClasses += 1;
                this.addDialogVisible = false;
                this.updatePaginatedList();
                this.$message({
                  type: 'success',
                  message: '新增班级成功'
                });
      
              } else {
                console.error('班级文件导入失败:', response);
                this.$message({
                  type: 'error',
                  message: '班级文件导入失败，请检查网络或联系管理员'
                });
              }
            } catch (error) {
              console.error('请求出错:', error);
              this.$message({
                type: 'error',
                message: '班级文件导入出现网络问题，请检查网络或联系管理员'
              });
            }

          } else {
            // 无导入文件的情况，调用仅添加班级基本信息的后端接口
            const formData = new FormData();
            formData.append('className', this.newClass.className);
            formData.append('teacherId', this.newClass.teacherId);
            formData.append('subject', this.newClass.subject);
            formData.append('semester', this.newClass.semester);
            addClassWithoutFile(formData).then(response => {
              if (response.status === 200 && response.data.code === 1) {
                this.allClassList = response.data.data;
                this.classList = [...this.allClassList]; 
                this.totalClasses += 1;
                this.addDialogVisible = false;
                this.updatePaginatedList();
                this.$message({
                  type: 'success',
                  message: '新增班级成功'
                });
              } else {
                console.error('班级信息新增失败:', response);
                this.$message({
                  type: 'error',
                  message: '班级信息新增失败，请检查网络或联系管理员'
                });
              }
            }).catch(error => {
              console.error('请求出错:', error);
              this.$message({
                type: 'error',
                message: error
              });
            });
          }
        }
      });
    },

    // 提交编辑表单
    submitEditForm() {
      this.$refs.editClassForm.validate((valid) => {
        if (valid) {
          const editClassInfo = {
            classId: this.currentClass.classId,
            className: this.currentClass.className,
            teacherId: this.currentClass.teacherId,
            subject: this.currentClass.subject,
            semester: this.currentClass.semester
          };

          editClass(editClassInfo).then(response => {
            if (response.status === 200 && response.data.code === 1) {
              this.allClassList = response.data.data;
              this.classList = [...this.allClassList];  // 保存一个原始数据副本
              this.editDialogVisible = false;
              this.updatePaginatedList();
              this.$message({
                type: 'success',
                message: '班级信息修改成功'
              });
            } else {
              console.error('班级信息修改失败:', response);
              this.$message({
                type: 'error',
                message: '班级信息修改失败，请检查网络或联系管理员'
              });
            }
          }).catch(error => {
            console.error('请求出错:', error);
            this.$message({
              type: 'error',
              message: '修改班级信息出现网络问题，请检查网络或联系管理员'
              });
          });
        }
      });
    },

    // 删除班级
    deleteClass(row) {
      this.$confirm(`此操作将永久删除班级 "${row.className}"，是否继续?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(async () => {
        try {
          let deleteClassInfo = {
            classId: Number(row.classId),
          };
          const response = await deleteClass(deleteClassInfo);
          if (response.status === 200 && response.data.code === 1) {
            this.allClassList = this.allClassList.filter(classItem => classItem.classId !== row.classId);
            this.totalClasses -= 1;
            this.currentPage = 1;
            this.updatePaginatedList();
          }
          this.$message({
            type: 'success',
            message: '删除成功!'
          });
          } catch (error) {
              console.error('删除请求出错:', error);
              console.log('删除请求错误详细信息:', error.response);
              this.$message({
                type: 'error',
                message: error,
            });
        }
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },

    // 处理分页变化
    handlePageChange(page) {
      this.currentPage = page;
      this.updatePaginatedList();
    },

    // 更新当前页的班级数据（处理搜索和分页的核心）
    updatePaginatedList() {
      // 搜索过滤
      let filteredClassList = this.searchQuery
        ? this.allClassList.filter(classItem => classItem.className.includes(this.searchQuery) 
          || classItem.subject.includes(this.searchQuery))
        : this.allClassList;

      // 更新总数和分页数据
      this.totalClasses = filteredClassList.length;
      const start = (this.currentPage - 1) * this.pageSize;
      const end = this.currentPage * this.pageSize;
      this.paginatedClassList = filteredClassList.slice(start, end);
    },
    async fetchClass() {
      try {
        const response = await getClassList();
        if (response.status === 200 && response.data.code === 1) {
          if (!response.data.data) {
            this.classList = [];
            this.$message({
                type: 'info',
                message: '未添加任何班级',
              });
          } else {
            this.allClassList = response.data.data;
            this.classList = [...this.allClassList];  // 保存一个原始数据副本
            this.totalClasses = this.classList.length;
            this.updatePaginatedList();
          }
          
        } else {
          console.error('获取数据失败:', response);
          this.$message({
            type: 'error',
            message: '从后端获取班级失败，请检查网络或联系管理员',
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
    async fetchTeacher() {
      try {
        const response = await getTecherAccount();
        if (response.status === 200 && response.data.code === 1) {
          this.teachers = response.data.data;
          this.options = this.teachers.map(teacher => ({
          value: teacher.teacher_id,
          label: teacher.name
        }));
        } else {
          console.error('获取数据失败:', response);
          this.$message({
            type: 'error',
            message: '从后端获取教师失败，请检查网络或联系管理员',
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
    searchQuery() {
      this.currentPage = 1; // 重置到第一页
      this.updatePaginatedList();
    },
    inputSearchQuery() {
      if (this.inputSearchQuery === '') {
        this.searchQuery = this.inputSearchQuery;
      }
    }
  },

  mounted() {
    this.fetchClass();
    this.fetchTeacher();
  }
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
.dialog-footer {
  text-align: center;
  display: flex;
  justify-content: center; /* 居中按钮 */
  gap: 10px; /* 按钮之间的间距 */
}
</style>
