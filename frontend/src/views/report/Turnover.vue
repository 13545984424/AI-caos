<template>
  <div class="turnover-report">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>库存周转率分析</span>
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
            <div class="stats-value">{{ avgTurnoverRate.toFixed(2) }}</div>
            <div class="stats-label">平均周转率</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ totalInventoryValue.toFixed(2) }}</div>
            <div class="stats-label">库存总值</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ totalSalesAmount.toFixed(2) }}</div>
            <div class="stats-label">销售总额</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ avgInventoryDays.toFixed(2) }}</div>
            <div class="stats-label">平均库存天数</div>
          </div>
        </div>
      </div>
      <div class="chart-container">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>周转率趋势</span>
          </template>
          <div ref="trendChartRef" class="chart"></div>
        </el-card>
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>分类周转率对比</span>
          </template>
          <div ref="categoryChartRef" class="chart"></div>
        </el-card>
      </div>
      <el-table :data="paginatedData" style="width: 100%" class="turnover-table">
        <el-table-column prop="goodsId" label="商品ID" width="80"></el-table-column>
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="categoryName" label="商品分类" width="120"></el-table-column>
        <el-table-column prop="beginningInventory" label="期初库存" width="120">
          <template #default="scope">
            {{ scope.row.beginningInventory }}
          </template>
        </el-table-column>
        <el-table-column prop="endingInventory" label="期末库存" width="120">
          <template #default="scope">
            {{ scope.row.endingInventory }}
          </template>
        </el-table-column>
        <el-table-column prop="averageInventory" label="平均库存" width="120">
          <template #default="scope">
            {{ scope.row.averageInventory }}
          </template>
        </el-table-column>
        <el-table-column prop="salesQuantity" label="销售数量" width="120">
          <template #default="scope">
            {{ scope.row.salesQuantity }}
          </template>
        </el-table-column>
        <el-table-column prop="turnoverRate" label="周转率" width="100">
          <template #default="scope">
            <span :class="getTurnoverRateClass(scope.row.turnoverRate)">{{ scope.row.turnoverRate.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="inventoryDays" label="库存天数" width="100">
          <template #default="scope">
            <span :class="getInventoryDaysClass(scope.row.inventoryDays)">{{ scope.row.inventoryDays.toFixed(2) }}</span>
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
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Search, Download } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'

export default {
  name: 'TurnoverReport',
  components: {
    Search,
    Download
  },
  setup() {
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(100)
    const trendChartRef = ref(null)
    const categoryChartRef = ref(null)
    const trendChart = ref(null)
    const categoryChart = ref(null)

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

    const turnoverList = ref([
      {
        goodsId: 1,
        goodsName: '可口可乐',
        categoryId: 2,
        categoryName: '饮料',
        beginningInventory: 150,
        endingInventory: 100,
        averageInventory: 125,
        salesQuantity: 500,
        turnoverRate: 4.0,
        inventoryDays: 90
      },
      {
        goodsId: 2,
        goodsName: '康师傅方便面',
        categoryId: 1,
        categoryName: '食品',
        beginningInventory: 120,
        endingInventory: 80,
        averageInventory: 100,
        salesQuantity: 300,
        turnoverRate: 3.0,
        inventoryDays: 120
      },
      {
        goodsId: 3,
        goodsName: '飘柔洗发水',
        categoryId: 3,
        categoryName: '日用品',
        beginningInventory: 80,
        endingInventory: 50,
        averageInventory: 65,
        salesQuantity: 120,
        turnoverRate: 1.85,
        inventoryDays: 195
      },
      {
        goodsId: 4,
        goodsName: '乐事薯片',
        categoryId: 4,
        categoryName: '零食',
        beginningInventory: 200,
        endingInventory: 150,
        averageInventory: 175,
        salesQuantity: 600,
        turnoverRate: 3.43,
        inventoryDays: 106
      },
      {
        goodsId: 5,
        goodsName: '苹果',
        categoryId: 5,
        categoryName: '水果',
        beginningInventory: 300,
        endingInventory: 200,
        averageInventory: 250,
        salesQuantity: 800,
        turnoverRate: 3.2,
        inventoryDays: 113
      }
    ])

    // 计算统计数据
    const avgTurnoverRate = computed(() => {
      if (turnoverList.value.length === 0) return 0
      const sum = turnoverList.value.reduce((total, item) => total + item.turnoverRate, 0)
      return sum / turnoverList.value.length
    })

    const totalInventoryValue = computed(() => {
      // 模拟计算库存总值
      return 50000.00
    })

    const totalSalesAmount = computed(() => {
      // 模拟计算销售总额
      return 120000.00
    })

    const avgInventoryDays = computed(() => {
      if (turnoverList.value.length === 0) return 0
      const sum = turnoverList.value.reduce((total, item) => total + item.inventoryDays, 0)
      return sum / turnoverList.value.length
    })

    // 初始化周转率趋势图表
    const initTrendChart = () => {
      if (trendChartRef.value) {
        trendChart.value = echarts.init(trendChartRef.value)
        const option = {
          tooltip: {
            trigger: 'axis'
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            boundaryGap: false,
            data: ['1月', '2月', '3月', '4月', '5月', '6月']
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '周转率',
              type: 'line',
              data: [2.5, 2.8, 3.2, 3.5, 3.8, 4.0],
              lineStyle: {
                color: '#003366'
              },
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  {
                    offset: 0,
                    color: 'rgba(0, 51, 102, 0.3)'
                  },
                  {
                    offset: 1,
                    color: 'rgba(0, 51, 102, 0.1)'
                  }
                ])
              }
            }
          ]
        }
        trendChart.value.setOption(option)
      }
    }

    // 初始化分类周转率对比图表
    const initCategoryChart = () => {
      if (categoryChartRef.value) {
        categoryChart.value = echarts.init(categoryChartRef.value)
        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'value'
          },
          yAxis: {
            type: 'category',
            data: ['日用品', '食品', '水果', '零食', '饮料']
          },
          series: [
            {
              name: '周转率',
              type: 'bar',
              data: [1.85, 3.0, 3.2, 3.43, 4.0],
              itemStyle: {
                color: function(params) {
                  const colors = ['#f56c6c', '#e6a23c', '#409EFF', '#67c23a', '#003366']
                  return colors[params.dataIndex]
                }
              }
            }
          ]
        }
        categoryChart.value.setOption(option)
      }
    }

    // 响应式调整图表大小
    const handleResize = () => {
      if (trendChart.value) {
        trendChart.value.resize()
      }
      if (categoryChart.value) {
        categoryChart.value.resize()
      }
    }

    const getTurnoverRateClass = (rate) => {
      if (rate >= 3) return 'high-turnover'
      if (rate >= 2) return 'medium-turnover'
      return 'low-turnover'
    }

    const getInventoryDaysClass = (days) => {
      if (days <= 100) return 'low-days'
      if (days <= 150) return 'medium-days'
      return 'high-days'
    }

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
      console.log('导出周转率数据')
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
      return turnoverList.value.filter(item => {
        const matchCategory = searchForm.categoryId === '0' || item.categoryId === parseInt(searchForm.categoryId)
        return matchCategory
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    onMounted(() => {
      initTrendChart()
      initCategoryChart()
      window.addEventListener('resize', handleResize)
    })

    return {
      currentPage,
      pageSize,
      searchForm,
      categories,
      filteredData,
      paginatedData,
      avgTurnoverRate,
      totalInventoryValue,
      totalSalesAmount,
      avgInventoryDays,
      trendChartRef,
      categoryChartRef,
      getTurnoverRateClass,
      getInventoryDaysClass,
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
.turnover-report {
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

.chart-container {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.chart-card {
  flex: 1;
  min-width: 400px;
}

.chart {
  width: 100%;
  height: 300px;
}

.turnover-table {
  margin-bottom: 20px;
}

.high-turnover {
  color: #67c23a;
  font-weight: bold;
}

.medium-turnover {
  color: #e6a23c;
  font-weight: bold;
}

.low-turnover {
  color: #f56c6c;
  font-weight: bold;
}

.low-days {
  color: #67c23a;
  font-weight: bold;
}

.medium-days {
  color: #e6a23c;
  font-weight: bold;
}

.high-days {
  color: #f56c6c;
  font-weight: bold;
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
  
  .chart-container {
    flex-direction: column;
  }
  
  .chart-card {
    width: 100%;
    min-width: auto;
  }
  
  .chart {
    height: 250px;
  }
}
</style>