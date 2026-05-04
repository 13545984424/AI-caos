<template>
  <div class="sale-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>销售订单管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable></el-input>
        </el-form-item>
        <el-form-item label="会员">
          <el-input v-model="searchForm.memberName" placeholder="请输入会员名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="全部" value=""></el-option>
            <el-option label="进行中" :value="1"></el-option>
            <el-option label="已完成" :value="2"></el-option>
            <el-option label="已退货" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="filteredData" style="width: 100%" border v-loading="loading">
        <el-table-column prop="orderId" label="订单ID" width="80"></el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
        <el-table-column prop="memberName" label="会员" width="120"></el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="scope">¥{{ scope.row.totalAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实付金额" width="120">
          <template #default="scope">¥{{ scope.row.actualAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠金额" width="100">
          <template #default="scope">¥{{ scope.row.discountAmount?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="saleTime" label="销售时间" width="180"></el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row)">查看</el-button>
            <el-button type="danger" size="small" @click="handleRefund(scope.row)" v-if="scope.row.status === 2">退货</el-button>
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

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单ID">{{ currentOrder.orderId }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="会员">{{ currentOrder.memberName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ currentOrder.realAmount?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ currentOrder.discountAmount?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ currentOrder.createTime }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>商品明细</el-divider>
      <el-table :data="currentOrder.items" style="width: 100%" v-if="currentOrder.items && currentOrder.items.length > 0">
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="unitPrice" label="单价">
          <template #default="scope">¥{{ scope.row.unitPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量"></el-table-column>
        <el-table-column prop="subtotal" label="小计">
          <template #default="scope">¥{{ scope.row.subtotal?.toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无商品明细"></el-empty>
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
  name: 'Sale',
  setup() {
    const loading = ref(false)
    const orderList = ref([])
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const detailDialogVisible = ref(false)
    const currentOrder = ref(null)

    const searchForm = reactive({
      orderNo: '',
      memberName: '',
      status: ''
    })

    const filteredData = computed(() => {
      if (!Array.isArray(orderList.value)) {
        return []
      }
      let data = orderList.value
      if (searchForm.orderNo) {
        data = data.filter(item => item && item.orderNo && item.orderNo.includes(searchForm.orderNo))
      }
      if (searchForm.memberName) {
        data = data.filter(item => item && item.memberName && item.memberName.includes(searchForm.memberName))
      }
      if (searchForm.status !== '') {
        data = data.filter(item => item && item.status === searchForm.status)
      }
      return data
    })

    const getStatusText = (status) => {
      const statusMap = { 1: '进行中', 2: '已完成', 3: '已退货' }
      return statusMap[status] || '未知'
    }

    const getStatusType = (status) => {
      const typeMap = { 1: 'warning', 2: 'success', 3: 'info' }
      return typeMap[status] || 'info'
    }

    const loadOrderList = async () => {
      loading.value = true
      try {
        const res = await saleAPI.getSaleOrderList()
        const data = res.data?.records || res.data || []
        orderList.value = Array.isArray(data) ? data : []
        total.value = orderList.value.length
      } catch (error) {
        console.error('加载销售订单列表失败:', error)
        ElMessage.error('加载销售订单列表失败')
        orderList.value = []
      } finally {
        loading.value = false
      }
    }

    const search = () => {
      currentPage.value = 1
    }

    const reset = () => {
      searchForm.orderNo = ''
      searchForm.memberName = ''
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
        const res = await saleAPI.getSaleOrderDetail(row.orderId)
        currentOrder.value = res.data || {}
        detailDialogVisible.value = true
      } catch (error) {
        console.error('加载订单详情失败', error)
        ElMessage.error('加载订单详情失败')
      }
    }

    const handleRefund = (row) => {
      ElMessageBox.confirm('确定要退货该订单吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await saleAPI.refund(row.orderId)
          ElMessage.success('退货成功')
          loadOrderList()
        } catch (error) {
          console.error('退货失败', error)
          ElMessage.error('退货失败')
        }
      }).catch(() => {})
    }

    onMounted(() => {
      loadOrderList()
    })

    return {
      loading,
      orderList,
      currentPage,
      pageSize,
      total,
      searchForm,
      filteredData,
      detailDialogVisible,
      currentOrder,
      getStatusText,
      getStatusType,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      viewDetail,
      handleRefund
    }
  }
}
</script>

<style scoped>
.sale-container {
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