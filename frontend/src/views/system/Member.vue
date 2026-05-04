<template>
  <div class="member-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>会员管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>添加会员
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="会员名称">
          <el-input v-model="searchForm.memberName" placeholder="请输入会员名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="filteredData" style="width: 100%" border v-loading="loading">
        <el-table-column prop="memberId" label="会员ID" width="80"></el-table-column>
        <el-table-column prop="memberName" label="会员名称" width="120"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="130"></el-table-column>
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="scope">{{ scope.row.gender === 1 ? '男' : '女' }}</template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100"></el-table-column>
        <el-table-column prop="balance" label="余额" width="120">
          <template #default="scope">¥{{ scope.row.balance?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="level" label="等级" width="100"></el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180"></el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="showEditDialog(scope.row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="会员名称" prop="memberName">
          <el-input v-model="form.memberName" placeholder="请输入会员名称"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分" prop="points">
          <el-input-number v-model="form.points" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="余额" prop="balance">
          <el-input-number v-model="form.balance" :min="0" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="等级" prop="level">
          <el-input v-model="form.level" placeholder="请输入等级"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { memberAPI } from '../../utils/api'

export default {
  name: 'Member',
  components: {
    Plus,
    Edit,
    Delete
  },
  setup() {
    const loading = ref(false)
    const memberList = ref([])
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const dialogVisible = ref(false)
    const dialogTitle = ref('添加会员')
    const formRef = ref(null)
    const isEdit = ref(false)

    const searchForm = reactive({
      memberName: '',
      phone: ''
    })

    const form = reactive({
      memberId: null,
      memberName: '',
      phone: '',
      gender: 1,
      points: 0,
      balance: 0,
      level: '普通会员'
    })

    const rules = {
      memberName: [{ required: true, message: '请输入会员名称', trigger: 'blur' }],
      phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
    }

    const filteredData = computed(() => {
      if (!Array.isArray(memberList.value)) {
        return []
      }
      let data = memberList.value
      if (searchForm.memberName) {
        data = data.filter(item => item && item.memberName && item.memberName.includes(searchForm.memberName))
      }
      if (searchForm.phone) {
        data = data.filter(item => item && item.phone && item.phone.includes(searchForm.phone))
      }
      return data
    })

    const loadMemberList = async () => {
      loading.value = true
      try {
        const res = await memberAPI.getList()
        const data = res.data?.records || res.data || []
        memberList.value = Array.isArray(data) ? data : []
        total.value = memberList.value.length
      } catch (error) {
        console.error('加载会员列表失败:', error)
        ElMessage.error('加载会员列表失败')
        memberList.value = []
      } finally {
        loading.value = false
      }
    }

    const search = () => {
      currentPage.value = 1
    }

    const reset = () => {
      searchForm.memberName = ''
      searchForm.phone = ''
      currentPage.value = 1
    }

    const handleSizeChange = (val) => {
      pageSize.value = val
    }

    const handleCurrentChange = (val) => {
      currentPage.value = val
    }

    const showAddDialog = () => {
      isEdit.value = false
      dialogTitle.value = '添加会员'
      form.memberId = null
      form.memberName = ''
      form.phone = ''
      form.gender = 1
      form.points = 0
      form.balance = 0
      form.level = '普通会员'
      dialogVisible.value = true
    }

    const showEditDialog = (row) => {
      isEdit.value = true
      dialogTitle.value = '编辑会员'
      form.memberId = row.memberId
      form.memberName = row.memberName
      form.phone = row.phone
      form.gender = row.gender
      form.points = row.points
      form.balance = row.balance
      form.level = row.level
      dialogVisible.value = true
    }

    const submitForm = async () => {
      if (!formRef.value) return
      await formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            if (isEdit.value) {
              await memberAPI.update(form)
              ElMessage.success('编辑成功')
            } else {
              await memberAPI.add(form)
              ElMessage.success('添加成功')
            }
            dialogVisible.value = false
            loadMemberList()
          } catch (error) {
            console.error('操作失败:', error)
            ElMessage.error('操作失败')
          }
        }
      })
    }

    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该会员吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await memberAPI.delete(row.memberId)
          ElMessage.success('删除成功')
          loadMemberList()
        } catch (error) {
          console.error('删除失败', error)
          ElMessage.error('删除失败')
        }
      }).catch(() => {})
    }

    onMounted(() => {
      loadMemberList()
    })

    return {
      loading,
      memberList,
      currentPage,
      pageSize,
      total,
      searchForm,
      filteredData,
      dialogVisible,
      dialogTitle,
      form,
      rules,
      formRef,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      showAddDialog,
      showEditDialog,
      submitForm,
      handleDelete
    }
  }
}
</script>

<style scoped>
.member-container {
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
</style>