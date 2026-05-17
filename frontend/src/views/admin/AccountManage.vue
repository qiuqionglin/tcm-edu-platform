<template>
  <el-container>
    <el-main>
      <!-- 切换标签 -->
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="老师" name="teacher"></el-tab-pane>
        <el-tab-pane label="学生" name="student"></el-tab-pane>
      </el-tabs>

      <!-- 使用 Flexbox 将搜索框和导入按钮右对齐 -->
      <div style="display: flex; justify-content: flex-end; margin-bottom: 20px;">
        <!-- 搜索框 -->
        <el-input
            v-model="inputSearchQuery"
            :placeholder="placeholderText"
            clearable
            style="width: 300px; margin-right: 20px;"
        />
        <el-button type="primary" style="margin-right: 10px;" @click="handleSearch">查询</el-button>
        <el-upload
          ref="uploadRef"
          class="upload-demo"
          action="#"
          :show-file-list="false"
          :on-change="handleUpload"
          :auto-upload="false"  
          accept=".xlsx"
        >
          <el-button type="primary">批量导入</el-button>
        </el-upload>

        <!-- 新增账号按钮 -->
        <el-button type="success" @click="handleAdd" style="margin-left: 10px;">
          新增账号
        </el-button>
      </div>

      <!-- 教师表格展示 -->
      <el-table v-if="activeTab === 'teacher'" :data="paginatedData" stripe width="100%">
        <el-table-column label="学工号" prop="teacher_id" align="center"></el-table-column>
        <el-table-column label="姓名" prop="name" align="center"></el-table-column>
        <el-table-column label="性别" prop="gender" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.gender">女</span>
            <span v-else>男</span>
          </template>
        </el-table-column>
        <el-table-column label="专业" prop="majorName" align="center"></el-table-column>
        <el-table-column label="联系方式" prop="contact" align="center"></el-table-column>
        <el-table-column label="出生日期" prop="birth_date" align="center"></el-table-column>
        <el-table-column label="密码" prop="password" align="center"></el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button @click="handleEdit(row)" size="mini" type="primary">修改</el-button>
            <el-button @click="deleteAccount(row)" size="mini" type="danger" style="margin-left: 10px;">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 学生表格展示 -->
      <el-table v-if="activeTab === 'student'" :data="paginatedData" stripe width="100%">
        <el-table-column label="学号" prop="studentId" align="center"></el-table-column>
        <el-table-column label="姓名" prop="name" align="center"></el-table-column>
        <el-table-column label="性别" prop="gender" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.gender">女</span>
            <span v-else>男</span>
          </template>
        </el-table-column>
        <el-table-column label="专业" prop="majorName" align="center"></el-table-column>
        <el-table-column label="入学年份" prop="enrollmentYear" align="center"></el-table-column>
        <el-table-column label="联系方式" prop="contact" align="center"></el-table-column>
        <el-table-column label="出生日期" prop="birthDate" align="center"></el-table-column>
        <el-table-column label="密码" prop="password" align="center"></el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button @click="handleEdit(row)" size="mini" type="primary">修改</el-button>
            <el-button @click="deleteAccount(row)" size="mini" type="danger" style="margin-left: 10px;">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
          style="display: flex; justify-content: center; margin-top: 20px;"
          :current-page="currentPage"
          :page-size="pageSize"
          :total="filteredData.length"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          layout="prev, pager, next"
      />
    </el-main>

    <!-- 修改对话框 -->
    <el-dialog :visible.sync="dialogVisible" title="修改信息" width="500px">
      <el-form :model="editItem" ref="editForm" label-width="100px" >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="activeTab === 'teacher'? '学工号：' : '学号：'" :rules="[{ required: true, message: '请输入学（工）号', trigger: ['blur','change'] }]">
              <el-input
                :value="activeTab === 'teacher' ? editItem.teacher_id : editItem.studentId"
                :disabled="true"
                @input="value => (activeTab === 'teacher' ? (editItem.teacher_id = value) : (editItem.studentId = value))"
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="姓名：" prop="name" :rules="[{ required: true, message: '请输入姓名', trigger: ['blur','change'] }]">
              <el-input v-model="editItem.name" placeholder="请输入姓名"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="性别：" prop="gender" :rules="[{ required: true, message: '请选择性别', trigger: ['blur','change'] }]">
              <el-select v-model="editItemGenderDisplay" placeholder="请选择性别" style="width: 360px">
                <el-option
                  v-for="option in genderOptions"
                  :key="option.label"
                  :label="option.label"
                  :value="option.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24" v-if="activeTab ==='student'">
            <el-form-item label="入学年份：" prop="enrollmentYear" :rules="[{ required: true, message: '请输入入学年份', trigger: ['blur','change'] }]">
              <el-input v-model="editItem.enrollmentYear" placeholder="请输入入学年份（格式：xxxx）"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24" >
            <el-form-item label="专业：" prop="majorName" :rules="[{ required: true, message: '请选择专业', trigger: ['blur','change'] }]">
              <el-select v-model="editItem.majorName" filterable placeholder="请选择专业" style="width: 360px">
                <el-option
                v-for="major in majors"
                :key="major.majorId"
                :label="major.majorName"
                :value="major.majorName"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="出生日期：" :prop="activeTab === 'teacher' ? 'birth_date' : 'birthDate'" :rules="[{ required: true, message: '请输入出生日期', trigger: ['blur','change'] }]">
              <el-input
              type="date"
              :value="activeTab === 'teacher' ? editItem.birth_date : editItem.birthDate"
              @input="value => (activeTab === 'teacher' ? (editItem.birth_date = value) : (editItem.birthDate = value))"
              placeholder="请输入出生日期（格式：xxxx-xx-xx）"
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="联系方式：" prop="contact" :rules="[
                                                                      { 
                                                                        required: true, 
                                                                        message: '请输入联系方式', 
                                                                        trigger: ['blur', 'change']
                                                                      },
                                                                      {
                                                                        pattern: /^1[3-9]\d{9}$/,
                                                                        message: '请输入有效的11位手机号',
                                                                        trigger: ['blur', 'change']
                                                                      }
                                                                    ]">
              <el-input v-model="editItem.contact" maxlength="11" placeholder="请输入联系方式"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="密码：" >
              <el-input v-model="editItem.password" placeholder="请输入密码"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </span>
    </el-dialog>

    <!-- 新增对话框 -->
    <el-dialog :visible.sync="addDialogVisible" title="新增账号" width="500px">
      <el-form :model="addItem" ref="addForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              :label="activeTab === 'teacher' ? '学工号：' : '学号：'"
              :prop="activeTab === 'teacher' ? 'teacher_id' : 'studentId'"
              :rules="[{ required: true, message: activeTab === 'teacher' ? '请输入学工号' : '请输入学号', trigger: ['blur', 'change'] }]"
            >
              <el-input
                :value="activeTab === 'teacher' ? addItem.teacher_id : addItem.studentId"
                @input="value => (activeTab === 'teacher' ? (addItem.teacher_id = value) : (addItem.studentId = value))"
                :placeholder="activeTab === 'teacher' ? '请输入学工号' : '请输入学号'"
              ></el-input>
            </el-form-item>
          </el-col>
          
          <el-col :span="24">
            <el-form-item label="姓名：" prop="name" :rules="[{ required: true, message: '请输入姓名', trigger: ['blur','change'] }]">
              <el-input v-model="addItem.name" placeholder="请输入姓名"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="性别：" prop="gender" :rules="[{ required: true, message: '请选择性别', trigger: ['blur','change'] }]">
              <el-select v-model="addItem.gender" placeholder="请选择性别" style="width: 360px">
                <el-option
                  v-for="option in genderOptions"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24" v-if="activeTab ==='student'">
            <el-form-item label="入学年份：" prop="enrollmentYear" :rules="[{ required: true, message: '请输入入学年份', trigger: ['blur','change' ]}]">
              <el-input v-model="addItem.enrollmentYear" placeholder="请输入入学年份(格式：xxxx)"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="专业：" prop="majorName" :rules="[{ required: true, message: '请选择专业', trigger: ['blur','change'] }]">
              <el-select v-model="addItem.majorName" filterable placeholder="请选择专业" style="width: 360px">
                <el-option
                v-for="major in majors"
                :key="major.majorId"
                :label="major.majorName"
                :value="major.majorName"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item 
              label="出生日期：" 
              :prop="activeTab === 'teacher' ? 'birth_date' : 'birthDate'" 
              :rules="[{ required: true, message: '请输入出生日期', trigger: ['blur','change'] }]"
            >
              <el-input
                type="date"
                :value="activeTab === 'teacher' ? addItem.birth_date : addItem.birthDate"
                @input="value => (activeTab === 'teacher' ? (addItem.birth_date = value) : (addItem.birthDate = value))"
                placeholder="请输入出生日期（格式：xxxx-xx-xx）"
              ></el-input>
            </el-form-item>

          </el-col>
          <el-col :span="24">
            <el-form-item label="联系方式：" prop="contact" :rules="[
                                                                      { 
                                                                        required: true, 
                                                                        message: '请输入联系方式', 
                                                                        trigger: ['blur', 'change']
                                                                      },
                                                                      {
                                                                        pattern: /^1[3-9]\d{9}$/,
                                                                        message: '请输入有效的11位手机号',
                                                                        trigger: ['blur', 'change']
                                                                      }
                                                                    ]">
              <el-input v-model="addItem.contact" maxlength="11" placeholder="请输入联系方式"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="密码：" prop="password" >
              <el-input v-model="addItem.password" placeholder="请设置初始密码"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddConfirm">确认</el-button>
      </span>
    </el-dialog>

  </el-container>
</template>

<script>
import {getTecherAccount,getStudentAccount,getMajorList,addAccount,editAccount,deleteAccount,uploadAccount} from "@/api/manageUser";
export default {
  data() {
    return {
      activeTab: "teacher", // 当前选中的 tab (老师 or 学生)
      inputSearchQuery: "",
      searchQuery: "", // 搜索框的输入内容
      currentPage: 1, // 当前页
      pageSize: 7, // 每页显示条数
      dialogVisible: false, // 控制修改对话框的显示
      addDialogVisible: false, // 控制新增对话框的显示
      editItem: {}, // 被编辑的项
      editItemGenderDisplay: "",//显示的性别（后端传过来的数据为0/1，方便转换）
      addItem: { // 新增的项
        teacher_id: "",
        studentId: "",
        name: "",
        gender: null,
        birthDate: "",
        birth_date:"",//后端对于学生和教师传过来的数据不一样，因此设置两个
        enrollmentYear: "",
        password: "",
        contact: "",
        majorName: ""
      },
      itemToDelete: null, // 被删除的项
      teachers: [],
      students: [],
      majors: [],
    };
  },
  computed: {
    placeholderText() {
      return this.activeTab === 'teacher' ? '输入学工号或姓名搜索' : '输入学号或姓名搜索';
    },
    filteredData() {
      // 根据当前 tab 和搜索内容过滤数据
      let data = this.activeTab === "teacher" ? this.teachers : this.students;
      
      if(this.activeTab === "teacher") {
        if(this.inputSearchQuery === '') {
          data = data.filter(item =>
              item.teacher_id.includes(this.inputSearchQuery) ||
              item.name.includes(this.inputSearchQuery)
            );
        } else if(this.searchQuery === this.inputSearchQuery){
          data = data.filter(item =>
            item.teacher_id.includes(this.searchQuery) ||
            item.name.includes(this.searchQuery)
          );
        }  
      } else {
        if(this.inputSearchQuery === '') {
          data = data.filter(item =>
              item.studentId.includes(this.inputSearchQuery) ||
              item.name.includes(this.inputSearchQuery)
            );
        } else if(this.searchQuery === this.inputSearchQuery){
          data = data.filter(item =>
            item.studentId.includes(this.searchQuery) ||
            item.name.includes(this.searchQuery)
          );
        }
      }
      return data;
    },
    paginatedData() {
      // 分页
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return this.filteredData.slice(start, end);
    },
    genderOptions() {
      return [
        { label: '女', value: '女' },
        { label: '男', value: '男' }
      ]
    }
  },

  methods: {
    handleSearch() {
      this.searchQuery = this.inputSearchQuery.trim();
      this.currentPage = 1;
    },
    resetSearchQuery() {
      this.inputSearchQuery = '';
      this.searchQuery = '';
    },
    async fetchMajor() {
      try {  
        const response = await getMajorList();
          if (response.status === 200 && response.data.code === 1) {
            this.majors = response.data.data;
            console.log(this.majors);
          } else {
            console.error('获取数据失败:', response);
            this.$message({
              type: 'error',
              message: '从后端获取科目失败，请检查网络或联系管理员',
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
            if (!response.data.data) {
              this.teachers = [];
              this.$message({
                type: 'info',
                message: '未添加任何教师账号',
              });
            } else {
              this.teachers = response.data.data;
            }
            console.log(this.teachers);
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
    async fetchStudent() {
      try {
        const response = await getStudentAccount();
        if (response.status === 200 && response.data.code === 1) {
          if (!response.data.data) {
              this.students = [];
              this.$message({
                type: 'info',
                message: '未添加任何学生账号',
              });
          } else {
            this.students = response.data.data;
          }
          console.log(this.students); 
        } else {
          console.error('获取数据失败:', response);
          this.$message({
            type: 'error',
            message: '从后端获取学生失败，请检查网络或联系管理员',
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
    handleTabClick(tab) {
      // tab 点击切换
      this.currentPage = 1; // 切换 Tab 时重置到第一页
      if (tab.name === 'teacher' && !this.teachers.length) {
        this.fetchTeacher(); // 如果教师数据为空，重新加载教师数据
      } else if (tab.name === 'student' && !this.students.length) {
        this.fetchStudent(); // 如果学生数据为空，重新加载学生数据
      }
      console.log(tab.name);
    },
    handleAdd() {
      //初始化新增项
      this.addItem.teacher_id = "";
      this.addItem.studentId = "";
      this.addItem.name = "";
      this.addItem.gender = null;
      this.addItem.birthDate = "";
      this.addItem.birth_date = "";
      this.addItem.enrollmentYear = "";
      this.addItem.majorName = "";
      this.addItem.contact = "";
      this.addItem.password = ""
      this.addDialogVisible = true;
      this.$nextTick(() => {
        this.$refs.addForm.resetFields();
      });
    },
    handleAddConfirm() {
      this.$refs.addForm.validate((valid) => {
        if (valid) {
          const isTeacher = this.activeTab === 'teacher'; 
          const name = this.addItem.name;
          const gender = this.addItem.gender === '女' ? 1 : 0; 
          const contact = this.addItem.contact;
          const password = this.addItem.password;
          const majorName = this.addItem.majorName;

          let url = '';
          let addedAccountInfo = {};

          if (isTeacher) {
            url = '/add-teacher-account'; 
            addedAccountInfo = {
              teacherId: this.addItem.teacher_id,
              name: name,
              gender: gender,
              majorName: majorName,
              birthDate: this.addItem.birth_date,
              contact: contact,
              password: password
            };
          } else {
            url = '/add-student-account'; 
            addedAccountInfo = {
              studentId: this.addItem.studentId,
              name: name,
              gender: gender,
              enrollmentYear: this.addItem.enrollmentYear,
              birthDate: this.addItem.birthDate,
              majorName: majorName,
              contact: contact,
              password: password
            };
          }

          addAccount(url, addedAccountInfo).then(response => {
            if (response.status === 200 && response.data.code === 1) {
              if (isTeacher) {
                this.teachers = response.data.data;
              } else {
                this.students = response.data.data;
              }
              this.$message({
                type: 'success',
                message: isTeacher?'老师账号添加成功' :'学生账号添加成功'
              });
              this.addDialogVisible = false;
            } else {
              console.error('添加账号失败:', response);
              this.$message({
                type: 'error',
                message: isTeacher?'老师账号添加失败，该账号已存在' :'学生账号添加失败，该账号已存在'
              });
            }
          }).catch(error => {
            console.error('请求出错:', error);
            this.$message({
              type: 'error',
              message: isTeacher?'老师账号添加出现网络问题，请检查网络或联系管理员' :'学生账号添加出现网络问题，请检查网络或联系管理员'
            });
          });
        }
      });
    },
    handleEdit(item) {
      this.editItem = { ...item };
      this.editItemGenderDisplay = this.editItem.gender ? '女' : '男';
      this.dialogVisible = true;
    },
    handleSave() {
      this.$refs.editForm.validate((valid) => {
        if (valid) {

          const isTeacher = this.activeTab === 'teacher'; // 判断当前是老师还是学生
          this.editItem.gender = this.editItemGenderDisplay === '女'?1:0;
          const name = this.editItem.name;
          const gender = this.editItem.gender;
          const contact = this.editItem.contact;
          const password = this.editItem.password;
          const majorName = this.editItem.majorName;

          let url = '';
          let editAccountInfo = {};

          if (isTeacher) {
            url = '/change-teacher-account'; // 假设老师更新接口地址，根据实际调整
            editAccountInfo = {
              teacherId: this.editItem.teacher_id,
              name: name,
              gender: gender,
              majorName: majorName,
              birthDate: this.editItem.birth_date,
              contact: contact,
              password: password
            };
          } else {
            url = '/change-student-account'; 
            editAccountInfo = {
              studentId: this.editItem.studentId,
              name: name,
              gender: gender,
              enrollmentYear: this.editItem.enrollmentYear,
              birthDate: this.editItem.birthDate,
              majorName: majorName,
              contact: contact,
              password: password
            };
          }
          console.log(editAccountInfo)

          editAccount(url, editAccountInfo).then(response => {
            if (response.status === 200 && response.data.code === 1) {
              if (isTeacher) {
                const index = this.teachers.findIndex(item => item.teacher_id === this.editItem.teacher_id);
                if (index !== -1) {
                  this.teachers.splice(index, 1, { ...this.editItem });
                }
              } else {
                const index = this.students.findIndex(item => item.studentId === this.editItem.studentId);
                if (index !== -1) {
                  this.students.splice(index, 1, { ...this.editItem });
                }
              }
              this.$message({
                type: 'success',
                message: isTeacher?'老师信息修改成功' :'学生信息修改成功'
              });
              this.dialogVisible = false;
            } else {
              console.error('修改信息失败:', response);
              this.$message({
                type: 'error',
                message: isTeacher?'老师信息修改失败，请检查网络或检查输入格式' :'学生信息修改失败，请检查网络或检查输入格式'
              });
            }
          }).catch(error => {
            console.error('请求出错:', error);
            this.$message({
              type: 'error',
              message: '填入信息格式不对，请检查'
            });
          });
        }
      });
    },
    async deleteAccount(row) {
      this.$confirm(`此操作将永久删除该${this.activeTab === "teacher" ? '教师' : '学生'}账号 "${row.name}"(Id:${this.activeTab === "teacher" ? row.teacher_id : row.studentId})${this.activeTab === "teacher" ? '及其下班级' : ''}，是否继续?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(async () => {
        try {
          let deleteAccountInfo = {
            userType: this.activeTab === "teacher" ? '教师' : '学生',
            userId: this.activeTab === "teacher" ? row.teacher_id : row.studentId
          };
          const response = await deleteAccount('/delete-account', deleteAccountInfo); 
          if (response.status === 200 && response.data.code === 1) {
            // 更新列表
            if (this.activeTab === "teacher") {
              this.teachers = this.teachers.filter(teacherItem => teacherItem.teacher_id !== row.teacher_id);
            } else {
              this.students = this.students.filter(studentItem => studentItem.studentId !== row.studentId);
            }
            this.$message({
              type: 'success',
              message: '删除成功!'
            });
          } else {
            console.error('非预期的响应:', response);
            this.$message({
              type: 'error',
              message: `删除${this.activeTab === "teacher" ? '教师' : '学生'}失败，状态码: ${response.status}, 错误码: ${response.data.code}`
            });
          }
        } catch (error) {
          console.error('删除请求出错:', error);
          if (error.response) {
            console.log('删除请求错误详细信息:', error.response);
            this.$message({
              type: 'error',
              message: `删除请求失败，状态码: ${error.response.status}, 错误信息: ${error.response.data.msg || '未知错误'}`
            });
          } else {
            this.$message({
              type: 'error',
              message: '网络错误或请求未发送。'
            });
          }
        }
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },

    handlePageChange(page) {
      this.currentPage = page;
    },
    handleSizeChange(size) {
      this.pageSize = size;
    },
    async handleUpload(file) {
      console.log(file);
      const formData = new FormData();
      formData.append('file', file.raw);     

      var config;    
      if (this.activeTab === 'teacher') {
        config = {
          url: '/add-teacher-list',
          data: formData
        };
      } else if (this.activeTab ==='student') {
        config = {
          url: '/add-student-list',
          data: formData
        };
      }

      try {
        const response = await uploadAccount(config);
        if (response.status === 200 && response.data.code === 1 ) {
          if (this.activeTab === 'teacher') {
            this.teachers = response.data.data;
          } else {
            this.fetchStudent();
          }
          this.currentPage = 1;
          
          this.$message.success('文件上传成功，数据批量导入成功！');
        } else {
          console.error('上传成功但业务逻辑处理失败，响应信息:', response);
          this.$message({
          type: 'error',
          message: "账号已存在或不匹配，请检查后导入"
        });
        }
      } catch (error) {
        console.error('请求出错:', error);
        this.$message({
          type: 'error',
          message: '班级文件导入出现网络问题，请检查网络或联系管理员'
        });
      }
    },
  },
  mounted() {
    this.fetchTeacher();
    this.fetchStudent();
    this.fetchMajor();
  }
};
</script>

<style scoped>
.upload-demo i {
  margin-right: 5px;
}
.el-pagination {
  position: fixed;
  top: 90%;
  left: 60%;
  transform: translateX(-50%);
}
</style>
