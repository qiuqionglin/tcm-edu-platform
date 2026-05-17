import request from '@/utils/request'

/* 获取试题列表 */
export function getQuestions() {
    return request({
        url: '/teacher/questions/get',
        method: 'get',
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 获取试题类型列表 */
export function getQuestionTypeList() {
    return request({
        url: '/get-question-info',
        method: 'GET',
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}

/* 创建试题 */
export const createQuestions = (newQuestion)=>{
    return request.post('/teacher/create-questions', newQuestion);
}

/* 编辑试题 */
export function changeQuestion(newQuestion){
    return request({
        url: '/teacher/questions/change-question',
        method: 'put',
        data: newQuestion,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 删除试题 */
export const deleteQuestion = (questionTypeId, questionId)=>{
    return request.delete(`/teacher/questions/${questionTypeId}/${questionId}`);
}

/* 修改启用状态 */
export function changeState(questionTypeId, questionId) {
    const params = {
        questionTypeId,
        questionId
    }
    return request({
        url: '/teacher/questions/change-use-state',
        method: 'put',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 获取试卷列表 */
export function getPapers(creatorId) {
    const params = {
        creatorId
    }
    return request({
        url: '/teacher/papers/get-paper-list',
        method: 'get',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 创建试卷 */
export const createPaper = (newPaper)=>{
    return request.post('/teacher/papers/create-paper', newPaper);
}

/* 获取试卷试题，预览试卷 */
export function getSpecificPaper(paperId) {
    const params = {
        paperId
    }
    return request({
        url: '/teacher/papers/get',
        method: 'get',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 编辑试卷 */
export const updatePaper = (newPaper)=>{
    return request.put('/teacher/papers/update', newPaper);
}

/* 删除试卷 */
export function deletePaper(paperId) {
    const params = {
        paperId
    }
    return request({
        url: '/teacher/delete-papers',
        method: 'delete',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 获取考试列表 */
export function getAllExams(creatorStaffId) {
    const params = {
        creatorStaffId
    }
    return request({
        url: '/teacher/tests/get-all-test',
        method: 'get',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 创建考试 */
export const createNewExam = (requestExam)=>{
    return request.post('/teacher/tests/create-test', requestExam);
}

export const updateExam = (requestExam)=>{
    return request.put('/teacher/tests/update-test', requestExam);
}

export function getClasses(teacherId) {
    return request({
        url: '/teacher/get-classes',
        method: 'get',
        params: {teacherId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getStudents(teacherId) {
    return request({
        url: '/teacher/get-students',
        method: 'get',
        params: {teacherId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getDraftExams(creatorStaffId) {
    return request({
        url: '/teacher/tests/get-draft',
        method: 'get',
        params: {creatorStaffId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getFinishedExams(creatorStaffId) {
    return request({
        url: '/teacher/tests/get-finished-test',
        method: 'get',
        params: {creatorStaffId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function recycleExam(examId) {
    return request({
        url: '/teacher/tests/publish',
        method: 'get',
        params: {examId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getExamInfo(examId, creatorStaffId) {
    return request({
        url: '/teacher/tests/get-test',
        method: 'get',
        params: {examId, creatorStaffId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export const getExamAllInfo = (params)=>{
    return request.post('/teacher/statistics/get-all', params);
}

export function deleteDraft(examId) {
    const params = {
        examId
    }
    return request({
        url: '/teacher/tests/delete-test',
        method: 'delete',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getClassStudents(classId) {
    return request({
        url: '/get-class-student',
        method: 'get',
        params: {classId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getStudentsDetails(studentId, examId) {
    return request({
        url: '/teacher/statistics/get-personal',
        method: 'get',
        params: {studentId, examId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

/* 修改评分 */
export const changeScores = (requestChangeScore)=>{
    return request.post('/teacher/change-score', requestChangeScore);
}

/* 保存评语 */
export const saveComment = (requestComment)=>{
    return request.post('/teacher/comment', requestComment);
}

export function getInfo(userId, userType) {
    const params = {
        userId,
        userType
    }
    return request({
        url: '/get-info',
        method: 'Get',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function updateInfo(userId, userType, contacts) {
    const params = {
        userId,
        userType,
        contacts
    }
    return request({
        url: '/modify-user-info',
        method: 'put',
        params: params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function uploadAvatar(userId, userType, formData){
    return request({
        url: '/modify-avatar',
        method: 'POST',
        params: {userId, userType},
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}