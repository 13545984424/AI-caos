<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>超市管理系统</h2>
        <p>Supermarket Management System</p>
      </div>

      <el-tabs v-model="activeTab" class="login-tabs">
        <el-tab-pane label="员工登录" name="user">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
          >
            <el-form-item prop="roleId">
              <el-select v-model="loginForm.roleId" placeholder="请选择角色" size="large" style="width: 100%">
                <el-option
                  v-for="role in roleList"
                  :key="role.roleId"
                  :label="role.roleName"
                  :value="role.roleId"
                />
              </el-select>
            </el-form-item>
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                prefix-icon="User"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                class="login-button"
                @click="handleLogin"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="会员注册" name="member">
          <el-form
            ref="memberFormRef"
            :model="memberForm"
            :rules="memberRules"
            class="login-form"
          >
            <el-form-item prop="phone">
              <el-input
                v-model="memberForm.phone"
                placeholder="请输入手机号"
                prefix-icon="Phone"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="memberName">
              <el-input
                v-model="memberForm.memberName"
                placeholder="请输入姓名"
                prefix-icon="UserFilled"
                size="large"
              />
            </el-form-item>
            <el-form-item>
              <div class="member-benefit">
                <el-icon><Present /></el-icon>
                <span>注册即送100积分</span>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                class="login-button"
                @click="handleMemberRegister"
              >
                注册会员
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="login-footer">
        <el-link type="primary" @click="activeTab = 'user'" v-if="activeTab === 'member'">
          员工登录入口
        </el-link>
        <el-link type="primary" @click="activeTab = 'member'" v-else>
          会员注册入口
        </el-link>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userAPI, memberAPI } from '../utils/api'
import { Present } from '@element-plus/icons-vue'

export default {
  name: 'Login',
  components: {
    Present
  },
  setup() {
    const router = useRouter()
    const loginFormRef = ref(null)
    const memberFormRef = ref(null)
    const loading = ref(false)
    const activeTab = ref('user')
    const roleList = ref([])

    const loginForm = reactive({
      username: '',
      password: '',
      roleId: null
    })

    const memberForm = reactive({
      phone: '',
      memberName: ''
    })

    const loginRules = {
      roleId: [
        { required: true, message: '请选择角色', trigger: 'change' }
      ],
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
      ]
    }

    const memberRules = {
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
      ],
      memberName: [
        { required: true, message: '请输入姓名', trigger: 'blur' }
      ]
    }

    const loadRoles = async () => {
      try {
        const res = await userAPI.getRoles()
        roleList.value = res.data.filter(role => role.roleId !== 5)
      } catch (error) {
        console.error('加载角色列表失败:', error)
      }
    }

    const handleLogin = async () => {
      if (!loginFormRef.value) return

      await loginFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            const res = await userAPI.login(loginForm)
            if (res.code === 200 || res.code === 0) {
              localStorage.setItem('token', res.data.token)
              localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
              if (res.data.permissions) {
                localStorage.setItem('permissions', JSON.stringify(res.data.permissions))
              } else {
                localStorage.setItem('permissions', '[]')
              }
              ElMessage.success('登录成功')
              window.location.href = '/dashboard'
            } else {
              ElMessage.error(res.message || '登录失败')
            }
          } catch (error) {
            console.error('登录错误:', error)
            ElMessage.error(error.message || '登录失败，请检查用户名、密码和角色选择')
          } finally {
            loading.value = false
          }
        }
      })
    }

    const handleMemberRegister = async () => {
      if (!memberFormRef.value) return

      await memberFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            const res = await memberAPI.register(memberForm)
            if (res.code === 200 || res.code === 0) {
              ElMessage.success('会员注册成功！您的会员卡号：' + res.data.memberCard)
              activeTab.value = 'user'
              memberForm.phone = ''
              memberForm.memberName = ''
            } else {
              ElMessage.error(res.message || '注册失败')
            }
          } catch (error) {
            console.error('注册错误:', error)
            ElMessage.error(error.message || '注册失败，该手机号可能已注册')
          } finally {
            loading.value = false
          }
        }
      })
    }

    onMounted(() => {
      loadRoles()
    })

    return {
      loginFormRef,
      memberFormRef,
      loading,
      activeTab,
      roleList,
      loginForm,
      memberForm,
      loginRules,
      memberRules,
      handleLogin,
      handleMemberRegister
    }
  }
}
</script>

<style scoped>
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 420px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  color: #003366;
  margin: 0 0 10px 0;
  font-size: 28px;
  font-weight: bold;
}

.login-header p {
  color: #606266;
  margin: 0;
  font-size: 14px;
}

.login-tabs {
  margin-top: 20px;
}

.login-form {
  margin-top: 20px;
}

.login-button {
  width: 100%;
}

.login-footer {
  margin-top: 20px;
  text-align: center;
}

.member-benefit {
  width: 100%;
  padding: 10px;
  background: #f0f9eb;
  border-radius: 4px;
  color: #67c23a;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.member-benefit span {
  font-size: 14px;
}
</style>