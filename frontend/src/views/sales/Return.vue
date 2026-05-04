<template>
  <div class="return-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>退货管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="退货单号">
          <el-input v-model="searchForm.returnNo" placeholder="请输入退货单号" clearable></el-input>
        </el-form-item>
        <el-form-item label="原订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入原订单号" clearable></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="全部" value=""></el-option>
            <el-option label="待处理" :value="1"></el-option>
            <el-option label="已处理" :value="2"></el-option>
            <el-option label="已拒绝" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="filteredData" style="width: 100%" border v-loading="loading">
        <el-table-column prop="returnId" label="退货ID" width="80"></el-table-column>
        <el-table-column prop="returnNo" label="退货单号" width="180"></el-table-column>
        <el-table-column prop="orderNo" label="原订单号" width="180"></el-table-column>
        <el-table-column prop="memberName" label="会员" width="120"></el-table-column>
        <el-table-column prop="totalAmount" label="退货金额" width="120">
          <template #default="scope">¥{{ scope.row.totalAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="退货原因" min-width="150"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180"></el-table-column>
        <el-table-column prop="handleTime" label="处理时间" width="180"></el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row)">查看</el-button>
            <el-button type="success" size="small" @click="handleApprove(scope.row)" v-if="scope.row.status === 1">通过</el-button>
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

    <!-- 退货详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="退货详情" width="700px">
      <el-descriptions :column="2" border v-if="currentReturn">
        <el-descriptions-item label="退货ID">{{ currentReturn.returnId }}</el-descriptions-item>
        <el-descriptions-item label="退货单号">{{ currentReturn.returnNo }}</el-descriptions-item>
        <el-descriptions-item label="原订单号">{{ currentReturn.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="会员">{{ currentReturn.memberName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="退货金额">¥{{ currentReturn.totalAmount?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentReturn.status)">{{ getStatusText(currentReturn.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="退货原因" :span="2">{{ currentReturn.reason }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentReturn.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentReturn.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理备注" :span="2">{{ currentReturn.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>退货商品明细</el-divider>
      <el-table :data="currentReturn.items" style="width: 100%" v-if="currentReturn.items && currentReturn.items.length > 0">
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="price" label="单价">
          <template #default="scope">¥{{ scope.row.price?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量"></el-table-column>
        <el-table-column prop="subtotal" label="小计">
          <template #default="scope">¥{{ scope.row.subtotal?.toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无退货商品"></el-empty>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { saleAPI } from '../../utils/api'

export default {
  name: 'Return',
  setup() {
    const loading = ref(false)
    const returnList = ref([])
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const detailDialogVisible = ref(false)
    const currentReturn = ref(null)

    const searchForm = reactive({
      returnNo: '',
      orderNo: '',
      status: ''
    })

    const filteredData = computed(() => {
      if (!Array.isArray(returnList.value)) {
        return []
      }
      let data = returnList.value
      if (searchForm.returnNo) {
        data = data.filter(item => item && item.returnNo && item.returnNo.includes(searchForm.returnNo))
      }
      if (searchForm.orderNo) {
        data = data.filter(item => item && item.orderNo && item.orderNo.includes(searchForm.orderNo))
      }
      if (searchForm.status !== '') {
        data = data.filter(item => item && item.status === searchForm.status)
      }
      return data
    })

    const getStatusText = (status) => {
      const statusMap = { 1: '待处理', 2: '已处理', 3: '已拒绝' }
      return statusMap[status] || '未知'
    }

    const getStatusType = (status) => {
      const typeMap = { 1: 'warning', 2: 'success', 3: 'danger' }
      return typeMap[status] || 'info'
    }

    const loadReturnList = async () => {
      loading.value = true
      try {
        const res = await saleAPI.getReturnList()
        const data = res.data?.records || res.data || []
        returnList.value = Array.isArray(data) ? data : []
        total.value = returnList.value.length
      } catch (error) {
        console.error('加载退货列表失败:', error)
        ElMessage.error('加载退货列表失败')
        returnList.value = []
      } finally {
        loading.value = false
      }
    }

    const search = () => {
      currentPage.value = 1
    }

    const reset = () => {
      searchForm.returnNo = ''
      searchForm.orderNo = ''
      searchForm.status = ''
      currentPage.value = 1
    }

    const handleSizeChange = (val) => {
      pageSize.value = val
    }

    const handleCurrentChange = (val) => {
      currentPage.value = val
    }

    const viewDetail = async (row) => {
      try {
        const res = await saleAPI.getReturnDetail(row.returnId)
        currentReturn.value = res.data || {}
        detailDialogVisible.value = true
      } catch (error) {
        console.error('加载退货详情失败', error)
        ElMessage.error('加载退货详情失败')
      }
    }

    const handleApprove = (row) => {
      ElMessageBox.prompt('请输入处理备注', '通过退货', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '请输入处理备注'
      }).then(async ({ value }) => {
        try {
          await saleAPI.approveReturn(row.returnId, { remark: value || '已通过' })
          ElMessage.success('退货已通过')
          loadReturnList()
        } catch (error) {
          console.error('处理失败', error)
          ElMessage.error('处理失败')
        }
      }).catch(() => {})
    }

    onMounted(() => {
      loadReturnList()
    })

    return {
      loading,
      returnList,
      currentPage,
      pageSize,
      total,
      searchForm,
      filteredData,
      detailDialogVisible,
      currentReturn,
      getStatusText,
      getStatusType,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      viewDetail,
      handleApprove
    }
  }
}
</script>

<style scoped>
.return-container {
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