<template>
  <div class="activity-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>活动管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>添加活动
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索活动名称或描述"
          style="width: 300px"
          @keyup.enter="loadActivityList"
        >
          <template #append>
            <el-button type="primary" @click="loadActivityList">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>

      <el-table :data="activityList" style="width: 100%; margin-top: 20px" border>
        <el-table-column prop="activityId" label="活动ID" width="100"></el-table-column>
        <el-table-column prop="activityName" label="活动名称" width="150"></el-table-column>
        <el-table-column prop="activityType" label="活动类型" width="120">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.activityType)">
              {{ getTypeText(scope.row.activityType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="discountValue" label="折扣/积分" width="100">
          <template #default="scope">
            <span v-if="scope.row.activityType === 'discount'">
              {{ (scope.row.discountValue * 10).toFixed(1) }}折
            </span>
            <span v-else-if="scope.row.activityType === 'points'">
              {{ scope.row.discountValue }}倍
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="门槛金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.threshold || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160"></el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160"></el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="活动描述"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="showEditDialog(scope.row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button
              :type="scope.row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="toggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" size="small" @click="deleteActivity(scope.row)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; text-align: right"
        @size-change="loadActivityList"
        @current-change="loadActivityList"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form :model="activityForm" :rules="activityRules" ref="formRef" label-width="100px">
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="activityForm.activityName" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型" prop="activityType">
          <el-select v-model="activityForm.activityType" placeholder="请选择活动类型" style="width: 100%">
            <el-option label="折扣活动" value="discount" />
            <el-option label="积分加倍" value="points" />
            <el-option label="赠品活动" value="gift" />
          </el-select>
        </el-form-item>
        <el-form-item label="折扣值" prop="discountValue" v-if="activityForm.activityType === 'discount'">
          <el-input-number
            v-model="activityForm.discountValue"
            :min="0.1"
            :max="1"
            :step="0.1"
            :precision="2"
            style="width: 100%"
          />
          <div class="form-tip">输入0-1之间的小数，如0.8表示8折</div>
        </el-form-item>
        <el-form-item label="积分倍数" prop="discountValue" v-if="activityForm.activityType === 'points'">
          <el-input-number
            v-model="activityForm.discountValue"
            :min="1"
            :max="10"
            :step="1"
            style="width: 100%"
          />
          <div class="form-tip">输入整数倍数，如2表示双倍积分</div>
        </el-form-item>
        <el-form-item label="门槛金额" prop="threshold">
          <el-input-number
            v-model="activityForm.threshold"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
          <div class="form-tip">消费达到此金额才可参与活动，0表示无门槛</div>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="activityForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="activityForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="活动描述" prop="description">
          <el-input
            v-model="activityForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入活动描述"
          />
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
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { activityAPI } from '../utils/api'

export default {
  name: 'Activity',
  components: {
    Plus,
    Search,
    Edit,
    Delete
  },
  setup() {
    const activityList = ref([])
    const searchKeyword = ref('')
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const dialogVisible = ref(false)
    const dialogTitle = ref('')
    const formRef = ref(null)

    const activityForm = reactive({
      activityId: null,
      activityName: '',
      activityType: 'discount',
      discountValue: 0.8,
      threshold: 0,
      startTime: '',
      endTime: '',
      description: '',
      status: 1
    })

    const activityRules = {
      activityName: [
        { required: true, message: '请输入活动名称', trigger: 'blur' }
      ],
      activityType: [
        { required: true, message: '请选择活动类型', trigger: 'change' }
      ],
      startTime: [
        { required: true, message: '请选择开始时间', trigger: 'change' }
      ],
      endTime: [
        { required: true, message: '请选择结束时间', trigger: 'change' }
      ]
    }

    const loadActivityList = async () => {
      try {
        const params = {
          page: currentPage.value,
          pageSize: pageSize.value,
          keyword: searchKeyword.value
        }
        const res = await activityAPI.getList(params)
        activityList.value = res.data.records || []
        total.value = res.data.total || 0
      } catch (error) {
        console.error('加载活动列表失败:', error)
        ElMessage.error('加载活动列表失败')
      }
    }

    const showAddDialog = () => {
      dialogTitle.value = '添加活动'
      resetForm()
      dialogVisible.value = true
    }

    const showEditDialog = (row) => {
      dialogTitle.value = '编辑活动'
      Object.assign(activityForm, {
        activityId: row.activityId,
        activityName: row.activityName,
        activityType: row.activityType,
        discountValue: row.discountValue,
        threshold: row.threshold,
        startTime: row.startTime,
        endTime: row.endTime,
        description: row.description,
        status: row.status
      })
      dialogVisible.value = true
    }

    const resetForm = () => {
      Object.assign(activityForm, {
        activityId: null,
        activityName: '',
        activityType: 'discount',
        discountValue: 0.8,
        threshold: 0,
        startTime: '',
        endTime: '',
        description: '',
        status: 1
      })
    }

    const submitForm = async () => {
      if (!formRef.value) return

      await formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            if (activityForm.activityId) {
              await activityAPI.update(activityForm)
              ElMessage.success('活动更新成功')
            } else {
              await activityAPI.add(activityForm)
              ElMessage.success('活动添加成功')
            }
            dialogVisible.value = false
            loadActivityList()
          } catch (error) {
            console.error('保存活动失败:', error)
            ElMessage.error('保存活动失败')
          }
        }
      })
    }

    const toggleStatus = async (row) => {
      const newStatus = row.status === 1 ? 0 : 1
      const actionText = newStatus === 1 ? '启用' : '禁用'

      try {
        await activityAPI.updateStatus(row.activityId, newStatus)
        ElMessage.success(`活动${actionText}成功`)
        loadActivityList()
      } catch (error) {
        console.error('更新活动状态失败:', error)
        ElMessage.error('更新活动状态失败')
      }
    }

    const deleteActivity = (row) => {
      ElMessageBox.confirm('确定要删除该活动吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await activityAPI.delete(row.activityId)
          ElMessage.success('活动删除成功')
          loadActivityList()
        } catch (error) {
          console.error('删除活动失败:', error)
          ElMessage.error('删除活动失败')
        }
      }).catch(() => {})
    }

    const getTypeText = (type) => {
      const typeMap = {
        'discount': '折扣',
        'points': '积分加倍',
        'gift': '赠品'
      }
      return typeMap[type] || type
    }

    const getTypeTagType = (type) => {
      const typeMap = {
        'discount': 'danger',
        'points': 'success',
        'gift': 'warning'
      }
      return typeMap[type] || 'info'
    }

    onMounted(() => {
      loadActivityList()
    })

    return {
      activityList,
      searchKeyword,
      currentPage,
      pageSize,
      total,
      dialogVisible,
      dialogTitle,
      activityForm,
      activityRules,
      formRef,
      loadActivityList,
      showAddDialog,
      showEditDialog,
      submitForm,
      toggleStatus,
      deleteActivity,
      getTypeText,
      getTypeTagType
    }
  }
}
</script>

<style scoped>
.activity-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  margin-top: 10px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>