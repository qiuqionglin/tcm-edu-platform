import Vue from 'vue'
import VueRouter from 'vue-router'
import { done, start } from '@/utils/nProgress'
import layout from '@/layout'
import LoginView from '../views/LoginView.vue'
import DoctorAq from '@/views/DoctorAq.vue'
import StudentExamManage from '@/views/student/StudentExamManage.vue'
import TeacherExamManage from '@/views/teacher/TeacherExamManage.vue'
import QuestionTest from '@/views/student/QuestionTest.vue'
import WrongQuestions from '@/views/student/WrongQuestions.vue'
import QuestionManage from '@/views/teacher/QuestionManage.vue';
import QuestionBankManage from '@/views/admin/QuestionBankManage.vue';
import AttendExam from '@/views/student/AttendExam.vue'
import CheckPaper from '@/views/student/CheckPaper.vue'
import IncompletedPaper from '@/views/student/IncompletedPaper.vue';
import CompletedPaper from '@/views/student/CompletedPaper.vue';
import ExamAnalysis from '@/views/student/ExamAnalysis.vue';
import PaperManage from '@/views/teacher/PaperManage.vue';
import StatisticAnalyse from '@/views/teacher/StatisticAnalyse.vue';
import ClassManage from '@/views/admin/ClassManage.vue';
import AccountManage from '@/views/admin/AccountManage.vue';
import QuestionTestPaper from "@/views/student/QuestionTestPaper.vue";
import StudentPage from "@/views/admin/StudentPage.vue";
import studentCheckInfo from "@/views/student/studentCheckInfo.vue";
import ExamAnalyse from "@/views/teacher/ExamAnalyse.vue";
import DraftBox from "@/views/teacher/DraftBox.vue";
import CheckExam from "@/views/teacher/CheckExam.vue";
import EditPaper from "@/views/teacher/EditPaper.vue";
import ViewPaper from "@/views/teacher/ViewPaper.vue";
import AdminCheckInfo from "@/views/admin/AdminCheckInfo.vue";
import TeacherCheckInfo from "@/views/teacher/TeacherCheckInfo.vue";
import Forgetpassword from "@/views/ForgetPasswordPage.vue";
import ModifyPassword from "@/views/ModifyPassword.vue";
import GetVerifyCode from "@/views/GetVerifyCode.vue";
import ViewStudentPaper from "@/views/teacher/ViewStudentPaper.vue";
import QuestionBankList from "@/views/student/QuestionBankList.vue";
import AfterExam from "@/views/student/AfterExam.vue";

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'login',
    component: LoginView,
    meta: {
      isAuth: false, // 是否需要登录才可以访问
    }
  },
  {
    path: '/doctor_aq',
    component: layout,
    children: [
      {
        path: '',
        name: 'doctor_aq',
        component: DoctorAq,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/student_exam_manage',
    component: layout,
    children: [
      {
        path: '',
        name: 'student_exam_manage',
        component: StudentExamManage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/teacher_exam_manage',
    component: layout,
    children: [
      {
        path: '',
        name: 'teacher_exam_manage',
        component: TeacherExamManage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/question_test',
    component: layout,
    children: [
      {
        path: '',
        name: 'question_test',
        component: QuestionTest,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/wrong_questions',
    component: layout,
    children: [
      {
        path: '',
        name: 'wrong_questions',
        component: WrongQuestions,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/question_manage',
    component: layout,
    children: [
      {
        path: '',
        name: 'question_manage',
        component: QuestionManage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/question_bank_manage',
    component: layout,
    children: [
      {
        path: '',
        name: 'question_bank_manage',
        component: QuestionBankManage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/attend_exam',
    name: 'attend_exam',
    component:AttendExam,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/check_paper',
    name: 'check_paper',
    component: CheckPaper,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/incompletedpaper',
    name: 'incompletedpaper',
    component: IncompletedPaper,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/completedpaper',
    name: 'completedpaper',
    component: CompletedPaper,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/examanalysis',
    name: 'examanalysis',
    component: ExamAnalysis,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/paper_manage',
    component: layout,
    children: [
      {
        path: '',
        name: 'paper_manage',
        component: PaperManage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/edit_paper',
    name: 'edit_paper',
    component: EditPaper,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/check_exam',
    name: 'check_exam',
    component: CheckExam,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/draft_box',
    component: layout,
    children: [
      {
        path: '',
        name: 'draft_box',
        component: DraftBox,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/exam_analyse',
    name: 'exam_analyse',
    component: ExamAnalyse,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/view_paper',
    name: 'view_paper',
    component: ViewPaper,
    meta: {
      isAuth: true,
    }
  },{
    path: '/view_student_paper',
    name: 'view_student_paper',
    component: ViewStudentPaper,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/statistic_analyse',
    component: layout,
    children: [
      {
        path: '',
        name: 'statistic_analyse',
        component: StatisticAnalyse,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/class_manage',
    component: layout,
    children: [
      {
        path: '',
        name: 'class_manage',
        component: ClassManage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/account_manage',
    component: layout,
    children: [
      {
        path: '',
        name: 'account_manage',
        component: AccountManage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/question_test_paper',
    name: 'question_test_paper',
    component: QuestionTestPaper,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/studentPage',
    component: layout,
    children: [
      {
        path: '',
        name: 'studentPage',
        component: StudentPage,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path: '/studentcheckInfo',
    name: 'studentcheckInfo',
    component: studentCheckInfo,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/AdminCheckInfo',
    name: 'AdminCheckInfo',
    component: AdminCheckInfo,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/TeacherCheckInfo',
    name: 'TeacherCheckInfo',
    component: TeacherCheckInfo,
    meta: {
      isAuth: true,
    }
  },
  {
    path: '/forgetpassword',
    name: 'forgetpassword',
    component: Forgetpassword,
    meta: {
      isAuth: false,
    }
  },
  {
    path:'/modifypassword',
    name:'modifypassword',
    component: ModifyPassword,
    meta: {
      isAuth: false,
    }
  },
  {
    path:'/getverifycode',
    name:'getverifycode',
    component: GetVerifyCode,
    meta: {
      isAuth: false,
    }
  },
  {
    path: '/questionBankList',
    component: layout,
    children: [
      {
        path: '',
        name: 'questionBankList',
        component: QuestionBankList,
        meta: {
          isAuth: true,
        }
      }
    ]
  },
  {
    path:'/afterExam',
    name:'afterExam',
    component: AfterExam,
    meta: {
      isAuth: true,
    }
  }
]



const router = new VueRouter({
  mode: 'hash',
  routes: routes
})


// 全局路由守卫
router.beforeEach((to, from, next) => {
  start();
  if (to.meta.isAuth) {
    if (sessionStorage.getItem('token') != null) {
      next(); // 放行
    } else {
      alert('您还没有登录！');
      next('/')
      done();
    }
  } else {
    next();
  }
})

router.afterEach(() => {
  done();
})

export default router