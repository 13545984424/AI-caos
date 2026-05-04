<template>
  <div class="visual-report">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>可视化报表</span>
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
            <div class="stats-value">{{ totalOrders }}</div>
            <div class="stats-label">订单数量</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ totalProfit.toFixed(2) }}</div>
            <div class="stats-label">利润总额</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ avgOrderAmount.toFixed(2) }}</div>
            <div class="stats-label">平均订单金额</div>
          </div>
        </div>
      </div>
      <div class="chart-grid">
        <div class="chart-row">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <span>销售趋势</span>
            </template>
            <div ref="salesTrendChartRef" class="chart"></div>
          </el-card>
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <span>销售构成</span>
            </template>
            <div ref="salesCompositionChartRef" class="chart"></div>
          </el-card>
        </div>
        <div class="chart-row">
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <span>商品销售排行</span>
            </template>
            <div ref="topGoodsChartRef" class="chart"></div>
          </el-card>
          <el-card shadow="hover" class="chart-card">
            <template #header>
              <span>会员消费分析</span>
            </template>
            <div ref="memberAnalysisChartRef" class="chart"></div>
          </el-card>
        </div>
        <div class="chart-row">
          <el-card shadow="hover" class="chart-card full-width">
            <template #header>
              <span>库存与销售对比</span>
            </template>
            <div ref="inventorySalesChartRef" class="chart"></div>
          </el-card>
        </div>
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
  name: 'VisualReport',
  components: {
    Search,
    Download
  },
  setup() {
    const searchForm = reactive({
      timeRange: '30',
      startDate: '',
      endDate: ''
    })

    // 图表引用
    const salesTrendChartRef = ref(null)
    const salesCompositionChartRef = ref(null)
    const topGoodsChartRef = ref(null)
    const memberAnalysisChartRef = ref(null)
    const inventorySalesChartRef = ref(null)

    // 图表实例
    const salesTrendChart = ref(null)
    const salesCompositionChart = ref(null)
    const topGoodsChart = ref(null)
    const memberAnalysisChart = ref(null)
    const inventorySalesChart = ref(null)

    // 模拟统计数据
    const totalSalesAmount = computed(() => 125000.00)
    const totalOrders = computed(() => 3200)
    const totalProfit = computed(() => 35000.00)
    const avgOrderAmount = computed(() => 39.06)

    // 初始化销售趋势图表
    const initSalesTrendChart = () => {
      if (salesTrendChartRef.value) {
        salesTrendChart.value = echarts.init(salesTrendChartRef.value)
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
            data: ['1月', '2月', '3月', '4月', '5月', '6月']
          },
          yAxis: [
            {
              type: 'value',
              name: '销售金额'
            },
            {
              type: 'value',
              name: '订单数量'
            }
          ],
          series: [
            {
              name: '销售金额',
              type: 'line',
              data: [18000, 22000, 25000, 30000, 35000, 40000],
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
              data: [450, 550, 620, 750, 880, 1000],
              lineStyle: {
                color: '#67c23a'
              }
            }
          ]
        }
        salesTrendChart.value.setOption(option)
      }
    }

    // 初始化销售构成图表
    const initSalesCompositionChart = () => {
      if (salesCompositionChartRef.value) {
        salesCompositionChart.value = echarts.init(salesCompositionChartRef.value)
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
        salesCompositionChart.value.setOption(option)
      }
    }

    // 初始化商品销售排行图表
    const initTopGoodsChart = () => {
      if (topGoodsChartRef.value) {
        topGoodsChart.value = echarts.init(topGoodsChartRef.value)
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
            data: ['可口可乐', '康师傅方便面', '乐事薯片', '飘柔洗发水', '苹果']
          },
          series: [
            {
              name: '销售数量',
              type: 'bar',
              data: [1200, 950, 880, 650, 520],
              itemStyle: {
                color: function(params) {
                  const colors = ['#003366', '#004080', '#0050a0', '#0060c0', '#0070e0']
                  return colors[params.dataIndex]
                }
              }
            }
          ]
        }
        topGoodsChart.value.setOption(option)
      }
    }

    // 初始化会员消费分析图表
    const initMemberAnalysisChart = () => {
      if (memberAnalysisChartRef.value) {
        memberAnalysisChart.value = echarts.init(memberAnalysisChartRef.value)
        const option = {
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['会员消费', '非会员消费']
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
              name: '会员消费',
              type: 'line',
              data: [10000, 12000, 15000, 18000, 22000, 25000],
              lineStyle: {
                color: '#003366'
              }
            },
            {
              name: '非会员消费',
              type: 'line',
              data: [8000, 10000, 10000, 12000, 13000, 15000],
              lineStyle: {
                color: '#67c23a'
              }
            }
          ]
        }
        memberAnalysisChart.value.setOption(option)
      }
    }

    // 初始化库存与销售对比图表
    const initInventorySalesChart = () => {
      if (inventorySalesChartRef.value) {
        inventorySalesChart.value = echarts.init(inventorySalesChartRef.value)
        const option = {
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['库存数量', '销售数量']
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
              name: '库存数量',
              type: 'bar',
              data: [5000, 5200, 4800, 5500, 5300, 5600],
              itemStyle: {
                color: '#003366'
              }
            },
            {
              name: '销售数量',
              type: 'line',
              data: [1200, 1500, 1800, 2200, 2500, 2800],
              lineStyle: {
                color: '#67c23a'
              }
            }
          ]
        }
        inventorySalesChart.value.setOption(option)
      }
    }

    // 响应式调整图表大小
    const handleResize = () => {
      if (salesTrendChart.value) {
        salesTrendChart.value.resize()
      }
      if (salesCompositionChart.value) {
        salesCompositionChart.value.resize()
      }
      if (topGoodsChart.value) {
        topGoodsChart.value.resize()
      }
      if (memberAnalysisChart.value) {
        memberAnalysisChart.value.resize()
      }
      if (inventorySalesChart.value) {
        inventorySalesChart.value.resize()
      }
    }

    const search = () => {
      console.log('搜索可视化数据', searchForm)
      // 实际项目中这里会调用API进行搜索
    }

    const reset = () => {
      searchForm.timeRange = '30'
      searchForm.startDate = ''
      searchForm.endDate = ''
    }

    const exportData = () => {
      console.log('导出可视化数据')
      // 实际项目中这里会调用API导出数据
      ElMessage.success('数据导出成功')
    }

    onMounted(() => {
      initSalesTrendChart()
      initSalesCompositionChart()
      initTopGoodsChart()
      initMemberAnalysisChart()
      initInventorySalesChart()
      window.addEventListener('resize', handleResize)
    })

    return {
      searchForm,
      totalSalesAmount,
      totalOrders,
      totalProfit,
      avgOrderAmount,
      salesTrendChartRef,
      salesCompositionChartRef,
      topGoodsChartRef,
      memberAnalysisChartRef,
      inventorySalesChartRef,
      search,
      reset,
      exportData
    }
  }
}
</script>

<style scoped>
.visual-report {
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

.chart-grid {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chart-row {
  display: flex;
  gap: 20px;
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

@media (max-width: 768px) {
  .stats-row {
    flex-direction: column;
  }
  
  .stats-card {
    width: 100%;
  }
  
  .chart-row {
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