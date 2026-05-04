<template>
  <div class="role-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>添加角色
          </el-button>
        </div>
      </template>

      <el-table :data="roleList" style="width: 100%" border v-loading="loading">
        <el-table-column prop="roleId" label="角色ID" width="100"></el-table-column>
        <el-table-column prop="roleName" label="角色名称" width="150"></el-table-column>
        <el-table-column prop="description" label="角色描述"></el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="showEditDialog(scope.row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="success" size="small" @click="showPermissionDialog(scope.row)">
              <el-icon><Key /></el-icon>权限配置
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="deleteRole(scope.row)"
              :disabled="scope.row.roleId === 1"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      destroy-on-close
    >
      <el-form :model="roleForm" :rules="roleRules" ref="formRef" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input
            v-model="roleForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="permissionDialogVisible"
      title="权限配置"
      width="700px"
      destroy-on-close
    >
      <div class="permission-config" v-loading="permissionLoading">
        <div class="current-role">
          当前角色：<strong>{{ currentRole.roleName }}</strong>
        </div>
        <el-tree
          v-if="permissionTree.length > 0"
          ref="treeRef"
          :data="permissionTree"
          :props="treeProps"
          node-key="permissionId"
          show-checkbox
          default-expand-all
          style="margin-top: 20px"
        />
        <el-empty v-else description="暂无权限数据"></el-empty>
      </div>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPermissions">保存配置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Edit, Delete, Key } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElEmpty } from 'element-plus'
import { roleAPI, permissionAPI } from '../../utils/api'

export default {
  name: 'Role',
  components: {
    Plus,
    Edit,
    Delete,
    Key
  },
  setup() {
    const loading = ref(false)
    const roleList = ref([])
    const dialogVisible = ref(false)
    const dialogTitle = ref('')
    const formRef = ref(null)
    const permissionDialogVisible = ref(false)
    const currentRole = ref({})
    const permissionTree = ref([])
    const treeRef = ref(null)
    const currentPermissions = ref([])
    const permissionLoading = ref(false)

    const roleForm = reactive({
      roleId: null,
      roleName: '',
      description: ''
    })

    const roleRules = {
      roleName: [
        { required: true, message: '请输入角色名称', trigger: 'blur' }
      ]
    }

    const treeProps = {
      children: 'children',
      label: 'permissionName'
    }

    const loadRoleList = async () => {
      loading.value = true
      try {
        const res = await roleAPI.getList()
        roleList.value = res.data || []
      } catch (error) {
        console.error('加载角色列表失败:', error)
        ElMessage.error('加载角色列表失败')
      } finally {
        loading.value = false
      }
    }

    const loadPermissions = async () => {
      permissionLoading.value = true
      try {
        const res = await permissionAPI.getList()
        if (res.data && res.data.length > 0) {
          permissionTree.value = buildTree(res.data)
        } else {
          permissionTree.value = []
        }
      } catch (error) {
        console.error('加载权限列表失败:', error)
        ElMessage.error('加载权限列表失败')
      } finally {
        permissionLoading.value = false
      }
    }

    const buildTree = (permissions) => {
      const map = {}
      const roots = []

      permissions.forEach(perm => {
        map[perm.permissionId] = { ...perm, children: [] }
      })

      permissions.forEach(perm => {
        if (perm.parentId === 0) {
          roots.push(map[perm.permissionId])
        } else if (map[perm.parentId]) {
          map[perm.parentId].children.push(map[perm.permissionId])
        }
      })

      return roots
    }

    const showAddDialog = () => {
      dialogTitle.value = '添加角色'
      resetForm()
      dialogVisible.value = true
    }

    const showEditDialog = (row) => {
      dialogTitle.value = '编辑角色'
      Object.assign(roleForm, {
        roleId: row.roleId,
        roleName: row.roleName,
        description: row.description
      })
      dialogVisible.value = true
    }

    const resetForm = () => {
      Object.assign(roleForm, {
        roleId: null,
        roleName: '',
        description: ''
      })
    }

    const submitForm = async () => {
      if (!formRef.value) return

      await formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            if (roleForm.roleId) {
              await roleAPI.update(roleForm)
              ElMessage.success('角色更新成功')
            } else {
              await roleAPI.add(roleForm)
              ElMessage.success('角色添加成功')
            }
            dialogVisible.value = false
            loadRoleList()
          } catch (error) {
            console.error('保存角色失败:', error)
            ElMessage.error('保存角色失败')
          }
        }
      })
    }

    const showPermissionDialog = async (row) => {
      currentRole.value = row
      permissionDialogVisible.value = true

      if (permissionTree.value.length === 0) {
        await loadPermissions()
      }

      try {
        const res = await roleAPI.getPermissions(row.roleId)
        currentPermissions.value = res.data || []

        setTimeout(() => {
          if (treeRef.value) {
            const checkedKeys = currentPermissions.value.map(p => p.permissionId)
            treeRef.value.setCheckedKeys(checkedKeys)
          }
        }, 100)
      } catch (error) {
        console.error('加载角色权限失败:', error)
        ElMessage.error('加载角色权限失败')
      }
    }

    const submitPermissions = async () => {
      if (!treeRef.value) return

      const checkedNodes = treeRef.value.getCheckedNodes(false, true)
      const permissionIds = checkedNodes.map(node => node.permissionId)

      try {
        await roleAPI.assignPermissions(currentRole.value.roleId, permissionIds)
        ElMessage.success('权限配置保存成功')
        permissionDialogVisible.value = false
      } catch (error) {
        console.error('保存权限配置失败:', error)
        ElMessage.error('保存权限配置失败')
      }
    }

    const deleteRole = (row) => {
      if (row.roleId === 1) {
        ElMessage.warning('系统管理员角色不能删除')
        return
      }

      ElMessageBox.confirm('确定要删除该角色吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await roleAPI.delete(row.roleId)
          ElMessage.success('角色删除成功')
          loadRoleList()
        } catch (error) {
          console.error('删除角色失败:', error)
          ElMessage.error('删除角色失败')
        }
      }).catch(() => {})
    }

    onMounted(() => {
      loadRoleList()
      loadPermissions()
    })

    return {
      loading,
      roleList,
      dialogVisible,
      dialogTitle,
      roleForm,
      roleRules,
      formRef,
      permissionDialogVisible,
      permissionLoading,
      currentRole,
      permissionTree,
      treeProps,
      treeRef,
      loadRoleList,
      loadPermissions,
      showAddDialog,
      showEditDialog,
      submitForm,
      showPermissionDialog,
      submitPermissions,
      deleteRole
    }
  }
}
</script>

<style scoped>
.role-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.permission-config {
  padding: 10px;
}

.current-role {
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 10px;
}
</style>