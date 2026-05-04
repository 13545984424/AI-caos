<template>
  <div class="sales-report">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>销售数据统计</span>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="开始日期">
          <el-date-picker v-model="searchForm.startDate" type="date" placeholder="选择开始日期"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="searchForm.endDate" type="date" placeholder="选择结束日期"></el-date-picker>
        </el-form-item>
        <el-form-item label="商品分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择商品分类">
            <el-option label="全部" value="0"></el-option>
            <el-option
              v-for="item in categories"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
          <el-button type="success" @click="exportData">
            <el-icon><Download /></el-icon>导出
          </el-button>
        </el-form-item>
      </el-form>
      <div class="stats-container">
        <div class="stats-row">
          <div class="stats-card">
            <div class="stats-value">{{ totalSalesAmount.toFixed(2) }}</div>
            <div class="stats-label">销售总额</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ totalSalesQuantity }}</div>
            <div class="stats-label">销售数量</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ totalOrders }}</div>
            <div class="stats-label">订单数量</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ avgOrderAmount.toFixed(2) }}</div>
            <div class="stats-label">平均订单金额</div>
          </div>
        </div>
      </div>
      <el-table :data="paginatedData" style="width: 100%" class="sales-table">
        <el-table-column prop="date" label="日期" width="120"></el-table-column>
        <el-table-column prop="categoryName" label="商品分类" width="120"></el-table-column>
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="quantity" label="销售数量" width="100"></el-table-column>
        <el-table-column prop="unitPrice" label="单价" width="100">
          <template #default="scope">
            ¥{{ scope.row.unitPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="销售金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="100"></el-table-column>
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
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { Search, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'SalesReport',
  components: {
    Search,
    Download
  },
  setup() {
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(100)

    const searchForm = reactive({
      startDate: '',
      endDate: '',
      categoryId: '0'
    })

    // 模拟数据
    const categories = ref([
      {
        categoryId: 1,
        categoryName: '食品'
      },
      {
        categoryId: 2,
        categoryName: '饮料'
      },
      {
        categoryId: 3,
        categoryName: '日用品'
      },
      {
        categoryId: 4,
        categoryName: '零食'
      },
      {
        categoryId: 5,
        categoryName: '水果'
      }
    ])

    const salesList = ref([
      {
        date: '2026-04-17',
        categoryId: 2,
        categoryName: '饮料',
        goodsId: 1,
        goodsName: '可口可乐',
        quantity: 50,
        unitPrice: 3.5,
        totalAmount: 175.00,
        orderCount: 25
      },
      {
        date: '2026-04-17',
        categoryId: 1,
        categoryName: '食品',
        goodsId: 2,
        goodsName: '康师傅方便面',
        quantity: 30,
        unitPrice: 4.5,
        totalAmount: 135.00,
        orderCount: 15
      },
      {
        date: '2026-04-17',
        categoryId: 3,
        categoryName: '日用品',
        goodsId: 3,
        goodsName: '飘柔洗发水',
        quantity: 10,
        unitPrice: 29.9,
        totalAmount: 299.00,
        orderCount: 8
      },
      {
        date: '2026-04-17',
        categoryId: 4,
        categoryName: '零食',
        goodsId: 4,
        goodsName: '乐事薯片',
        quantity: 40,
        unitPrice: 6.5,
        totalAmount: 260.00,
        orderCount: 20
      },
      {
        date: '2026-04-17',
        categoryId: 5,
        categoryName: '水果',
        goodsId: 5,
        goodsName: '苹果',
        quantity: 25,
        unitPrice: 8.8,
        totalAmount: 220.00,
        orderCount: 12
      }
    ])

    // 计算统计数据
    const totalSalesAmount = computed(() => {
      return salesList.value.reduce((total, item) => total + item.totalAmount, 0)
    })

    const totalSalesQuantity = computed(() => {
      return salesList.value.reduce((total, item) => total + item.quantity, 0)
    })

    const totalOrders = computed(() => {
      return salesList.value.reduce((total, item) => total + item.orderCount, 0)
    })

    const avgOrderAmount = computed(() => {
      if (totalOrders.value === 0) return 0
      return totalSalesAmount.value / totalOrders.value
    })

    const search = () => {
      currentPage.value = 1
    }

    const reset = () => {
      searchForm.startDate = ''
      searchForm.endDate = ''
      searchForm.categoryId = '0'
      currentPage.value = 1
    }

    const exportData = () => {
      console.log('导出销售数据')
      ElMessage.success('数据导出成功')
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const filteredData = computed(() => {
      return salesList.value.filter(item => {
        const matchCategory = searchForm.categoryId === '0' || item.categoryId === parseInt(searchForm.categoryId)
        return matchCategory
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    return {
      currentPage,
      pageSize,
      searchForm,
      categories,
      filteredData,
      paginatedData,
      totalSalesAmount,
      totalSalesQuantity,
      totalOrders,
      avgOrderAmount,
      search,
      reset,
      exportData,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.sales-report {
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

.stats-container {
  margin-bottom: 20px;
}

.stats-row {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.stats-card {
  flex: 1;
  min-width: 200px;
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  border-left: 4px solid #003366;
}

.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.stats-value {
  font-size: 24px;
  font-weight: bold;
  color: #003366;
  margin-bottom: 5px;
}

.stats-label {
  font-size: 14px;
  color: #606266;
}

.sales-table {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .stats-row {
    flex-direction: column;
  }
  
  .stats-card {
    width: 100%;
  }
}
</style>