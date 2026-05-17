import request from '@/utils/request'

export function createDialogAPI(userId, userType) {
    return request({
        url: '/dialogues/new',
        method: 'POST',
        params: {userId, userType},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}


export function login(userId, password,userType) {
    const params = {
        userId,
        password,
        userType
    }
    return request({
        url: '/login',
        method: 'Get',
        /* 应传入params类型 */
        params: params,
        // data: data,
        headers: {
            isToken: false
        }
    })
}

export function getDialogues(userId, userType){
    return request({
        url: '/dialogues/get-dialogues',
        method: 'GET',
        params: {userId, userType},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function dialoguesHistory(userId, userType,dialogueId){
    return request({
        url: '/dialogues/history',
        method: 'GET',
        params: {userId, userType,dialogueId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function logOut() {
    return request({
        url: '/logout',
        method: 'delete',
    })
}

export function deleteDialogueAPI(userId, userType,dialogueId){
    return request({
        url: '/dialogues/delete',
        method: 'DELETE',
        params: {userId, userType,dialogueId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function changePassword(userId, userType,oldPassword,newPassword){
    return request({
        url: '/change-password',
        method: 'PUT',
        params: {userId, userType,oldPassword,newPassword},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getInfo( userId, userType) {
    const params = {
        userId,
        userType
    }
    return request({
        url: '/get-info',
        method: 'Get',
        params:params,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

//获取考试列表
export function getExamList(userId) {
    return request({
        url: '/get-exam-list',
        method: 'GET',
        params: {userId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getCompletedDetails(userId,examId){
    return request({
        url: '/student/exam/completed-details',
        method: 'GET',
        params: {userId,examId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getExamInfo(examId) {
    return request({
        url: '/get-exam-info',
        method: 'GET',
        params: {examId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}



export function getExamResult(userId,examId){
    return request({
        url: '/get-exam-result',
        method: 'GET',
        params: {userId,examId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getIncompletedDetails(userId, examId)
{
    return request({
        url: '/student/exam/incomplete-details',
        method: 'GET',
        params: {userId, examId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}


export function upload(userId, userType,formData){
    return request({
        url: '/modify-avatar',
        method: 'POST',
        params: {userId, userType},
        data: formData,
        headers: {
            'Content-Type': 'multipart/form-data',
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function modifyUserInfo(userId, userType,contacts){
    return request({
        url: '/modify-user-info',
        method: 'PUT',
        params: {userId, userType,contacts},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}


export function getWrongSet(userId){
    return request({
        url: '/get-wrong-set',
        method: 'POST',
        params: {userId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function  getQuestionBank(userId){
    return request({
        url: '/get-question-bank',
        method: 'GET',
        params: {userId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}


export function getQuestionBankInfo(userId,questionTypeId){
    return request({
        url: '/get-question-bank-info',
        method: 'GET',
        params: {userId,questionTypeId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}


export function updateTrainingRecord(userId,questionTypeId,questionId,diagonsisAnswer,prescriptionAnswer){
    return request({
        url: '/update-training-record',
        method: 'GET',
        params: {userId,questionTypeId,questionId,diagonsisAnswer,prescriptionAnswer},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}


export function getPhone(userId, userType){
    return request({
        url: '/get-phone',
        method: 'GET',
        params: {userId, userType},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getVerifyCode(userType,userId,phoneNumber){
    return request({
        url: '/get-verify-code',
        method: 'GET',
        params: {userType,userId,phoneNumber},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function confirmCode(userType,userId,phoneNumber,code){
    return request({
        url: '/verify',
        method: 'GET',
        params: {userType,userId,phoneNumber,code},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function modifyPassword(userId,userType,newPassword){
    return request({
        url: '/modify-password',
        method: 'PUT',
        params: {userId,userType,newPassword},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}


export function submitExam(answers,startExamTime,endExamTime,examId,userId){
    return request({
        url: '/submit-exam',
        method: 'POST',
        params: {startExamTime,endExamTime,examId,userId},
        data: answers,
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function submitTrainingRecord(userId,questionTypeId,questionId,diagonsisAnswer,prescriptionAnswer){
    return request({
        url: '/submit-training-record',
        method: 'GET',
        params: {userId,questionTypeId,questionId,diagonsisAnswer,prescriptionAnswer},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}

export function getExamAnalyse(userId,examId){
    return request({
        url: '/get-comment',
        method: 'GET',
        params: {userId,examId},
        headers: {
            'TOKEN': 'Bearer ${sessionStorage.getItem("token")}',
            isToken: true
        }
    })
}




