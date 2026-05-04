<template>
  <div class="dashboard">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>系统概览</span>
        </div>
      </template>
      <div class="stats-container">
        <div class="stats-row">
          <div class="stats-card">
            <div class="stats-value">{{ totalGoods }}</div>
            <div class="stats-label">商品总数</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ totalCategories }}</div>
            <div class="stats-label">分类数量</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ totalMembers }}</div>
            <div class="stats-label">会员数量</div>
          </div>
          <div class="stats-card">
            <div class="stats-value">{{ todaySales }}</div>
            <div class="stats-label">今日销售额</div>
          </div>
        </div>
      </div>
    </el-card>

    <div class="chart-row">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>销售趋势</span>
          </div>
        </template>
        <div class="chart-container">
          <div ref="salesChartRef" class="chart"></div>
        </div>
      </el-card>
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>商品分类占比</span>
          </div>
        </template>
        <div class="chart-container">
          <div ref="categoryChartRef" class="chart"></div>
        </div>
      </el-card>
    </div>

    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>最近订单</span>
        </div>
      </template>
      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单编号" width="180"></el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="120"></el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120">
          <template #default="scope">
            {{ getPaymentMethodText(scope.row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="saleTime" label="销售时间"></el-table-column>
        <el-table-column prop="cashier" label="收银员" width="100"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  setup() {
    const salesChartRef = ref(null)
    const categoryChartRef = ref(null)
    const salesChart = ref(null)
    const categoryChart = ref(null)

    // 模拟数据
    const totalGoods = 1250
    const totalCategories = 32
    const totalMembers = 850
    const todaySales = 12850.50

    const recentOrders = [
      {
        orderNo: 'SO202604170001',
        totalAmount: 256.80,
        paymentMethod: 1,
        saleTime: '2026-04-17 14:30:25',
        cashier: '张三'
      },
      {
        orderNo: 'SO202604170002',
        totalAmount: 158.50,
        paymentMethod: 2,
        saleTime: '2026-04-17 14:25:10',
        cashier: '李四'
      },
      {
        orderNo: 'SO202604170003',
        totalAmount: 320.00,
        paymentMethod: 3,
        saleTime: '2026-04-17 14:20:05',
        cashier: '张三'
      },
      {
        orderNo: 'SO202604170004',
        totalAmount: 89.60,
        paymentMethod: 1,
        saleTime: '2026-04-17 14:15:30',
        cashier: '王五'
      },
      {
        orderNo: 'SO202604170005',
        totalAmount: 199.90,
        paymentMethod: 2,
        saleTime: '2026-04-17 14:10:15',
        cashier: '李四'
      }
    ]

    const getPaymentMethodText = (method) => {
      switch (method) {
        case 1: return '现金'
        case 2: return '银行卡'
        case 3: return '移动支付'
        default: return '未知'
      }
    }

    // 初始化销售趋势图表
    const initSalesChart = () => {
      if (salesChartRef.value) {
        salesChart.value = echarts.init(salesChartRef.value)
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
              name: '销售额',
              type: 'line',
              stack: 'Total',
              data: [12000, 19000, 30000, 25000, 28000, 35000],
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
              },
              lineStyle: {
                color: '#003366'
              },
              itemStyle: {
                color: '#003366'
              }
            }
          ]
        }
        salesChart.value.setOption(option)
      }
    }

    // 初始化商品分类占比图表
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
              name: '商品分类',
              type: 'pie',
              radius: '50%',
              data: [
                { value: 30, name: '食品' },
                { value: 25, name: '饮料' },
                { value: 20, name: '日用品' },
                { value: 15, name: '文具' },
                { value: 10, name: '其他' }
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
      if (salesChart.value) {
        salesChart.value.resize()
      }
      if (categoryChart.value) {
        categoryChart.value.resize()
      }
    }

    onMounted(() => {
      initSalesChart()
      initCategoryChart()
      window.addEventListener('resize', handleResize)
    })

    return {
      salesChartRef,
      categoryChartRef,
      totalGoods,
      totalCategories,
      totalMembers,
      todaySales,
      recentOrders,
      getPaymentMethodText
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-container {
  margin-top: 20px;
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

.chart-row {
  display: flex;
  gap: 20px;
  margin-top: 20px;
  flex-wrap: wrap;
}

.chart-card {
  flex: 1;
  min-width: 400px;
}

.chart-container {
  height: 300px;
}

.chart {
  width: 100%;
  height: 100%;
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
  
  .chart-container {
    height: 250px;
  }
}
</style>