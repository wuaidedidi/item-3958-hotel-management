import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const isLoggedIn = ref(!!userInfo.value)

  function setUser(user) {
    userInfo.value = user
    isLoggedIn.value = true
    localStorage.setItem('userInfo', JSON.stringify(user))
  }

  function updateUserInfo(data) {
    if (userInfo.value) {
      Object.assign(userInfo.value, data)
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    }
  }

  function logout() {
    userInfo.value = null
    isLoggedIn.value = false
    localStorage.removeItem('userInfo')
  }

  return { userInfo, isLoggedIn, setUser, updateUserInfo, logout }
})
