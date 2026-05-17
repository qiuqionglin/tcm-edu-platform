import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    phone: sessionStorage.getItem('phone')||null,
    role:localStorage.getItem('userRole')||null,
    avatarPath: sessionStorage.getItem('avatarPath') || "",
    userId: sessionStorage.getItem('userId') || '',
    userName: sessionStorage.getItem('userName') || '',
  },
  getters: {
    getRole(state) {
      return state.role;
    },
    getUserId(state) {
      return state.userId;
    },
    getPhone(state) {
      return state.phone;
    }
  },
  mutations: {
    setRole(state, role) {
      state.role = role;
    },
    setAvatarPath(state, avatarPath) {
      state.avatarPath = avatarPath;
      sessionStorage.setItem('avatarPath', avatarPath);
    },
    setUserId(state, userId) {
      state.userId = userId;
      sessionStorage.setItem('userId', userId);
    },
    setUserName(state, userName) {
      state.userName = userName;
      sessionStorage.setItem('userName', userName);
    },
    setPhone(state, phone) {
      state.phone = phone;
      sessionStorage.setItem('phone', phone);
    },
  },
  actions: {
    fetchUserRole({ commit }) {
      const roleFromLocalStorage = localStorage.getItem('userRole');
      if (roleFromLocalStorage) {
        commit('setRole', roleFromLocalStorage);
      } else {
        commit('setRole', 0);  // 设置一个默认值
      }
    },
  },
  modules: {
  }
})
