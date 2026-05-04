<template>
  <div class="log-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>日志管理</span>
          <el-button type="success" @click="exportLog">
            <el-icon><Download /></el-icon>导出日志
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="操作人">
          <el-input v-model="searchForm.operator" placeholder="请输入操作人"></el-input>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operationType" placeholder="请选择操作类型">
            <el-option label="全部" value="0"></el-option>
            <el-option label="登录" value="1"></el-option>
            <el-option label="退出" value="2"></el-option>
            <el-option label="添加" value="3"></el-option>
            <el-option label="编辑" value="4"></el-option>
            <el-option label="删除" value="5"></el-option>
            <el-option label="查询" value="6"></el-option>
            <el-option label="其他" value="7"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker v-model="searchForm.operationTime" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="logId" label="日志ID" width="100"></el-table-column>
        <el-table-column prop="operator" label="操作人" width="120"></el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="scope">
            <el-tag :type="getOperationTypeTag(scope.row.operationType)">
              {{ getOperationTypeName(scope.row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationModule" label="操作模块" width="150"></el-table-column>
        <el-table-column prop="operationContent" label="操作内容"></el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" width="150"></el-table-column>
        <el-table-column prop="userAgent" label="用户代理" width="200"></el-table-column>
        <el-table-column prop="operationTime" label="操作时间" width="180"></el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredData.length"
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
  name: 'LogManagement',
  components: {
    Search,
    Download
  },
  setup() {
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(100)

    const searchForm = reactive({
      operator: '',
      operationType: '0',
      operationTime: []
    })

    // 模拟数据
    const logList = ref([
      {
        logId: 1,
        operator: 'admin',
        operationType: 1,
        operationModule: '系统登录',
        operationContent: '用户登录系统',
        ipAddress: '192.168.1.100',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        operationTime: '2026-04-17 10:00:00'
      },
      {
        logId: 2,
        operator: 'inventory',
        operationType: 3,
        operationModule: '商品管理',
        operationContent: '添加商品：可口可乐',
        ipAddress: '192.168.1.101',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        operationTime: '2026-04-17 10:05:00'
      },
      {
        logId: 3,
        operator: 'cashier',
        operationType: 6,
        operationModule: '前台收银',
        operationContent: '销售结算：订单号20260417001',
        ipAddress: '192.168.1.102',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        operationTime: '2026-04-17 10:10:00'
      },
      {
        logId: 4,
        operator: 'report',
        operationType: 6,
        operationModule: '销售统计',
        operationContent: '查看销售数据报表',
        ipAddress: '192.168.1.103',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        operationTime: '2026-04-17 10:15:00'
      },
      {
        logId: 5,
        operator: 'admin',
        operationType: 4,
        operationModule: '系统设置',
        operationContent: '修改系统基本设置',
        ipAddress: '192.168.1.100',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        operationTime: '2026-04-17 10:20:00'
      },
      {
        logId: 6,
        operator: 'inventory',
        operationType: 5,
        operationModule: '库存管理',
        operationContent: '删除过期商品：面包',
        ipAddress: '192.168.1.101',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        operationTime: '2026-04-17 10:25:00'
      },
      {
        logId: 7,
        operator: 'cashier',
        operationType: 2,
        operationModule: '系统登录',
        operationContent: '用户退出系统',
        ipAddress: '192.168.1.102',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        operationTime: '2026-04-17 10:30:00'
      }
    ])

    const filteredData = computed(() => {
      return logList.value.filter(item => {
        const matchOperator = !searchForm.operator || item.operator.includes(searchForm.operator)
        const matchType = searchForm.operationType === '0' || item.operationType === parseInt(searchForm.operationType)
        return matchOperator && matchType
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    const getOperationTypeName = (type) => {
      const typeMap = {
        '1': '登录',
        '2': '退出',
        '3': '添加',
        '4': '编辑',
        '5': '删除',
        '6': '查询',
        '7': '其他'
      }
      return typeMap[type] || '未知'
    }

    // 获取操作类型标签类型
    const getOperationTypeTag = (type) => {
      const typeMap = {
        '1': 'success',
        '2': 'info',
        '3': 'primary',
        '4': 'warning',
        '5': 'danger',
        '6': 'info',
        '7': 'info'
      }
      return typeMap[type] || 'info'
    }

    const search = () => {
      currentPage.value = 1
    }

    const reset = () => {
      searchForm.operator = ''
      searchForm.operationType = '0'
      searchForm.operationTime = []
      currentPage.value = 1
    }

    const exportLog = () => {
      console.log('导出日志')
      ElMessage.success('日志导出成功')
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    return {
      currentPage,
      pageSize,
      searchForm,
      filteredData,
      paginatedData,
      logList,
      getOperationTypeName,
      getOperationTypeTag,
      search,
      reset,
      exportLog,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.log-management {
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
</style>