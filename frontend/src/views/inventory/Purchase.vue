<template>
  <div class="purchase-order">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>采购订单管理</span>
          <el-button type="primary" @click="dialogVisible = true">
            <el-icon><Plus /></el-icon>创建订单
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单编号"></el-input>
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="searchForm.supplierId" placeholder="请选择供应商">
            <el-option label="全部" value="0"></el-option>
            <el-option
              v-for="item in suppliers"
              :key="item.supplierId"
              :label="item.supplierName"
              :value="item.supplierId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择订单状态">
            <el-option label="全部" value="-1"></el-option>
            <el-option label="待审核" value="1"></el-option>
            <el-option label="已审核" value="2"></el-option>
            <el-option label="已完成" value="3"></el-option>
            <el-option label="已取消" value="4"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="orderId" label="订单ID" width="80"></el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="180"></el-table-column>
        <el-table-column prop="supplierName" label="供应商"></el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createUser" label="创建人" width="100"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="180"></el-table-column>
        <el-table-column label="操作" width="260">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="viewOrder(scope.row)">
                <el-icon><View /></el-icon>查看
              </el-button>
              <el-button v-if="scope.row.status === 1" type="success" size="small" @click="approveOrder(scope.row.orderId)">
                <el-icon><Check /></el-icon>审核
              </el-button>
              <el-button v-if="scope.row.status === 1" type="danger" size="small" @click="cancelOrder(scope.row.orderId)">
                <el-icon><Close /></el-icon>取消
              </el-button>
              <el-button v-if="scope.row.status === 2" type="primary" size="small" @click="completeOrder(scope.row.orderId)">
                <el-icon><Check /></el-icon>完成
              </el-button>
            </div>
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

    <!-- 创建/编辑订单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商">
            <el-option
              v-for="item in suppliers"
              :key="item.supplierId"
              :label="item.supplierName"
              :value="item.supplierId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="订单备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入订单备注" type="textarea"></el-input>
        </el-form-item>
        <el-form-item label="商品列表">
          <el-table :data="form.items" style="width: 100%">
            <el-table-column label="商品" width="200">
              <template #default="scope">
                <el-select v-model="scope.row.goodsId" placeholder="请选择商品" @change="handleGoodsChange(scope.row, scope.$index)">
                  <el-option
                    v-for="item in goodsList"
                    :key="item.goodsId"
                    :label="item.goodsName"
                    :value="item.goodsId"
                  ></el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="100">
              <template #default="scope">
                <el-input v-model.number="scope.row.unitPrice" type="number" @change="calculateSubtotal(scope.row, scope.$index)"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="100">
              <template #default="scope">
                <el-input v-model.number="scope.row.quantity" type="number" @change="calculateSubtotal(scope.row, scope.$index)"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template #default="scope">
                ¥{{ scope.row.subtotal.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <div class="action-buttons">
                  <el-button type="danger" size="small" @click="removeItem(scope.$index)">
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" size="small" @click="addItem" style="margin-top: 10px">
            <el-icon><Plus /></el-icon>添加商品
          </el-button>
        </el-form-item>
        <el-form-item label="总金额">
          <el-input v-model="form.totalAmount" disabled>
            <template #prefix>¥</template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="700px"
    >
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单ID">{{ currentOrder.orderId }}</el-descriptions-item>
        <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ currentOrder.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)">
            {{ getStatusText(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ currentOrder.createUser }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentOrder.updateTime }}</el-descriptions-item>
        <el-descriptions-item label="订单备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>商品明细</el-divider>
      <el-table :data="currentOrder.items" style="width: 100%">
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="unitPrice" label="单价">
          <template #default="scope">¥{{ scope.row.unitPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量"></el-table-column>
        <el-table-column prop="subtotal" label="小计">
          <template #default="scope">¥{{ scope.row.subtotal?.toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, View, Check, Close, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderAPI, goodsAPI } from '../../utils/api'

export default {
  name: 'PurchaseOrder',
  components: {
    Plus,
    Search,
    View,
    Check,
    Close,
    Delete
  },
  setup() {
    const dialogVisible = ref(false)
    const detailDialogVisible = ref(false)
    const dialogTitle = ref('创建采购订单')
    const formRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const currentOrder = ref(null)

    const searchForm = reactive({
      orderNo: '',
      supplierId: '0',
      status: '-1'
    })

    const form = reactive({
      orderId: '',
      orderNo: '',
      supplierId: '',
      remark: '',
      totalAmount: 0,
      items: [{
        goodsId: '',
        goodsName: '',
        unitPrice: 0,
        quantity: 1,
        subtotal: 0
      }]
    })

    const rules = {
      supplierId: [
        { required: true, message: '请选择供应商', trigger: 'change' }
      ]
    }

    const suppliers = ref([])
    const goodsList = ref([])
    const orderList = ref([])
    const total = ref(0)

    const getStatusText = (status) => {
      switch (status) {
        case 1: return '待审核'
        case 2: return '已审核'
        case 3: return '已完成'
        case 4: return '已取消'
        default: return '未知'
      }
    }

    const getStatusType = (status) => {
      switch (status) {
        case 1: return 'warning'
        case 2: return 'info'
        case 3: return 'success'
        case 4: return 'danger'
        default: return ''
      }
    }

    const paginatedData = computed(() => {
      return orderList.value
    })

    const loadOrderList = async () => {
      try {
        const res = await orderAPI.getPurchaseOrderList({
          page: currentPage.value,
          pageSize: pageSize.value,
          orderNo: searchForm.orderNo || null,
          supplierId: searchForm.supplierId === '0' ? null : parseInt(searchForm.supplierId),
          status: searchForm.status === '-1' ? null : parseInt(searchForm.status)
        })
        orderList.value = res.data?.records || []
        total.value = res.data?.total || 0
      } catch (error) {
        console.error('加载订单列表失败', error)
      }
    }

    const loadSupplierList = async () => {
      try {
        const res = await orderAPI.getSupplierList()
        suppliers.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载供应商列表失败', error)
      }
    }

    const loadGoodsList = async () => {
      try {
        const res = await goodsAPI.getList({})
        goodsList.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载商品列表失败', error)
      }
    }

    const search = () => {
      currentPage.value = 1
      loadOrderList()
    }

    const reset = () => {
      searchForm.orderNo = ''
      searchForm.supplierId = '0'
      searchForm.status = '-1'
      currentPage.value = 1
      loadOrderList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const addItem = () => {
      form.items.push({
        goodsId: '',
        goodsName: '',
        unitPrice: 0,
        quantity: 1,
        subtotal: 0
      })
    }

    const removeItem = (index) => {
      form.items.splice(index, 1)
      calculateTotal()
    }

    const handleGoodsChange = (item, index) => {
      const goods = goodsList.value.find(g => g.goodsId === item.goodsId)
      if (goods) {
        item.goodsName = goods.goodsName
        item.unitPrice = goods.price
      }
    }

    const calculateSubtotal = (item, index) => {
      item.subtotal = item.unitPrice * item.quantity
      calculateTotal()
    }

    const calculateTotal = () => {
      form.totalAmount = form.items.reduce((total, item) => total + item.subtotal, 0)
    }

    const viewOrder = async (row) => {
      try {
        const res = await orderAPI.getPurchaseOrderDetail(row.orderId)
        currentOrder.value = res.data || res
        detailDialogVisible.value = true
      } catch (error) {
        console.error('加载订单详情失败', error)
        ElMessage.error('加载订单详情失败')
      }
    }

    const approveOrder = async (orderId) => {
      try {
        await ElMessageBox.confirm('确定要审核通过该订单吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await orderAPI.approvePurchaseOrder(orderId)
        ElMessage.success('订单审核通过')
        loadOrderList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('审核订单失败', error)
        }
      }
    }

    const cancelOrder = async (orderId) => {
      try {
        await ElMessageBox.confirm('确定要取消该订单吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await orderAPI.cancelPurchaseOrder(orderId)
        ElMessage.success('订单已取消')
        loadOrderList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('取消订单失败', error)
        }
      }
    }

    const completeOrder = async (orderId) => {
      try {
        await ElMessageBox.confirm('确定要完成该订单吗？', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await orderAPI.completePurchaseOrder(orderId)
        ElMessage.success('订单已完成')
        loadOrderList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('完成订单失败', error)
        }
      }
    }

    const submitForm = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            const data = {
              supplierId: form.supplierId,
              remark: form.remark,
              totalAmount: form.totalAmount,
              items: form.items.filter(item => item.goodsId)
            }
            if (form.orderId) {
              await orderAPI.updatePurchaseOrder({ orderId: form.orderId, ...data })
              ElMessage.success('编辑成功')
            } else {
              await orderAPI.createPurchaseOrder(data)
              ElMessage.success('创建成功')
            }
            dialogVisible.value = false
            form.orderId = ''
            form.orderNo = ''
            form.supplierId = ''
            form.remark = ''
            form.totalAmount = 0
            form.items = [{
              goodsId: '',
              goodsName: '',
              unitPrice: 0,
              quantity: 1,
              subtotal: 0
            }]
            loadOrderList()
          } catch (error) {
            console.error('提交表单失败', error)
          }
        }
      })
    }

    onMounted(() => {
      loadOrderList()
      loadSupplierList()
      loadGoodsList()
    })

    return {
      dialogVisible,
      detailDialogVisible,
      dialogTitle,
      formRef,
      currentPage,
      pageSize,
      searchForm,
      form,
      rules,
      suppliers,
      goodsList,
      total,
      currentOrder,
      paginatedData,
      getStatusText,
      getStatusType,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      addItem,
      removeItem,
      handleGoodsChange,
      calculateSubtotal,
      viewOrder,
      approveOrder,
      cancelOrder,
      completeOrder,
      submitForm
    }
  }
}
</script>

<style scoped>
.purchase-order {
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

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}
</style>