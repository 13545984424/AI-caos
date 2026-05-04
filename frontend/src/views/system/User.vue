<template>
  <div class="user-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="dialogVisible = true">
            <el-icon><Plus /></el-icon>添加用户
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.roleId" placeholder="请选择角色">
            <el-option label="全部" value="0"></el-option>
            <el-option
              v-for="item in roles"
              :key="item.roleId"
              :label="item.roleName"
              :value="item.roleId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option label="全部" value="-1"></el-option>
            <el-option label="启用" value="1"></el-option>
            <el-option label="禁用" value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%" class="user-table">
        <el-table-column prop="userId" label="用户ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名" width="150"></el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="120"></el-table-column>
        <el-table-column prop="roleName" label="角色"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              @change="updateStatus(scope.row)"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180"></el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="editUser(scope.row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="success" size="small" @click="resetPassword(scope.row.userId)">
                <el-icon><Refresh /></el-icon>重置密码
              </el-button>
              <el-button type="danger" size="small" @click="deleteUser(scope.row.userId)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色">
            <el-option
              v-for="item in roles"
              :key="item.roleId"
              :label="item.roleName"
              :value="item.roleId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="!form.userId" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="启用" value="1"></el-option>
            <el-option label="禁用" value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Edit, Refresh, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemAPI } from '../../utils/api'

export default {
  name: 'UserManagement',
  components: {
    Plus,
    Search,
    Edit,
    Refresh,
    Delete
  },
  setup() {
    const dialogVisible = ref(false)
    const dialogTitle = ref('添加用户')
    const formRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({
      username: '',
      realName: '',
      roleId: '0',
      status: '-1'
    })

    const form = reactive({
      userId: '',
      username: '',
      realName: '',
      roleId: '',
      password: '',
      status: '1'
    })

    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 50, message: '用户名长度在 3 到 50 个字符', trigger: 'blur' }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' }
      ],
      roleId: [
        { required: true, message: '请选择角色', trigger: 'change' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度至少 6 个字符', trigger: 'blur' }
      ],
      status: [
        { required: true, message: '请选择状态', trigger: 'change' }
      ]
    }

    const roles = ref([])
    const userList = ref([])
    const total = ref(0)

    const paginatedData = computed(() => {
      return userList.value
    })

    const loadRoleList = async () => {
      try {
        const res = await systemAPI.getRoleList({})
        roles.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载角色列表失败', error)
      }
    }

    const loadUserList = async () => {
      try {
        const params = {
          page: currentPage.value,
          pageSize: pageSize.value,
          username: searchForm.username || null,
          realName: searchForm.realName || null,
          roleId: searchForm.roleId === '0' ? null : parseInt(searchForm.roleId),
          status: searchForm.status === '-1' ? null : parseInt(searchForm.status)
        }
        const res = await systemAPI.getUserList(params)
        userList.value = res.data?.records || []
        total.value = res.data?.total || 0
      } catch (error) {
        console.error('加载用户列表失败', error)
      }
    }

    const search = () => {
      currentPage.value = 1
      loadUserList()
    }

    const reset = () => {
      searchForm.username = ''
      searchForm.realName = ''
      searchForm.roleId = '0'
      searchForm.status = '-1'
      currentPage.value = 1
      loadUserList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const editUser = (row) => {
      form.userId = row.userId
      form.username = row.username
      form.realName = row.realName
      form.roleId = row.roleId
      form.status = row.status
      dialogTitle.value = '编辑用户'
      dialogVisible.value = true
    }

    const updateStatus = async (row) => {
      try {
        await systemAPI.updateUser({ userId: row.userId, status: row.status })
        ElMessage.success('用户状态更新成功')
        loadUserList()
      } catch (error) {
        console.error('更新用户状态失败', error)
      }
    }

    const resetPassword = (userId) => {
      ElMessageBox.confirm('确定要重置该用户的密码吗？重置后密码将变为默认密码 123456', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await systemAPI.resetPassword(userId)
          ElMessage.success('密码重置成功')
        } catch (error) {
          console.error('重置密码失败', error)
        }
      }).catch(() => {
      })
    }

    const deleteUser = (userId) => {
      ElMessageBox.confirm('确定要删除该用户吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await systemAPI.deleteUser(userId)
          ElMessage.success('用户删除成功')
          loadUserList()
        } catch (error) {
          console.error('删除用户失败', error)
        }
      }).catch(() => {
      })
    }

    const submitForm = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            const data = {
              username: form.username,
              realName: form.realName,
              roleId: form.roleId,
              status: parseInt(form.status)
            }
            if (form.password) {
              data.password = form.password
            }
            if (form.userId) {
              await systemAPI.updateUser({ userId: form.userId, ...data })
              ElMessage.success('编辑成功')
            } else {
              await systemAPI.addUser(data)
              ElMessage.success('添加成功')
            }
            dialogVisible.value = false
            form.userId = ''
            form.username = ''
            form.realName = ''
            form.roleId = ''
            form.password = ''
            form.status = '1'
            loadUserList()
          } catch (error) {
            console.error('提交表单失败', error)
          }
        }
      })
    }

    onMounted(() => {
      loadRoleList()
      loadUserList()
    })

    return {
      dialogVisible,
      dialogTitle,
      formRef,
      currentPage,
      pageSize,
      searchForm,
      form,
      rules,
      roles,
      total,
      paginatedData,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      editUser,
      updateStatus,
      resetPassword,
      deleteUser,
      submitForm
    }
  }
}
</script>

<style scoped>
.user-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.user-table {
  width: 100%;
}
</style>