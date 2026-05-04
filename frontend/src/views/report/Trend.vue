<template>
  <div class="trend-report">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>销售趋势分析</span>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="时间范围">
          <el-select v-model="searchForm.timeRange" placeholder="选择时间范围">
            <el-option label="近7天" value="7"></el-option>
            <el-option label="近30天" value="30"></el-option>
            <el-option label="近90天" value="90"></el-option>
            <el-option label="自定义" value="custom"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="searchForm.timeRange === 'custom'" label="开始日期">
          <el-date-picker v-model="searchForm.startDate" type="date" placeholder="选择开始日期"></el-date-picker>
        </el-form-item>
        <el-form-item v-if="searchForm.timeRange === 'custom'" label="结束日期">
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
      <div class="chart-container">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>销售趋势</span>
          </template>
          <div ref="salesChartRef" class="chart"></div>
        </el-card>
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span>销售构成</span>
          </template>
          <div ref="compositionChartRef" class="chart"></div>
        </el-card>
      </div>
      <div class="chart-container">
        <el-card shadow="hover" class="chart-card full-width">
          <template #header>
            <span>销售预测</span>
          </template>
          <div ref="forecastChartRef" class="chart"></div>
        </el-card>
      </div>
      <el-table :data="paginatedData" style="width: 100%" class="trend-table">
        <el-table-column prop="date" label="日期" width="120"></el-table-column>
        <el-table-column prop="salesAmount" label="销售金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.salesAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="salesQuantity" label="销售数量" width="120"></el-table-column>
        <el-table-column prop="orderCount" label="订单数量" width="120"></el-table-column>
        <el-table-column prop="avgOrderAmount" label="平均订单金额" width="150">
          <template #default="scope">
            ¥{{ scope.row.avgOrderAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="growthRate" label="增长率" width="100">
          <template #default="scope">
            <span :class="scope.row.growthRate >= 0 ? 'growth-up' : 'growth-down'">
              {{ scope.row.growthRate >= 0 ? '+' : '' }}{{ scope.row.growthRate.toFixed(2) }}%
            </span>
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
  name: 'TrendReport',
  components: {
    Search,
    Download
  },
  setup() {
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(100)
    const salesChartRef = ref(null)
    const compositionChartRef = ref(null)
    const forecastChartRef = ref(null)
    const salesChart = ref(null)
    const compositionChart = ref(null)
    const forecastChart = ref(null)

    const searchForm = reactive({
      timeRange: '30',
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

    const trendList = ref([
      {
        date: '2026-04-11',
        salesAmount: 8500.00,
        salesQuantity: 1200,
        orderCount: 250,
        avgOrderAmount: 34.00,
        growthRate: 5.2
      },
      {
        date: '2026-04-12',
        salesAmount: 9200.00,
        salesQuantity: 1350,
        orderCount: 280,
        avgOrderAmount: 32.86,
        growthRate: 8.2
      },
      {
        date: '2026-04-13',
        salesAmount: 8800.00,
        salesQuantity: 1280,
        orderCount: 265,
        avgOrderAmount: 33.21,
        growthRate: -4.3
      },
      {
        date: '2026-04-14',
        salesAmount: 9500.00,
        salesQuantity: 1400,
        orderCount: 290,
        avgOrderAmount: 32.76,
        growthRate: 8.0
      },
      {
        date: '2026-04-15',
        salesAmount: 10200.00,
        salesQuantity: 1500,
        orderCount: 310,
        avgOrderAmount: 32.90,
        growthRate: 7.4
      },
      {
        date: '2026-04-16',
        salesAmount: 11500.00,
        salesQuantity: 1650,
        orderCount: 340,
        avgOrderAmount: 33.82,
        growthRate: 12.7
      },
      {
        date: '2026-04-17',
        salesAmount: 12800.00,
        salesQuantity: 1800,
        orderCount: 370,
        avgOrderAmount: 34.59,
        growthRate: 11.3
      }
    ])

    // 初始化销售趋势图表
    const initSalesChart = () => {
      if (salesChartRef.value) {
        salesChart.value = echarts.init(salesChartRef.value)
        const option = {
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['销售金额', '订单数量']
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
            data: ['4/11', '4/12', '4/13', '4/14', '4/15', '4/16', '4/17']
          },
          yAxis: [
            {
              type: 'value',
              name: '销售金额',
              position: 'left'
            },
            {
              type: 'value',
              name: '订单数量',
              position: 'right'
            }
          ],
          series: [
            {
              name: '销售金额',
              type: 'line',
              data: [8500, 9200, 8800, 9500, 10200, 11500, 12800],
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
            },
            {
              name: '订单数量',
              type: 'line',
              yAxisIndex: 1,
              data: [250, 280, 265, 290, 310, 340, 370],
              lineStyle: {
                color: '#67c23a'
              }
            }
          ]
        }
        salesChart.value.setOption(option)
      }
    }

    // 初始化销售构成图表
    const initCompositionChart = () => {
      if (compositionChartRef.value) {
        compositionChart.value = echarts.init(compositionChartRef.value)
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
              name: '销售构成',
              type: 'pie',
              radius: '50%',
              data: [
                { value: 35, name: '饮料' },
                { value: 25, name: '食品' },
                { value: 20, name: '零食' },
                { value: 15, name: '日用品' },
                { value: 5, name: '水果' }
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
        compositionChart.value.setOption(option)
      }
    }

    // 初始化销售预测图表
    const initForecastChart = () => {
      if (forecastChartRef.value) {
        forecastChart.value = echarts.init(forecastChartRef.value)
        const option = {
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['历史销售', '预测销售']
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
            data: ['4/11', '4/12', '4/13', '4/14', '4/15', '4/16', '4/17', '4/18', '4/19', '4/20']
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '历史销售',
              type: 'line',
              data: [8500, 9200, 8800, 9500, 10200, 11500, 12800, null, null, null],
              lineStyle: {
                color: '#003366'
              }
            },
            {
              name: '预测销售',
              type: 'line',
              data: [null, null, null, null, null, null, 12800, 13500, 14200, 14800],
              lineStyle: {
                color: '#67c23a',
                type: 'dashed'
              }
            }
          ]
        }
        forecastChart.value.setOption(option)
      }
    }

    // 响应式调整图表大小
    const handleResize = () => {
      if (salesChart.value) {
        salesChart.value.resize()
      }
      if (compositionChart.value) {
        compositionChart.value.resize()
      }
      if (forecastChart.value) {
        forecastChart.value.resize()
      }
    }

    const search = () => {
      currentPage.value = 1
    }

    const reset = () => {
      searchForm.timeRange = '30'
      searchForm.startDate = ''
      searchForm.endDate = ''
      searchForm.categoryId = '0'
      currentPage.value = 1
    }

    const exportData = () => {
      console.log('导出销售趋势数据')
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
      return trendList.value.filter(item => {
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
      initSalesChart()
      initCompositionChart()
      initForecastChart()
      window.addEventListener('resize', handleResize)
    })

    return {
      currentPage,
      pageSize,
      searchForm,
      categories,
      filteredData,
      paginatedData,
      salesChartRef,
      compositionChartRef,
      forecastChartRef,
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
.trend-report {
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

.chart-card.full-width {
  min-width: 100%;
}

.chart {
  width: 100%;
  height: 300px;
}

.trend-table {
  margin-bottom: 20px;
}

.growth-up {
  color: #67c23a;
  font-weight: bold;
}

.growth-down {
  color: #f56c6c;
  font-weight: bold;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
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