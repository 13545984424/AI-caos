<template>
  <div class="profit-report">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>利润分析</span>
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
            <div class="stats-value">{{ totalCostAmount.toFixed(2) }}</div>
            <div class="stats-label">成本总额</div>
          </div>
          <div class="stats-card">
            <div class="stats-value profit">{{ totalProfit.toFixed(2) }}</div>
            <div class="stats-label">利润总额</div>
          </div>
          <div class="stats-card">
            <div class="stats-value profit">{{ profitMargin.toFixed(2) }}%</div>
            <div class="stats-label">利润率</div>
          </div>
        </div>
      </div>
      <div class="chart-container">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>利润趋势</span>
          </template>
          <div ref="profitChartRef" class="chart"></div>
        </el-card>
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>分类利润占比</span>
          </template>
          <div ref="categoryChartRef" class="chart"></div>
        </el-card>
      </div>
      <el-table :data="paginatedData" style="width: 100%" class="profit-table">
        <el-table-column prop="date" label="日期" width="120"></el-table-column>
        <el-table-column prop="categoryName" label="商品分类" width="120"></el-table-column>
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="quantity" label="销售数量" width="100"></el-table-column>
        <el-table-column prop="salesAmount" label="销售金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.salesAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="costAmount" label="成本金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.costAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="profit" label="利润" width="100">
          <template #default="scope">
            <span class="profit">¥{{ scope.row.profit.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="profitMargin" label="利润率" width="100">
          <template #default="scope">
            <span class="profit">{{ scope.row.profitMargin.toFixed(2) }}%</span>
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
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Search, Download } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'

export default {
  name: 'ProfitReport',
  components: {
    Search,
    Download
  },
  setup() {
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(100)
    const profitChartRef = ref(null)
    const categoryChartRef = ref(null)
    const profitChart = ref(null)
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

    const profitList = ref([
      {
        date: '2026-04-17',
        categoryId: 2,
        categoryName: '饮料',
        goodsId: 1,
        goodsName: '可口可乐',
        quantity: 50,
        salesAmount: 175.00,
        costAmount: 125.00,
        profit: 50.00,
        profitMargin: 28.6
      },
      {
        date: '2026-04-17',
        categoryId: 1,
        categoryName: '食品',
        goodsId: 2,
        goodsName: '康师傅方便面',
        quantity: 30,
        salesAmount: 135.00,
        costAmount: 90.00,
        profit: 45.00,
        profitMargin: 33.3
      },
      {
        date: '2026-04-17',
        categoryId: 3,
        categoryName: '日用品',
        goodsId: 3,
        goodsName: '飘柔洗发水',
        quantity: 10,
        salesAmount: 299.00,
        costAmount: 180.00,
        profit: 119.00,
        profitMargin: 39.8
      },
      {
        date: '2026-04-17',
        categoryId: 4,
        categoryName: '零食',
        goodsId: 4,
        goodsName: '乐事薯片',
        quantity: 40,
        salesAmount: 260.00,
        costAmount: 160.00,
        profit: 100.00,
        profitMargin: 38.5
      },
      {
        date: '2026-04-17',
        categoryId: 5,
        categoryName: '水果',
        goodsId: 5,
        goodsName: '苹果',
        quantity: 25,
        salesAmount: 220.00,
        costAmount: 125.00,
        profit: 95.00,
        profitMargin: 43.2
      }
    ])

    // 计算统计数据
    const totalSalesAmount = computed(() => {
      return profitList.value.reduce((total, item) => total + item.salesAmount, 0)
    })

    const totalCostAmount = computed(() => {
      return profitList.value.reduce((total, item) => total + item.costAmount, 0)
    })

    const totalProfit = computed(() => {
      return totalSalesAmount.value - totalCostAmount.value
    })

    const profitMargin = computed(() => {
      if (totalSalesAmount.value === 0) return 0
      return (totalProfit.value / totalSalesAmount.value) * 100
    })

    // 初始化利润趋势图表
    const initProfitChart = () => {
      if (profitChartRef.value) {
        profitChart.value = echarts.init(profitChartRef.value)
        const option = {
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['销售金额', '成本金额', '利润']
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
              name: '销售金额',
              type: 'line',
              data: [12000, 19000, 30000, 25000, 28000, 35000],
              lineStyle: {
                color: '#003366'
              }
            },
            {
              name: '成本金额',
              type: 'line',
              data: [8000, 13000, 20000, 17000, 19000, 23000],
              lineStyle: {
                color: '#e6a23c'
              }
            },
            {
              name: '利润',
              type: 'line',
              data: [4000, 6000, 10000, 8000, 9000, 12000],
              lineStyle: {
                color: '#67c23a'
              }
            }
          ]
        }
        profitChart.value.setOption(option)
      }
    }

    // 初始化分类利润占比图表
    const initCategoryChart = () => {
      if (categoryChartRef.value) {
        categoryChart.value = echarts.init(categoryChartRef.value)
        const option = {
          tooltip: {
            trigger: 'item'
          },
          legend: {
            orient: 'vertical',
            left: 'left'
          },
          series: [
            {
              name: '分类利润',
              type: 'pie',
              radius: '50%',
              data: [
                { value: 50, name: '饮料' },
                { value: 45, name: '食品' },
                { value: 119, name: '日用品' },
                { value: 100, name: '零食' },
                { value: 95, name: '水果' }
              ],
              emphasis: {
                itemStyle: {
                  shadowBlur: 10,
                  shadowOffsetX: 0,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              itemStyle: {
                color: function(params) {
                  const colors = ['#003366', '#004080', '#0050a0', '#0060c0', '#0070e0']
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
      if (profitChart.value) {
        profitChart.value.resize()
      }
      if (categoryChart.value) {
        categoryChart.value.resize()
      }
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
      console.log('导出利润数据')
      ElMessage.success('数据导出成功')
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    onMounted(() => {
      initProfitChart()
      initCategoryChart()
      window.addEventListener('resize', handleResize)
    })

    onUnmounted(() => {
      if (profitChart.value) {
        profitChart.value.dispose()
      }
      if (categoryChart.value) {
        categoryChart.value.dispose()
      }
      window.removeEventListener('resize', handleResize)
    })

    const filteredData = computed(() => {
      return profitList.value.filter(item => {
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
      profitList,
      totalSalesAmount,
      totalCostAmount,
      totalProfit,
      profitMargin,
      filteredData,
      paginatedData,
      profitChartRef,
      categoryChartRef,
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
.profit-report {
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

.stats-value.profit {
  color: #67c23a;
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

.profit-table {
  margin-bottom: 20px;
  width: 100%;
}

.profit {
  color: #67c23a;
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