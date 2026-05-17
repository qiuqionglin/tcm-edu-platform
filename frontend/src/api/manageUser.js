import request from '@/utils/request'

// export function add(data) {
//     return request({
//         url: '/admin/add',
//         method: 'POST',
//         data: data,
//         headers: {
//             'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
//             isToken: true
//         }
//     })
// }

// export function changeRole(data) {
//     return request({
//         url: '/admin/update/role',
//         method: 'PUT',
//         data: data,
//         headers: {
//             'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
//             isToken: true
//         }
//     })
// }

// export function deleteUser(data) {
//     return request({
//         url: '/admin/delete',
//         method: 'DELETE',
//         params: {
//             ids: data
//         },
//         headers: {
//             'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
//             isToken: true
//         }
//     })
// }
/*
 * 个人信息相关接口
 */


/* 获取用户信息 */
export function getInfo(userId, userType) {
    const userInfo = {
        userId,
        userType
    }
    return request({
        url: '/get-info',
        method: 'GET',
        params:userInfo,
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}


/* 更换头像 */
export function upload(userId, userType,avatarAddress){
    const userInfo = {
        userId,
        userType
    }
    return request({
        url: '/modify-avatar',
        method: 'POST',
        params: userInfo,
        data: avatarAddress,
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}


/* 
 *  账号管理部分 
 */

/* 获取教师账号列表 */
export function getTecherAccount() {
    return request({
        url: '/get-teacher-info',
        method: 'GET',
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}


/* 获取学生账号列表 */
export function getStudentAccount() {
    return request({
        url: '/get-student-info',
        method: 'GET',
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}


/* 获取专业列表 */
export function getMajorList() {
    return request({
        url: '/get-major-list',
        method: 'GET',
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}

/* 新增账号 */
export function addAccount(URL, newAccountInfo) {
    const url = URL;

    return request({
        url: url,
        method: 'POST',
        data: newAccountInfo, 
        headers: {
            'Content-Type': 'application/json', // 显式设置为 JSON
            'TOKEN': `Bearer ${sessionStorage.getItem("token")}`,
            isToken: true
        }
    });
}



/* 修改账号 */
export function editAccount(URL, editAccountInfo) {
    const url = URL;

    return request({
        url: url,
        method: 'PUT',
        data: editAccountInfo, 
        headers: {
            'Content-Type': 'application/json', // 显式设置为 JSON
            'TOKEN': `Bearer ${sessionStorage.getItem("token")}`,
            isToken: true
        }
    });
}

/* 删除账号 */
export function deleteAccount(URL, deleteAccountInfo) {
    const url = URL;

    return request({
        url: url,
        method: 'DELETE',
        data: deleteAccountInfo, 
        headers: {
            'Content-Type': 'application/json', // 显式设置为 JSON
            'TOKEN': `Bearer ${sessionStorage.getItem("token")}`,
            isToken: true
        }
    });
}


/* 导入账号 */
export function uploadAccount(config) {
    const url = config.url;
    const datas = config.data;

    return request({
        url: url,
        method: 'POST',
        data: datas, 
        headers: {
            'Content-Type': 'multipart/form-data',
            'TOKEN': `Bearer ${sessionStorage.getItem("token")}`,
            isToken: true
        }
    });
}



/*
 * 题库管理部分
 */


/* 获取题库类型列表 */
export function getQuestionBankTypeList() {
    return request({
        url: '/get-question-info',
        method: 'GET',
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}

/* 删除题库类型 */
export function deleteQuestionBankType(URL, deleteQuestionBankInfo) {
    const url = URL;

    return request({
        url: url,
        method: 'DELETE',
        data: deleteQuestionBankInfo, 
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded', // 显式设置为 JSON
            'TOKEN': `Bearer ${sessionStorage.getItem("token")}`,
            isToken: true
        }
    });
}


/* 新增题库类型列表 */
export function addQuestionBankType(url) {
    return request({
        url: url,
        method: 'POST',
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}



/* 启停用题库类型列表 */
export function disableOrAbleQuestionBankType(formData) {
    return request({
        url: '/enable/disable-question-banks',
        method: 'PUT',
        data:formData,
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}



/*
 * 班级管理部分
 */


/* 获取班级列表 */
export function getClassList() {
    return request({
        url: '/get-class-info',
        method: 'GET',
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}



/* 新增班级（带导入文件） */
export function addClassWithFile(newClassInfo) {
    return request({
        url: '/upload-excel',
        method: 'POST',
        data: newClassInfo,
        headers: {
            'Content-Type': 'multipart/form-data',
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        },
        
    })
}

/* 新增班级（无导入文件） */
export function addClassWithoutFile(newClassInfo) {
    return request({
        url: '/add-class-not-file',
        method: 'POST',
        data: newClassInfo,
        headers: {
            'Content-Type': 'multipart/form-data',
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        },
        
    })
}


/* 编辑班级 */
export function editClass(editClassInfo) {
    return request({
        url: '/update-class-info',
        method: 'PUT',
        params: editClassInfo,
        headers: {
            'Content-Type': 'application/json',
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        },
        
    })
}


/* 删除班级 */
export function deleteClass(deleteClassInfo) {
    return request({
        url: '/delete-class',
        method: 'DELETE',
        params: deleteClassInfo,
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        },
        
    })
}


/*
 * 班级组成学生页部分
 */


/* 获取班级组成列表 */
export function getClassStudentList(classId) {
    return request({
        url: '/get-class-student',
        method: 'GET',
        params: classId,
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}


/* 添加学生 */
export function addStudentToClass(addedStudentInfo) {
    return request({
        url: '/add-student',
        method: 'GET',
        params: addedStudentInfo,
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        }
    })
}


/* 移除学生 */
export function removeStudent(removedStudentInfo) {
    return request({
        url: '/remove-student',
        method: 'DELETE',
        params: removedStudentInfo,
        headers: {
            'TOKEN': `Bearer ${sessionStorage.getItem('token')}`,
            isToken: true
        },
        
    })
}